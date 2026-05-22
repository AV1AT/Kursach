package org.example.project.modules

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.HttpMethod
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.request.httpMethod
import io.ktor.server.request.receiveChannel
import io.ktor.server.request.uri
import io.ktor.server.response.respondBytes
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import io.ktor.utils.io.toByteArray
import kotlinx.serialization.json.Json
import org.example.project.common.WEB_PORT

fun Application.webModule() {
    val webClient = HttpClient(OkHttp) {
        install(io.ktor.client.plugins.contentnegotiation.ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    routing {
        route("/{...}") {
            handle {
                val proxyPath = call.request.uri
                val proxied = webClient.request("http://localhost:${WEB_PORT}$proxyPath") {
                    method = call.request.httpMethod
                    headers.appendAll(call.request.headers)
                    if (call.request.httpMethod in listOf(HttpMethod.Post, HttpMethod.Put, HttpMethod.Patch)) {
                        setBody(call.receiveChannel())
                    }
                }
                val bytes = proxied.bodyAsChannel().toByteArray()

                proxied.headers.forEach { key, values ->
                    values.forEach { value -> call.response.headers.append(key, value, safeOnly = true) }
                }
                call.respondBytes(bytes, status = proxied.status)
            }
        }
    }
}