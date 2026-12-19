package com.example
import com.example.cache.TaskCache
import com.example.database.DatabaseFactory
import com.example.plugins.*
import com.example.repositories.PostgresTaskRepository
import com.example.routes.taskRoutes
import com.example.services.CachedTaskService
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.routing.*

fun main() {
    DatabaseFactory.init()
    val service = CachedTaskService(PostgresTaskRepository(), TaskCache())
    embeddedServer(Netty, port = 8080, host = "0.0.0.0") {
        install(CORS) {
            anyHost()
            allowHeader(HttpHeaders.ContentType)
            allowMethod(HttpMethod.Put)
            allowMethod(HttpMethod.Delete)
        }
        configureLogging()
        configureErrorHandling()
        install(ContentNegotiation) { json() }
        routing {
            healthRoutes(service)
            taskRoutes(service)
        }
    }.start(wait = true)
}
