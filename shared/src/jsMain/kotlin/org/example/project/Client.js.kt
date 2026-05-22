package org.example.project

import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.js.Js

actual fun getEngine(): HttpClientEngineFactory<*> {
    return Js
}