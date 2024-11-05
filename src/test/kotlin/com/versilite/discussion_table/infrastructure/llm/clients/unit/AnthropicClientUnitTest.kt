package com.versilite.discussion_table.infrastructure.llm.clients.unit

import com.fasterxml.jackson.databind.ObjectMapper
import com.versilite.discussion_table.infrastructure.llm.api.LlmContext
import com.versilite.discussion_table.infrastructure.llm.api.LlmException
import com.versilite.discussion_table.infrastructure.llm.api.LlmRequest
import com.versilite.discussion_table.infrastructure.llm.clients.AnthropicClient
import com.versilite.discussion_table.infrastructure.llm.clients.AnthropicConfig
import com.versilite.discussion_table.infrastructure.llm.clients.RetryInterceptor
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.assertj.core.api.Assertions
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import java.net.HttpURLConnection

class AnthropicClientUnitTest {
    private lateinit var mockWebServer: MockWebServer
    private lateinit var anthropicClient: AnthropicClient
    private lateinit var config: AnthropicConfig
    private lateinit var retryInterceptor: RetryInterceptor
    private lateinit var objectMapper: ObjectMapper

    @BeforeEach
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        config =
            AnthropicConfig(
            apiKey = "test-api-key",
            timeoutSeconds = 10,
                apiUrl = mockWebServer.url("/").toString()
            )

        retryInterceptor = RetryInterceptor(3)
        objectMapper = ObjectMapper()
        anthropicClient = AnthropicClient(config, retryInterceptor, objectMapper)
    }

    @AfterEach
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `should successfully generate text`(): Unit = runBlocking {
        // given
        val successResponse =
            """
            {
                "content": [{
                    "text": "Generated response"
                }]
            }
        """
                .trimIndent()

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(HttpURLConnection.HTTP_OK)
                .setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .setBody(successResponse)
        )

        val request =
            LlmRequest(
            systemPrompt = "You are a helpful assistant",
            userPrompt = "Test prompt",
                context =
                LlmContext(
                    previousMessages = listOf("Previous message"),
                    currentSummary = "Current summary"
                ),
                model = "claude-3"
            )

        // when
        val result = anthropicClient.generateText(request)

        // then
        Assertions.assertThat(result).isEqualTo("Generated response")

        val recordedRequest = mockWebServer.takeRequest()
        Assertions.assertThat(recordedRequest.method).isEqualTo("POST")
        Assertions.assertThat(recordedRequest.getHeader("x-api-key")).isEqualTo("test-api-key")
        Assertions.assertThat(recordedRequest.getHeader("anthropic-version")).isEqualTo("2023-06-01")
        Assertions.assertThat(recordedRequest.body.readUtf8()).contains("claude-3")
    }

    @Test
    fun `should retry on server error`(): Unit = runBlocking {
        // given
        mockWebServer.enqueue(MockResponse().setResponseCode(HttpURLConnection.HTTP_UNAVAILABLE))
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(HttpURLConnection.HTTP_OK)
                .setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .setBody(
                    """
                    {
                        "content": [{
                            "text": "Generated response after retry"
                        }]
                    }
                """
                        .trimIndent()
                )
        )

        val request =
            LlmRequest(
            systemPrompt = "You are a helpful assistant",
            userPrompt = "Test prompt",
            context = LlmContext(),
                model = "claude-3"
            )

        // when
        val result = anthropicClient.generateText(request)

        // then
        Assertions.assertThat(result).isEqualTo("Generated response after retry")
        Assertions.assertThat(mockWebServer.requestCount).isEqualTo(2)
    }

    @Test
    fun `should throw validation error for blank prompts`() {
        Assertions.assertThatThrownBy {
            runBlocking {
                anthropicClient.generateText(
                    LlmRequest(
                        systemPrompt = "",
                        userPrompt = "Test prompt",
                        context = LlmContext(),
                        model = "claude-3"
                    )
                )
            }
        }
            .isInstanceOf(LlmException.ValidationError::class.java)
            .hasMessageContaining("System prompt cannot be blank")
    }

    @Test
    fun `should throw exception after max retries`() {
        // given
        repeat(3) {
            mockWebServer.enqueue(MockResponse().setResponseCode(HttpURLConnection.HTTP_UNAVAILABLE))
        }

        val request =
            LlmRequest(
            systemPrompt = "You are a helpful assistant",
            userPrompt = "Test prompt",
            context = LlmContext(),
                model = "claude-3"
            )

        // when/then
        Assertions.assertThatThrownBy { runBlocking { anthropicClient.generateText(request) } }
            .isInstanceOf(LlmException.ApiError::class.java)
            .hasMessageContaining("API Error (503): Server error")

        Assertions.assertThat(mockWebServer.requestCount).isEqualTo(3)
    }

    @Test
    fun `should handle empty response content`() {
        // given
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(HttpURLConnection.HTTP_OK)
                .setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .setBody(
                    """
                    {
                        "content": []
                    }
                """
                        .trimIndent()
                )
        )

        val request =
            LlmRequest(
            systemPrompt = "You are a helpful assistant",
            userPrompt = "Test prompt",
            context = LlmContext(),
                model = "claude-3"
            )

        // when/then
        Assertions.assertThatThrownBy { runBlocking { anthropicClient.generateText(request) } }
            .isInstanceOf(LlmException.ValidationError::class.java)
            .hasMessageContaining("Anthropic response contains no content")
    }
}
