package com.example.plugins
import com.example.services.CachedTaskService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.transactions.transaction

@Serializable
data class HealthResponse(val status: String, val database: String, val timestamp: Long)

fun Route.healthRoutes(service: CachedTaskService) {
    get("/health") {
        val dbHealthy = try { transaction { exec("SELECT 1") }; true } catch (e: Exception) { false }
        call.respond(if (dbHealthy) HttpStatusCode.OK else HttpStatusCode.ServiceUnavailable, HealthResponse(if (dbHealthy) "UP" else "DOWN", if (dbHealthy) "UP" else "DOWN", System.currentTimeMillis()))
    }
    get("/metrics/cache") { call.respond(service.getCacheStats()) }
}
