package com.example.routes

import com.example.models.*
import com.example.services.TaskService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable

@Serializable
data class ErrorResponse(val message: String)

@Serializable
data class ValidationErrorResponse(val errors: List<ValidationError>)

fun Route.taskRoutes(taskService: TaskService) {
    route("/api/tasks") {
        get { call.respond(taskService.getAllTasks()) }
        get("/completed") { call.respond(taskService.getCompletedTasks()) }
        get("/high-priority") { call.respond(taskService.getHighPriorityTasks()) }

        get("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
                ?: return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid ID"))
            when (val res = taskService.getTask(id)) {
                is ServiceResult.Success -> call.respond(res.data)
                is ServiceResult.NotFound -> call.respond(HttpStatusCode.NotFound, ErrorResponse(res.message))
                else -> call.respond(HttpStatusCode.BadRequest)
            }
        }

        post {
            val request = call.receive<CreateTaskRequest>()
            when (val res = taskService.createTask(request)) {
                is ServiceResult.Success -> call.respond(HttpStatusCode.Created, res.data)
                is ServiceResult.ValidationFailure -> call.respond(HttpStatusCode.BadRequest, ValidationErrorResponse(res.errors))
                else -> call.respond(HttpStatusCode.InternalServerError)
            }
        }

        put("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
                ?: return@put call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid ID"))
            val request = call.receive<CreateTaskRequest>()
            when (val res = taskService.updateTask(id, request)) {
                is ServiceResult.Success -> call.respond(res.data)
                is ServiceResult.ValidationFailure -> call.respond(HttpStatusCode.BadRequest, ValidationErrorResponse(res.errors))
                is ServiceResult.NotFound -> call.respond(HttpStatusCode.NotFound, ErrorResponse(res.message))
            }
        }

        patch("/{id}/toggle") {
            val id = call.parameters["id"]?.toIntOrNull()
                ?: return@patch call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid ID"))
            when (val res = taskService.toggleTask(id)) {
                is ServiceResult.Success -> call.respond(res.data)
                is ServiceResult.NotFound -> call.respond(HttpStatusCode.NotFound, ErrorResponse(res.message))
                else -> call.respond(HttpStatusCode.BadRequest)
            }
        }

        delete("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
                ?: return@delete call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid ID"))
            when (val res = taskService.deleteTask(id)) {
                is ServiceResult.Success -> call.respond(HttpStatusCode.NoContent)
                is ServiceResult.NotFound -> call.respond(HttpStatusCode.NotFound, ErrorResponse(res.message))
                else -> call.respond(HttpStatusCode.BadRequest)
            }
        }
    }
}
