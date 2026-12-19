package com.example.routes

import com.example.models.*
import com.example.services.TaskService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable

@Serializable
data class ValidationErrorResponse(val errors: List<ValidationError>)

fun Route.securedTaskRoutes(taskService: TaskService) {
    route("/api/tasks") {
        authenticate("auth-jwt") {
            get {
                call.respond(taskService.getAllTasks())
            }

            post {
                val request = call.receive<CreateTaskRequest>()
                when (val result = taskService.createTask(request)) {
                    is ServiceResult.Success -> call.respond(HttpStatusCode.Created, result.data)
                    is ServiceResult.ValidationFailure -> call.respond(
                        HttpStatusCode.BadRequest,
                        ValidationErrorResponse(result.errors)
                    )
                    else -> call.respond(HttpStatusCode.InternalServerError)
                }
            }

            delete("/{id}") {
                val principal = call.principal<JWTPrincipal>()
                val role = principal?.payload?.getClaim("role")?.asString()

                if (role != "ADMIN") {
                    call.respond(
                        HttpStatusCode.Forbidden,
                        mapOf("error" to "Admin access required")
                    )
                    return@delete
                }

                val id = call.parameters["id"]?.toIntOrNull()
                if (id == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid ID"))
                    return@delete
                }

                when (val result = taskService.deleteTask(id)) {
                    is ServiceResult.Success -> call.respond(HttpStatusCode.NoContent)
                    is ServiceResult.NotFound -> call.respond(
                        HttpStatusCode.NotFound,
                        mapOf("error" to result.message)
                    )
                    else -> call.respond(HttpStatusCode.InternalServerError)
                }
            }
        }
    }
}
