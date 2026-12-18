package com.example.repositories

import com.example.models.Task

interface TaskRepository {
    fun findAll(): List<Task>
    fun findById(id: Int): Task?
    fun create(title: String, description: String, priority: Int): Task
    fun update(id: Int, title: String, description: String, priority: Int): Task?
    fun delete(id: Int): Boolean
}

class InMemoryTaskRepository : TaskRepository {
    private val tasks = mutableListOf<Task>()
    private var nextId = 1

    override fun findAll(): List<Task> = tasks.toList()

    override fun findById(id: Int): Task? = tasks.find { it.id == id }

    override fun create(title: String, description: String, priority: Int): Task {
        val task = Task(nextId++, title, description, priority = priority)
        tasks.add(task)
        return task
    }

    override fun update(id: Int, title: String, description: String, priority: Int): Task? {
        val index = tasks.indexOfFirst { it.id == id }
        if (index == -1) return null
        val updated = tasks[index].copy(title = title, description = description, priority = priority)
        tasks[index] = updated
        return updated
    }

    override fun delete(id: Int): Boolean = tasks.removeIf { it.id == id }
}
