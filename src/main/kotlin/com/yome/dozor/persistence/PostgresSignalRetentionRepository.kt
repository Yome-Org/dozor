package com.yome.dozor.persistence

import java.time.Instant

class PostgresSignalRetentionRepository(
  private val connectionFactory: JdbcConnectionFactory,
) {
  fun deleteExpiredBatch(cutoff: Instant, batchSize: Int): Int {
    require(batchSize > 0) { "batchSize must be > 0" }
    connectionFactory.open().use { connection ->
      connection
        .prepareStatement(
          """
          WITH expired AS (
            SELECT id
            FROM signals
            WHERE occurred_at < ?
            ORDER BY occurred_at, id
            LIMIT ?
            FOR UPDATE SKIP LOCKED
          )
          DELETE FROM signals AS signal
          USING expired
          WHERE signal.id = expired.id
          """
            .trimIndent(),
        )
        .use { statement ->
          statement.setTimestamp(1, java.sql.Timestamp.from(cutoff))
          statement.setInt(2, batchSize)
          return statement.executeUpdate()
        }
    }
  }
}
