package com.versilite.discussion_table.gatherLLMTypes.internal.exceptions

sealed class LlmException(message: String, cause: Throwable? = null) : RuntimeException(message, cause) {
    class ApiError(message: String, cause: Throwable? = null) : LlmException(message, cause)
    class TimeoutError(message: String, cause: Throwable? = null) : LlmException(message, cause)
    class ValidationError(message: String, cause: Throwable? = null) : LlmException(message, cause)
} 