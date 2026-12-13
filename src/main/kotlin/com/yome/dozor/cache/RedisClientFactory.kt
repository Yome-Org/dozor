package com.yome.dozor.cache

import redis.clients.jedis.RedisClient

class RedisClientFactory(private val uri: String) {
  fun create(): RedisClient = RedisClient.create(uri)
}
