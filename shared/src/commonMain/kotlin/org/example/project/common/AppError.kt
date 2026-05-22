package org.example.project.common

sealed class AppError(
    open val message: String
)

data object InvalidParameters : AppError("Invalid parameters")
data object ServerError : AppError("Server error")

class ClientError(errorMessage: String) : AppError(errorMessage)
