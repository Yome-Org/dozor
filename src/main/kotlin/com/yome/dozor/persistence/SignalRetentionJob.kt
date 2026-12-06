package com.yome.dozor.persistence

import java.time.Duration
import java.time.Instant
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import java.util.logging.Level
import java.util.logging.Logger

class SignalRetentionJob(
  private val repository: PostgresSignalRetentionRepository,
  private val retention: Duration,
  private val batchSize: Int = DEFAULT_BATCH_SIZE,
) {
  private val logger = Logger.getLogger(SignalRetentionJob::class.java.name)
  private val executor: ScheduledExecutorService =
    Executors.newSingleThreadScheduledExecutor { runnable ->
      Thread(runnable, "dozor-signal-retention").apply { isDaemon = true }
    }

  init {
    require(!retention.isNegative && !retention.isZero) { "retention must be > 0" }
    require(batchSize > 0) { "batchSize must be > 0" }
  }

  fun start() {
    executor.scheduleWithFixedDelay(
      {
        try {
          val deleted = runOnce()
          logger.info("Signal retention completed: deleted=$deleted retention=$retention")
        } catch (error: Exception) {
          logger.log(Level.SEVERE, "Signal retention failed", error)
        }
      },
      0,
      RUN_INTERVAL.toHours(),
      TimeUnit.HOURS,
    )
  }

  fun runOnce(now: Instant = Instant.now()): Int {
    val cutoff = now.minus(retention)
    var totalDeleted = 0
    while (true) {
      val deleted = repository.deleteExpiredBatch(cutoff, batchSize)
      totalDeleted += deleted
      if (deleted < batchSize) return totalDeleted
    }
  }

  fun stop() {
    executor.shutdownNow()
  }

  companion object {
    private const val DEFAULT_BATCH_SIZE = 5_000
    private val RUN_INTERVAL: Duration = Duration.ofHours(24)
  }
}
