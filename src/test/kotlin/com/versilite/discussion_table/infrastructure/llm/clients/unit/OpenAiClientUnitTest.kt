package com.versilite.discussion_table.infrastructure.llm.clients.unit

import com.fasterxml.jackson.databind.ObjectMapper
import com.versilite.discussion_table.infrastructure.llm.api.LlmContext
import com.versilite.discussion_table.infrastructure.llm.api.LlmException
import com.versilite.discussion_table.infrastructure.llm.api.LlmRequest
import com.versilite.discussion_table.infrastructure.llm.clients.OpenAiClient
import com.versilite.discussion_table.infrastructure.llm.clients.OpenAiConfig
import com.versilite.discussion_table.infrastructure.llm.clients.RetryInterceptor
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import java.net.HttpURLConnection

class OpenAiClientUnitTest {
    private lateinit var mockWebServer: MockWebServer
    private lateinit var openAiClient: OpenAiClient
    private lateinit var config: OpenAiConfig
    private lateinit var retryInterceptor: RetryInterceptor
    private lateinit var objectMapper: ObjectMapper

    @BeforeEach
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        config = OpenAiConfig(
            apiKey = "test-api-key",
            timeoutSeconds = 10,
            apiUrl = mockWebServer.url("/").toString()
        )

        retryInterceptor = RetryInterceptor(3)
        objectMapper = ObjectMapper()
        openAiClient = OpenAiClient(config, retryInterceptor, objectMapper)
    }

    @AfterEach
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `should successfully generate text`(): Unit = runBlocking {
        val successResponse = """
            {
                "choices": [{
                    "message": {
                        "role": "assistant",
                        "content": "Generated response"
                    },
                    "finish_reason": "stop"
                }]
            }
        """.trimIndent()

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(HttpURLConnection.HTTP_OK)
                .setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .setBody(successResponse)
        )

        val request = createValidRequest()

        val result = openAiClient.generateText(request)

        assertThat(result).isEqualTo("Generated response")
        val recordedRequest = mockWebServer.takeRequest()
        assertThat(recordedRequest.method).isEqualTo("POST")
        assertThat(recordedRequest.getHeader("Authorization")).isEqualTo("Bearer test-api-key")
        assertThat(recordedRequest.body.readUtf8()).contains("gpt-4")
    }

    @Test
    fun `should handle rate limit errors`(): Unit = runBlocking {
        val rateLimitErrorResponse = """{"error": {"message": "Rate limit exceeded", "code": "rate_limit_exceeded"}}"""
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(429)
                .setBody(rateLimitErrorResponse)
        )

        val request = createValidRequest()

        val exception = assertThatThrownBy {
            runBlocking {
                openAiClient.generateText(request)
            }
        }
            .isInstanceOf(LlmException.ApiError::class.java)

        assertThat(exception.message().contains("Rate limit exceeded"))

    }

    @Test
    fun `should handle invalid response format`(): Unit = runBlocking {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(HttpURLConnection.HTTP_OK)
                .setBody("""{"invalid": "response"}""")
        )

        val request = createValidRequest()

        val exception = assertThatThrownBy {
            runBlocking {
                openAiClient.generateText(request)
            }
        }

            .isInstanceOf(LlmException.ApiError::class.java)
        assertThat(exception.message().contains("Failed to parse OpenAI response"))
    }

    @Test
    fun `should handle server errors with retry`(): Unit = runBlocking {
        repeat(3) {
            mockWebServer.enqueue(
                MockResponse().setResponseCode(HttpURLConnection.HTTP_INTERNAL_ERROR)
            )
        }

        val request = createValidRequest()

        val exception = assertThatThrownBy {
            runBlocking {
                openAiClient.generateText(request)
            }
        }
            .isInstanceOf(LlmException.ApiError::class.java)
        assertThat(exception.message().contains("API Error (500): Server error"))
    }

    @Test
    fun `should handle network errors with retry`(): Unit = runBlocking {
        repeat(3) {
            mockWebServer.enqueue(
                MockResponse().setResponseCode(HttpURLConnection.HTTP_UNAVAILABLE)
            )
        }

        val request = createValidRequest()

        val exception = assertThatThrownBy {
            runBlocking {
                openAiClient.generateText(request)
            }
        }
            .isInstanceOf(LlmException.ApiError::class.java)
        assertThat(exception.message().contains("Server error"))
    }


    private fun createValidRequest(): LlmRequest {
        return LlmRequest(
            systemPrompt = "You are a helpful assistant",
            userPrompt = "Test prompt",
            context = LlmContext(
                previousMessages = listOf("Previous message"),
                currentSummary = "Current summary"
            ),
            model = "gpt-4"
        )
    }
}