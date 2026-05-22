package org.example.project

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import org.example.project.common.SERVER_PORT
import org.example.project.model.localTimeJson


val apiClient = HttpClient(getEngine()) {
    install(ContentNegotiation) {
        json(localTimeJson)
    }
    install(DefaultRequest){
        url("http://localhost:$SERVER_PORT/")
    }
    install(HttpTimeout){
        requestTimeoutMillis = 10000
    }
}

expect fun getEngine(): HttpClientEngineFactory<*>