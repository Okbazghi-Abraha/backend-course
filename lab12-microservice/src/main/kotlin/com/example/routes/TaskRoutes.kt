package com.example.routes
import com.example.models.*
import com.example.services.CachedTaskService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable

@Serializable data class ValidationErrorResponse(val errors: List<ValidationError>)
@Serializable data class MessageResponse(val message: String)

fun Route.taskRoutes(taskService: CachedTaskService) {
    route("/api/tasks") {
        get { when (val res = taskService.getAllTasks()) { is ServiceResult.Success -> call.respond(res.data); else -> call.respond(HttpStatusCode.InternalServerError) } }
        get("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull() ?: return@get call.respond(HttpStatusCode.BadRequest, MessageResponse("Invalid ID"))
            when (val res = taskService.getTask(id)) { is ServiceResult.Success -> call.respond(res.data); is ServiceResult.NotFound -> call.respond(HttpStatusCode.NotFound, MessageResponse(res.message)); else -> call.respond(HttpStatusCode.BadRequest) }
        }
        post {
            val request = call.receive<CreateTaskRequest>()
            when (val res = taskService.createTask(request)) { is ServiceResult.Success -> call.respond(HttpStatusCode.Created, res.data); is ServiceResult.ValidationFailure -> call.respond(HttpStatusCode.BadRequest, ValidationErrorResponse(res.errors)); else -> call.respond(HttpStatusCode.InternalServerError) }
        }
        put("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull() ?: return@put call.respond(HttpStatusCode.BadRequest, MessageResponse("Invalid ID"))
            val request = call.receive<CreateTaskRequest>()
            when (val res = taskService.updateTask(id, request)) { is ServiceResult.Success -> call.respond(res.data); is ServiceResult.NotFound -> call.respond(HttpStatusCode.NotFound, MessageResponse(res.message)); else -> call.respond(HttpStatusCode.BadRequest) }
        }
        delete("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull() ?: return@delete call.respond(HttpStatusCode.BadRequest, MessageResponse("Invalid ID"))
            when (val res = taskService.deleteTask(id)) { is ServiceResult.Success -> call.respond(HttpStatusCode.NoContent); is ServiceResult.NotFound -> call.respond(HttpStatusCode.NotFound, MessageResponse(res.message)); else -> call.respond(HttpStatusCode.BadRequest) }
        }
    }
}
