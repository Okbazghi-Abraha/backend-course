package com.example.repositories

import com.example.models.Task

class InMemoryTaskRepository {
    private val tasks = mutableListOf(
        Task(1, "Initial Task", "Created on startup", 3)
    )
    private var nextId = 2

    fun findAll(): List<Task> = tasks.toList()

    fun create(title: String, description: String, priority: Int): Task {
        val task = Task(nextId++, title, description, priority)
        tasks.add(task)
        return task
    }

    fun delete(id: Int): Boolean = tasks.removeIf { it.id == id }
}
