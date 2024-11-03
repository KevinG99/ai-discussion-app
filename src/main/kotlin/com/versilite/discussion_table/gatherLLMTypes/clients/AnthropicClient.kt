package com.versilite.discussion_table.gatherLLMTypes.clients

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.versilite.discussion_table.gatherLLMTypes.exceptions.LlmException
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
) : LlmClient {
  private val logger = KotlinLogging.logger {}

  override suspend fun generateContribution(
      agentSystemPrompt: String,
      discussionTopic: String,
      previousContributions: List<String>,
      currentSummary: String?,
      model: String
  ): String =
      try {
        logger.info { "Generating contribution with Anthropic model: $model" }
        validateInputs(agentSystemPrompt, discussionTopic, model)

        val summaryContext = currentSummary?.let { "\nCurrent Summary:\n$it" } ?: ""

        // Anthropic uses a different message format with system prompt in the same message
        val messages =
            listOf(
                AnthropicMessage(
                    role = "user",
                    content =
                        """
                    $agentSystemPrompt
                    
                    Topic: $discussionTopic
                    
                    Previous Contributions:
                    ${previousContributions.joinToString("\n\n")}
                    $summaryContext
                """
                            .trimIndent()
                )
            )

        val requestBody =
            objectMapper
                .writeValueAsString(
                    AnthropicRequest(model = model, messages = messages, max_tokens = 2000)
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
        if (!response.isSuccessful) throw IOException("Unexpected code $response")

        val anthropicResponse: AnthropicResponse =
            objectMapper.readValue(response.body?.string() ?: "")
        validateResponse(anthropicResponse)

        anthropicResponse.content.first().text
      } catch (e: IOException) {
        logger.error(e) { "Error generating contribution with Anthropic" }
        throw LlmException.ApiError("Failed to generate contribution with Anthropic", e)
      }

  private fun validateInputs(agentSystemPrompt: String, discussionTopic: String, model: String) {
    if (agentSystemPrompt.isBlank())
        throw LlmException.ValidationError("System prompt cannot be blank")
    if (discussionTopic.isBlank())
        throw LlmException.ValidationError("Discussion topic cannot be blank")
    if (model.isBlank()) throw LlmException.ValidationError("Model cannot be blank")
  }

  private fun validateResponse(response: AnthropicResponse) {
    if (response.content.isEmpty())
        throw LlmException.ValidationError("Anthropic response contains no content")
    if (response.content.first().text.isBlank())
        throw LlmException.ValidationError("Anthropic response content is blank")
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
