package com.example

import com.example.auth.authRoutes
import com.example.auth.configureJwt
import com.example.repositories.InMemoryTaskRepository
import com.example.routes.securedTaskRoutes
import com.example.services.TaskService
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.routing.*

fun main() {
    val repository = InMemoryTaskRepository()
    val service = TaskService(repository)

    embeddedServer(Netty, port = 8080, host = "0.0.0.0") {
        install(ContentNegotiation) { json() }
        configureJwt()
        routing {
            authRoutes()
            securedTaskRoutes(service)
        }
    }.start(wait = true)
}
