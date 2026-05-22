package org.example.project.presentation.viewmodels

import androidx.lifecycle.ViewModel
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import org.example.project.apiClient
import org.example.project.common.ClientError
import org.example.project.common.Resource

class RequestViewModel: ViewModel() {
    suspend inline fun <reified Res> getRequest(
        endpoint: String
    ): Resource<Res> {
        val request = apiClient.get(endpoint)
        return try {
            Resource.Success(request.body())
        } catch (_: Exception){
            Resource.Error(ClientError(request.bodyAsText()))
        }
    }
}