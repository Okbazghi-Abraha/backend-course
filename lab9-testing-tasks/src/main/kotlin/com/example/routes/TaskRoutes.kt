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

        get("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
                ?: return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid ID"))
            when (val result = taskService.getTask(id)) {
                is ServiceResult.Success -> call.respond(result.data)
                is ServiceResult.NotFound -> call.respond(HttpStatusCode.NotFound, ErrorResponse(result.message))
                else -> call.respond(HttpStatusCode.BadRequest)
            }
        }

        post {
            val request = call.receive<CreateTaskRequest>()
            when (val result = taskService.createTask(request)) {
                is ServiceResult.Success -> call.respond(HttpStatusCode.Created, result.data)
                is ServiceResult.ValidationFailure -> call.respond(HttpStatusCode.BadRequest, ValidationErrorResponse(result.errors))
                else -> call.respond(HttpStatusCode.InternalServerError)
            }
        }

        put("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
                ?: return@put call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid ID"))
            val request = call.receive<CreateTaskRequest>()
            when (val result = taskService.updateTask(id, request)) {
                is ServiceResult.Success -> call.respond(result.data)
                is ServiceResult.ValidationFailure -> call.respond(HttpStatusCode.BadRequest, ValidationErrorResponse(result.errors))
                is ServiceResult.NotFound -> call.respond(HttpStatusCode.NotFound, ErrorResponse(result.message))
            }
        }

        delete("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
                ?: return@delete call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid ID"))
            when (val result = taskService.deleteTask(id)) {
                is ServiceResult.Success -> call.respond(HttpStatusCode.NoContent)
                is ServiceResult.NotFound -> call.respond(HttpStatusCode.NotFound, ErrorResponse(result.message))
                else -> call.respond(HttpStatusCode.BadRequest)
            }
        }
    }
}
