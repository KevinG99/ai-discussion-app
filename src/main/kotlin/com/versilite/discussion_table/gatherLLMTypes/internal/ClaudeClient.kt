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
data object ClaudeClient : LlmClient {
    private val logger = KotlinLogging.logger {}

    @Value("\${anthropic.api.key}")
    private lateinit var apiKey: String
    
    @Value("\${anthropic.timeout.seconds:30}")
    private lateinit var timeoutSeconds: String

    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json()
        }
        install(DefaultRequest) {
            header("x-api-key", apiKey)
            header("anthropic-version", "2023-06-01")
            contentType(ContentType.Application.Json)
        }
        install(HttpTimeout) {
            requestTimeoutMillis = timeoutSeconds.toLong() * 1000
        }
    }

    override suspend fun generateContribution(
        agentSystemPrompt: String,
        discussionTopic: String,
        previousContributions: List<String>,
        currentSummary: String?,
        model: String
    ): String = try {
        logger.info { "Generating contribution with Claude model: $model" }
        validateInputs(agentSystemPrompt, discussionTopic, model)
        
        val summaryContext = currentSummary?.let { "\nCurrent Summary:\n$it" } ?: ""
        
        val messages = listOf(
            ClaudeMessage(role = "system", content = agentSystemPrompt),
            ClaudeMessage(
                role = "user", 
                content = "$discussionTopic\n\n${previousContributions.joinToString("\n\n")}$summaryContext"
            )
        )
        
        val response = client.post("https://api.anthropic.com/v1/messages") {
            setBody(
                ClaudeRequest(
                    model = model,
                    messages = messages,
                    max_tokens = 2000
                )
            )
        }
        
        val claudeResponse = response.body<ClaudeResponse>()
        validateResponse(claudeResponse)
        
        claudeResponse.content.first().text
    } catch (e: HttpRequestTimeoutException) {
        logger.error(e) { "Claude API request timed out" }
        throw LlmException.TimeoutError("Claude API request timed out", e)
    } catch (e: Exception) {
        logger.error(e) { "Error generating contribution with Claude" }
        throw LlmException.ApiError("Failed to generate contribution with Claude", e)
    }

    private fun validateInputs(agentSystemPrompt: String, discussionTopic: String, model: String) {
        if (agentSystemPrompt.isBlank()) throw LlmException.ValidationError("System prompt cannot be blank")
        if (discussionTopic.isBlank()) throw LlmException.ValidationError("Discussion topic cannot be blank")
        if (model.isBlank()) throw LlmException.ValidationError("Model cannot be blank")
    }

    private fun validateResponse(response: ClaudeResponse) {
        if (response.content.isEmpty()) throw LlmException.ValidationError("Claude response contains no content")
        if (response.content.first().text.isBlank()) throw LlmException.ValidationError("Claude response text is blank")
    }
}

@Serializable
private data class ClaudeRequest(
    val model: String,
    val messages: List<ClaudeMessage>,
    val max_tokens: Int
)

@Serializable
private data class ClaudeMessage(
    val role: String,
    val content: String
)

@Serializable
private data class ClaudeResponse(
    val content: List<ClaudeContentBlock>
)

@Serializable
private data class ClaudeContentBlock(
    val text: String,
    val type: String = "text"
)