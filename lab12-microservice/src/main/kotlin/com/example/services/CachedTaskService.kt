package com.example.services
import com.example.cache.CacheStatsResponse
import com.example.cache.TaskCache
import com.example.models.*
import com.example.repositories.TaskRepository

class CachedTaskService(private val repository: TaskRepository, private val cache: TaskCache) {
    fun getTask(id: Int): ServiceResult<Task> {
        cache.get(id)?.let { return ServiceResult.Success(it) }
        val task = repository.findById(id) ?: return ServiceResult.NotFound("Task with id $id not found")
        cache.put(id, task)
        return ServiceResult.Success(task)
    }
    fun createTask(request: CreateTaskRequest): ServiceResult<Task> {
        if (request.title.isBlank()) return ServiceResult.ValidationFailure(listOf(ValidationError("title", "Title cannot be blank")))
        val task = repository.create(request.title, request.description, request.priority)
        cache.put(task.id, task)
        return ServiceResult.Success(task)
    }
    fun updateTask(id: Int, request: CreateTaskRequest): ServiceResult<Task> {
        val updated = repository.update(id, request.title, request.description, request.priority) ?: return ServiceResult.NotFound("Task with id $id not found")
        cache.put(id, updated)
        return ServiceResult.Success(updated)
    }
    fun deleteTask(id: Int): ServiceResult<Unit> {
        if (!repository.delete(id)) return ServiceResult.NotFound("Task with id $id not found")
        cache.invalidate(id)
        return ServiceResult.Success(Unit)
    }
    fun getAllTasks(): ServiceResult<List<Task>> = ServiceResult.Success(repository.findAll())
    fun getCacheStats(): CacheStatsResponse = cache.getStats()
}
