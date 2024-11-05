package com.versilite.discussion_table.infrastructure.llm.api

interface LlmService {
    suspend fun generateText(request: LlmRequest): String
}

data class LlmRequest(
    val systemPrompt: String,
    val userPrompt: String,
    val context: LlmContext,
    val model: String,
    val maxTokens: Int = 2000
)

data class LlmContext(
    val previousMessages: List<String> = emptyList(),
    val currentSummary: String? = null
)

enum class LlmType(val provider: String, val modelName: String, val maxTokens: Int) {
    GPT_4_TURBO("OPENAI", "gpt-4-turbo-preview", 128000),
    CLAUDE_3_SONNET("ANTHROPIC", "claude-3-sonnet", 200000),
    CLAUDE_3_OPUS("ANTHROPIC", "claude-3-opus", 200000),
}

interface LlmClientFactory {
    fun getClient(llmType: LlmType): LlmService
}

sealed class LlmException(message: String, cause: Throwable? = null) :
    RuntimeException(message, cause) {
    // For API-level errors (rate limits, auth issues, etc)
    class ApiError(message: String, code: Int? = null, cause: Throwable? = null) :
        LlmException("API Error ($code): $message", cause)

    // For network/timeout issues
    class TimeoutError(message: String, cause: Throwable? = null) :
        LlmException("Timeout: $message", cause)

    // For validation/input issues
    class ValidationError(message: String, cause: Throwable? = null) :
        LlmException("Validation Error: $message", cause)

    // For model-specific errors
    class ModelError(message: String, model: String, cause: Throwable? = null) :
        LlmException("Model Error ($model): $message", cause)
}
