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
        logger.info { "Generating contribution with OpenAI model: $model" }
        validateInputs(agentSystemPrompt, discussionTopic, model)

        val summaryContext = currentSummary?.let { "\nCurrent Summary:\n$it" } ?: ""

        val messages =
            listOf(
                OpenAiMessage(role = "system", content = agentSystemPrompt),
                OpenAiMessage(
                    role = "user",
                    content =
                    "$discussionTopic\n\n${previousContributions.joinToString("\n\n")}$summaryContext"
                )
            )

        val requestBody =
            objectMapper
                .writeValueAsString(
                    OpenAiRequest(
                        model = model, messages = messages, max_tokens = 2000, temperature = 0.7
                    )
                )
                .toRequestBody("application/json".toMediaType())

        val request =
            Request.Builder()
                .url(config.apiUrl)
                .addHeader("Authorization", "Bearer ${config.apiKey}")
                .post(requestBody)
                .build()

        val response = httpClient.newCall(request).execute()
        if (!response.isSuccessful) throw IOException("Unexpected code $response")

        val openAiResponse: OpenAiResponse = objectMapper.readValue(response.body?.string() ?: "")
        validateResponse(openAiResponse)

        openAiResponse.choices.first().message.content
      } catch (e: IOException) {
        logger.error(e) { "Error generating contribution with OpenAI" }
        throw LlmException.ApiError("Failed to generate contribution with OpenAI", e)
      }

  private fun validateInputs(agentSystemPrompt: String, discussionTopic: String, model: String) {
    if (agentSystemPrompt.isBlank())
        throw LlmException.ValidationError("System prompt cannot be blank")
    if (discussionTopic.isBlank())
        throw LlmException.ValidationError("Discussion topic cannot be blank")
    if (model.isBlank()) throw LlmException.ValidationError("Model cannot be blank")
  }

  private fun validateResponse(response: OpenAiResponse) {
    if (response.choices.isEmpty())
        throw LlmException.ValidationError("OpenAI response contains no choices")
    if (response.choices.first().message.content.isBlank())
        throw LlmException.ValidationError("OpenAI response content is blank")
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
    @JsonProperty("finish_reason") val finish_reason: String
)

data class OpenAiResponseMessage(
    @JsonProperty("role") val role: String,
    @JsonProperty("content") val content: String
)
