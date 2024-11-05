package com.versilite.discussion_table.infrastructure.llm.clients

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.databind.ObjectMapper
import com.versilite.discussion_table.infrastructure.llm.api.LlmException
import com.versilite.discussion_table.infrastructure.llm.api.LlmRequest
import com.versilite.discussion_table.infrastructure.llm.api.LlmService
import mu.KotlinLogging
import okhttp3.ConnectionPool
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.util.concurrent.TimeUnit

@Component
class AnthropicConfig(
    @Value("\${llm.anthropic.api.key}") val apiKey: String,
    @Value("\${llm.anthropic.timeout.seconds:30}") val timeoutSeconds: Long,
    @Value("\${llm.anthropic.api.url}") val apiUrl: String
)

@Component
class AnthropicClient(
    private val config: AnthropicConfig,
    private val retryInterceptor: RetryInterceptor,
    private val objectMapper: ObjectMapper,
    private val httpClient: OkHttpClient = createDefaultHttpClient(config, retryInterceptor)
) : LlmService {
    private val logger = KotlinLogging.logger {}

    override suspend fun generateText(request: LlmRequest): String {
        validateRequest(request)

        val messages = buildMessages(request)
        val response = makeApiCall(messages, request.model, request.maxTokens)

        return extractResponse(response)
    }

    private fun validateRequest(request: LlmRequest) {
        if (request.systemPrompt.isBlank())
            throw LlmException.ValidationError("System prompt cannot be blank")
        if (request.userPrompt.isBlank())
            throw LlmException.ValidationError("User prompt cannot be blank")
        if (request.model.isBlank()) throw LlmException.ValidationError("Model cannot be blank")
    }

    private fun buildMessages(request: LlmRequest): List<AnthropicMessage> {
        val messages = mutableListOf<AnthropicMessage>()

        // Anthropic uses a different message format with system prompt in the same message
        messages.add(
            AnthropicMessage(
            role = "user",
                content =
                """
                ${request.systemPrompt}
                
                ${request.context.previousMessages.joinToString("\n\n")}
                ${request.context.currentSummary?.let { "Current Summary:\n$it" } ?: ""}
                
                ${request.userPrompt}
            """
                    .trimIndent()))

        return messages
    }

    private fun makeApiCall(
        messages: List<AnthropicMessage>,
        model: String,
        maxTokens: Int
    ): AnthropicResponse {
        val requestBody =
            objectMapper
            .writeValueAsString(
                AnthropicRequest(model = model, messages = messages, max_tokens = maxTokens)
            )
            .toRequestBody("application/json".toMediaType())

        val request =
            Request.Builder()
            .url(config.apiUrl)
            .addHeader("x-api-key", config.apiKey)
            .addHeader("anthropic-version", "2023-06-01")
            .post(requestBody)
            .build()

        val response = httpClient.newCall(request).execute()
        if (!response.isSuccessful)
            throw LlmException.ApiError("Failed to make API call", response.code)

        return objectMapper.readValue(response.body?.string() ?: "", AnthropicResponse::class.java)
    }

    private fun extractResponse(response: AnthropicResponse): String {
        if (response.content.isEmpty())
            throw LlmException.ValidationError("Anthropic response contains no content")
        if (response.content.first().text.isBlank())
            throw LlmException.ValidationError("Anthropic response content is blank")

        return response.content.first().text
    }

    companion object {
        fun createDefaultHttpClient(config: AnthropicConfig, retryInterceptor: RetryInterceptor) =
            OkHttpClient.Builder()
                .callTimeout(config.timeoutSeconds, TimeUnit.SECONDS)
                .connectionPool(ConnectionPool(5, 30, TimeUnit.SECONDS))
                .addInterceptor(retryInterceptor)
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(config.timeoutSeconds, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .build()
    }
}

data class AnthropicRequest(
    @JsonProperty("model") val model: String,
    @JsonProperty("messages") val messages: List<AnthropicMessage>,
    @JsonProperty("max_tokens") val max_tokens: Int
)

data class AnthropicMessage(
    @JsonProperty("role") val role: String,
    @JsonProperty("content") val content: String
)

data class AnthropicResponse(@JsonProperty("content") val content: List<AnthropicContent>)

data class AnthropicContent(@JsonProperty("text") val text: String)
