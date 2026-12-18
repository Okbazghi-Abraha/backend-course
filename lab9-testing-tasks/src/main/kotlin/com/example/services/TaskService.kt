package com.example.services

import com.example.models.*
import com.example.repositories.TaskRepository

class TaskService(private val repository: TaskRepository) {

    fun getAllTasks(): List<Task> = repository.findAll()

    fun getTask(id: Int): ServiceResult<Task> {
        val task = repository.findById(id)
        return if (task != null) ServiceResult.Success(task)
        else ServiceResult.NotFound("Task with id $id not found")
    }

    fun createTask(request: CreateTaskRequest): ServiceResult<Task> {
        val errors = validate(request)
        if (errors.isNotEmpty()) return ServiceResult.ValidationFailure(errors)
        return ServiceResult.Success(repository.create(request.title, request.description, request.priority))
    }

    fun updateTask(id: Int, request: CreateTaskRequest): ServiceResult<Task> {
        val errors = validate(request)
        if (errors.isNotEmpty()) return ServiceResult.ValidationFailure(errors)
        val updated = repository.update(id, request.title, request.description, request.priority)
        return if (updated != null) ServiceResult.Success(updated)
        else ServiceResult.NotFound("Task with id $id not found")
    }

    fun deleteTask(id: Int): ServiceResult<Unit> {
        return if (repository.delete(id)) ServiceResult.Success(Unit)
        else ServiceResult.NotFound("Task with id $id not found")
    }

    private fun validate(request: CreateTaskRequest): List<ValidationError> {
        val errors = mutableListOf<ValidationError>()
        if (request.title.isBlank()) errors.add(ValidationError("title", "Title cannot be blank"))
        if (request.priority !in 1..5) errors.add(ValidationError("priority", "Priority must be between 1 and 5"))
        return errors
    }
}
