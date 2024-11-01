package com.versilite.discussion_table.gatherLLMTypes.internal

import com.versilite.discussion_table.gatherLLMTypes.internal.exceptions.LlmException
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.Serializable
import mu.KotlinLogging
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

@Component
class OpenAiClient(
    private val config: OpenAiConfig,
    private val httpClient: HttpClient = createDefaultHttpClient(config)
) : LlmClient {
    private val logger = KotlinLogging.logger {}

    override suspend fun generateContribution(
        agentSystemPrompt: String,
        discussionTopic: String,
        previousContributions: List<String>,
        currentSummary: String?,
        model: String
    ): String = try {
        logger.info { "Generating contribution with OpenAI model: $model" }
        validateInputs(agentSystemPrompt, discussionTopic, model)
        
        val summaryContext = currentSummary?.let { "\nCurrent Summary:\n$it" } ?: ""

        val messages = listOf(
            OpenAiMessage(role = "system", content = agentSystemPrompt),
            OpenAiMessage(
                role = "user",
                content = "$discussionTopic\n\n${previousContributions.joinToString("\n\n")}$summaryContext"
            )
        )

        val response = httpClient.post(config.apiUrl) {
            setBody(
                OpenAiRequest(
                    model = model,
                    messages = messages,
                    max_tokens = 2000,
                    temperature = 0.7
                )
            )
        }

        val openAiResponse = response.body<OpenAiResponse>()
        validateResponse(openAiResponse)
        
        openAiResponse.choices.first().message.content
    } catch (e: HttpRequestTimeoutException) {
        logger.error(e) { "OpenAI API request timed out" }
        throw LlmException.TimeoutError("OpenAI API request timed out", e)
    } catch (e: Exception) {
        logger.error(e) { "Error generating contribution with OpenAI" }
        throw LlmException.ApiError("Failed to generate contribution with OpenAI", e)
    }

    private fun validateInputs(agentSystemPrompt: String, discussionTopic: String, model: String) {
        if (agentSystemPrompt.isBlank()) throw LlmException.ValidationError("System prompt cannot be blank")
        if (discussionTopic.isBlank()) throw LlmException.ValidationError("Discussion topic cannot be blank")
        if (model.isBlank()) throw LlmException.ValidationError("Model cannot be blank")
    }

    private fun validateResponse(response: OpenAiResponse) {
        if (response.choices.isEmpty()) throw LlmException.ValidationError("OpenAI response contains no choices")
        if (response.choices.first().message.content.isBlank()) throw LlmException.ValidationError("OpenAI response content is blank")
    }
    companion object {
        fun createDefaultHttpClient(config: OpenAiConfig) = HttpClient(CIO) {
            install(ContentNegotiation) {
                json()
            }
            install(DefaultRequest) {
                header("Authorization", "Bearer ${config.apiKey}")
                contentType(ContentType.Application.Json)
            }
            install(HttpTimeout) {
                requestTimeoutMillis = config.timeoutSeconds * 1000
            }
        }
    }
}

@Component
class OpenAiConfig(
    @Value("\${openai.api.key}")
    val apiKey: String,
    
    @Value("\${openai.timeout.seconds:30}")
    val timeoutSeconds: Long,
    
    @Value("\${openai.api.url:https://api.openai.com/v1/chat/completions}")
    val apiUrl: String
)

@Serializable
data class OpenAiRequest(
    val model: String,
    val messages: List<OpenAiMessage>,
    val max_tokens: Int,
    val temperature: Double
)

@Serializable
data class OpenAiMessage(
    val role: String,
    val content: String
)

@Serializable
data class OpenAiResponse(
    val choices: List<OpenAiChoice>
)

@Serializable
data class OpenAiChoice(
    val message: OpenAiResponseMessage,
    val finish_reason: String
)

@Serializable
data class OpenAiResponseMessage(
    val role: String,
    val content: String
)