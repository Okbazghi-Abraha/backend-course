package com.example.cache
import com.example.models.Task
import com.github.benmanes.caffeine.cache.Cache
import com.github.benmanes.caffeine.cache.Caffeine
import kotlinx.serialization.Serializable
import java.util.concurrent.TimeUnit

@Serializable
data class CacheStatsResponse(val hitCount: Long, val missCount: Long, val hitRate: Double, val size: Long)

class TaskCache {
    private val cache: Cache<Int, Task> = Caffeine.newBuilder().expireAfterWrite(10, TimeUnit.MINUTES).maximumSize(1000).recordStats().build()
    fun get(id: Int): Task? = cache.getIfPresent(id)
    fun put(id: Int, task: Task) { cache.put(id, task) }
    fun invalidate(id: Int) { cache.invalidate(id) }
    fun getStats(): CacheStatsResponse = CacheStatsResponse(cache.stats().hitCount(), cache.stats().missCount(), cache.stats().hitRate(), cache.estimatedSize())
}
