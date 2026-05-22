package org.example.project.common

sealed class Resource<out T> {
    class Success<T>(val data: T) : Resource<T>()
    class Error(val error: AppError) : Resource<Nothing>()
}