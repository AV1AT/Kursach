package org.example.project.extensions

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.response.respond
import org.example.project.common.AppError

suspend fun ApplicationCall.respondError(error: AppError) {
    respond(HttpStatusCode.BadRequest, error.message)
}