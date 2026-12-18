package com.example.services

import com.example.models.*
import com.example.repositories.InMemoryTaskRepository

class TaskService(private val repository: InMemoryTaskRepository) {

    fun getAllTasks(): List<Task> = repository.findAll()

    fun createTask(request: CreateTaskRequest): ServiceResult<Task> {
        val errors = mutableListOf<ValidationError>()
        if (request.title.isBlank()) errors.add(ValidationError("title", "Title cannot be blank"))
        if (request.priority !in 1..5) errors.add(ValidationError("priority", "Priority must be between 1 and 5"))
        if (errors.isNotEmpty()) return ServiceResult.ValidationFailure(errors)

        return ServiceResult.Success(repository.create(request.title, request.description, request.priority))
    }

    fun deleteTask(id: Int): ServiceResult<Unit> {
        return if (repository.delete(id)) ServiceResult.Success(Unit)
        else ServiceResult.NotFound("Task with id $id not found")
    }
}
