package com.example.repositories
import com.example.database.Tasks
import com.example.models.Task
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

interface TaskRepository {
    fun findAll(): List<Task>
    fun findById(id: Int): Task?
    fun create(title: String, description: String, priority: Int): Task
    fun update(id: Int, title: String, description: String, priority: Int): Task?
    fun delete(id: Int): Boolean
}

class PostgresTaskRepository : TaskRepository {
    override fun findAll(): List<Task> = transaction { Tasks.selectAll().orderBy(Tasks.createdAt to SortOrder.DESC).map { it.toTask() } }
    override fun findById(id: Int): Task? = transaction { Tasks.selectAll().where { Tasks.id eq id }.map { it.toTask() }.singleOrNull() }
    override fun create(title: String, description: String, priority: Int): Task = transaction {
        val stmt = Tasks.insert { it[Tasks.title] = title; it[Tasks.description] = description; it[Tasks.priority] = priority }
        findById(stmt[Tasks.id])!!
    }
    override fun update(id: Int, title: String, description: String, priority: Int): Task? = transaction {
        val rows = Tasks.update({ Tasks.id eq id }) { it[Tasks.title] = title; it[Tasks.description] = description; it[Tasks.priority] = priority }
        if (rows > 0) findById(id) else null
    }
    override fun delete(id: Int): Boolean = transaction { Tasks.deleteWhere { Tasks.id eq id } > 0 }
    private fun ResultRow.toTask(): Task = Task(this[Tasks.id], this[Tasks.title], this[Tasks.description] ?: "", this[Tasks.completed], this[Tasks.priority], this[Tasks.createdAt].toString())
}
