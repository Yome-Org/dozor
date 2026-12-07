package com.yome.dozor.persistence

import com.yome.dozor.domain.ComponentId
import com.yome.dozor.domain.Severity
import com.yome.dozor.domain.Signal
import com.yome.dozor.engine.SignalAppendResult
import java.time.Duration
import java.time.Instant
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers

@Testcontainers
class SignalRetentionPostgresIntegrationTest {
  companion object {
    @Container
    @JvmStatic
    val postgres: PostgreSQLContainer<*> = PostgreSQLContainer("postgres:16-alpine")
  }

  private lateinit var connectionFactory: JdbcConnectionFactory
  private var componentId = ComponentId(UUID(0L, 0L))

  @BeforeEach
  fun setup() {
    val config = JdbcConfig(postgres.jdbcUrl, postgres.username, postgres.password)
    connectionFactory = JdbcConnectionFactory(config)
    FlywayMigrator(config).migrate()
    componentId = ComponentId(UUID.randomUUID())
    connectionFactory.open().use { connection ->
      connection.createStatement().use { it.execute("TRUNCATE signals, components CASCADE") }
      connection
        .prepareStatement("INSERT INTO components (id, name, created_at) VALUES (?, ?, ?)")
        .use { statement ->
          statement.setObject(1, componentId.value)
          statement.setString(2, "retention-test")
          statement.setTimestamp(3, java.sql.Timestamp.from(Instant.now()))
          statement.executeUpdate()
        }
    }
  }

  @Test
  fun deletesExpiredSignalsAndPreservesSignalsInsideRetentionWindow() {
    val now = Instant.parse("2026-03-22T12:00:00Z")
    append(now.minus(Duration.ofDays(31)), "old")
    append(now.minus(Duration.ofDays(29)), "inside")

    val deleted =
      SignalRetentionJob(
          PostgresSignalRetentionRepository(connectionFactory),
          retention = Duration.ofDays(30),
          batchSize = 1,
        )
        .runOnce(now)

    assertEquals(1, deleted)
    assertEquals(1, countSignals())
    assertEquals(now.minus(Duration.ofDays(29)), onlySignalTime())
  }

  @Test
  fun ingestionCompletesWhileRetentionDeletesInBatches() {
    val now = Instant.now()
    connectionFactory.open().use { connection ->
      connection
        .prepareStatement(
          """
          INSERT INTO signals (id, component_id, severity, source, occurred_at, ingested_at)
          SELECT gen_random_uuid(), ?, 2, 'retention-test', ?, ?
          FROM generate_series(1, 20000)
          """
            .trimIndent(),
        )
        .use { statement ->
          statement.setObject(1, componentId.value)
          statement.setTimestamp(2, java.sql.Timestamp.from(now.minus(Duration.ofDays(31))))
          statement.setTimestamp(3, java.sql.Timestamp.from(now.minus(Duration.ofDays(31))))
          statement.executeUpdate()
        }
    }

    val executor = Executors.newSingleThreadExecutor()
    try {
      val deletion =
        executor.submit<Int> {
          SignalRetentionJob(
              PostgresSignalRetentionRepository(connectionFactory),
              retention = Duration.ofDays(30),
              batchSize = 100,
            )
            .runOnce(now)
        }
      val appendExecutor = Executors.newSingleThreadExecutor()
      try {
        val ingestion =
          appendExecutor.submit<SignalAppendResult> {
            PostgresSignalRepository(connectionFactory)
              .append(
                Signal(componentId, Severity.WARNING, now),
                source = "retention-test",
                ingestedAt = now,
                idempotencyKey = null,
              )
          }
        assertEquals(SignalAppendResult.INSERTED, ingestion.get(3, TimeUnit.SECONDS))
        assertTrue(deletion.get(15, TimeUnit.SECONDS) >= 20_000)
      } finally {
        appendExecutor.shutdownNow()
      }
    } finally {
      executor.shutdownNow()
    }
  }

  private fun append(occurredAt: Instant, key: String) {
    assertEquals(
      SignalAppendResult.INSERTED,
      PostgresSignalRepository(connectionFactory)
        .append(
          Signal(componentId, Severity.WARNING, occurredAt),
          source = "retention-test",
          ingestedAt = Instant.now(),
          idempotencyKey = key,
        ),
    )
  }

  private fun countSignals(): Int =
    connectionFactory.open().use { connection ->
      connection.createStatement().use { statement ->
        statement.executeQuery("SELECT COUNT(*) FROM signals").use { rs ->
          rs.next()
          rs.getInt(1)
        }
      }
    }

  private fun onlySignalTime(): Instant =
    connectionFactory.open().use { connection ->
      connection.createStatement().use { statement ->
        statement.executeQuery("SELECT occurred_at FROM signals").use { rs ->
          rs.next()
          rs.getTimestamp(1).toInstant()
        }
      }
    }
}
