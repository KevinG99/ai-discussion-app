package com.versilite.discussion_table.infrastructure.llm.clients

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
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
import java.io.IOException
import java.util.concurrent.TimeUnit

@Component
class OpenAiConfig(
    @Value("\${llm.openai.api.key}") val apiKey: String,
    @Value("\${llm.openai.timeout.seconds:30}") val timeoutSeconds: Long,
    @Value("\${llm.openai.api.url}") val apiUrl: String
)

@Component
class OpenAiClient(
    private val config: OpenAiConfig,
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

    private fun buildMessages(request: LlmRequest): List<OpenAiMessage> {
        val messages = mutableListOf<OpenAiMessage>()

        messages.add(OpenAiMessage(role = "system", content = request.systemPrompt))

        request.context.previousMessages.forEach { msg ->
            messages.add(OpenAiMessage(role = "user", content = msg))
        }

        request.context.currentSummary?.let { summary ->
            messages.add(OpenAiMessage(role = "assistant", content = "Current Summary: $summary"))
        }

        messages.add(OpenAiMessage(role = "user", content = request.userPrompt))

        return messages
    }

    private fun validateRequest(request: LlmRequest) {
        if (request.systemPrompt.isBlank())
            throw LlmException.ValidationError("System prompt cannot be blank")
        if (request.userPrompt.isBlank())
            throw LlmException.ValidationError("User prompt cannot be blank")
        if (request.model.isBlank()) throw LlmException.ValidationError("Model cannot be blank")
    }

    private fun makeApiCall(
        messages: List<OpenAiMessage>,
        model: String,
        maxTokens: Int
    ): OpenAiResponse {
        val requestBody =
            objectMapper
                .writeValueAsString(
                    OpenAiRequest(
                        model = model, messages = messages, max_tokens = maxTokens, temperature = 0.7
                    )
                )
                .toRequestBody("application/json".toMediaType())

        val request =
            Request.Builder()
            .url(config.apiUrl)
            .addHeader("Authorization", "Bearer ${config.apiKey}")
            .post(requestBody)
            .build()

        try {
            val response = httpClient.newCall(request).execute()
            if (!response.isSuccessful) {
                throw LlmException.ApiError("Failed to make API call: ${response.code}", response.code)
            }
            val responseBody = response.body?.string() ?: ""
            return try {
                objectMapper.readValue(responseBody)
            } catch (e: com.fasterxml.jackson.databind.JsonMappingException) {
                logger.error(e) { "Failed to parse OpenAI response: $responseBody" }
                throw LlmException.ApiError("Failed to parse OpenAI response", response.code, e)
            } catch (e: com.fasterxml.jackson.databind.exc.ValueInstantiationException) {
                logger.error(e) { "Failed to parse OpenAI response: $responseBody" }
                throw LlmException.ApiError(
                    "Failed to parse OpenAI response: Invalid JSON structure", response.code, e
                )
            }
        } catch (e: IOException) {
            logger.error(e) { "IO Error during API call" }
            throw LlmException.ApiError(
                "IO Error during API call", 0, e
            ) // 0 indicates no HTTP status code
        }
    }

    private fun extractResponse(response: OpenAiResponse): String {
        if (response.choices.isEmpty()) {
            throw LlmException.ValidationError("OpenAI response contains no choices")
        }
        val firstChoice = response.choices.first()
        val content = firstChoice.message.content
        if (content.isBlank()) {
            throw LlmException.ValidationError("OpenAI response content is blank")
        }
        return content
    }

    companion object {
        fun createDefaultHttpClient(config: OpenAiConfig, retryInterceptor: RetryInterceptor) =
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

data class OpenAiRequest(
    @JsonProperty("model") val model: String,
    @JsonProperty("messages") val messages: List<OpenAiMessage>,
    @JsonProperty("max_tokens") val max_tokens: Int,
    @JsonProperty("temperature") val temperature: Double
)

data class OpenAiMessage(
    @JsonProperty("role") val role: String,
    @JsonProperty("content") val content: String
)

data class OpenAiResponse(@JsonProperty("choices") val choices: List<OpenAiChoice>)

data class OpenAiChoice(
    @JsonProperty("message") val message: OpenAiResponseMessage,
    @JsonProperty("finish_reason") val finish_reason: String?
)

data class OpenAiResponseMessage(
    @JsonProperty("role") val role: String,
    @JsonProperty("content") val content: String
)
