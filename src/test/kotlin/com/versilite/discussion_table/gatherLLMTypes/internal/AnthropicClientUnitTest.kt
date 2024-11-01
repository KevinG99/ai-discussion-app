package com.versilite.discussion_table.gatherLLMTypes.internal

import com.fasterxml.jackson.databind.ObjectMapper
import com.versilite.discussion_table.gatherLLMTypes.internal.exceptions.LlmException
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
        
        config = AnthropicConfig(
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
    fun `should successfully generate contribution`(): Unit = runBlocking {
        // given
        val successResponse = """
            {
                "content": [{
                    "text": "Generated response"
                }]
            }
        """.trimIndent()

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(HttpURLConnection.HTTP_OK)
                .setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .setBody(successResponse)
        )

        // when
        val result = anthropicClient.generateContribution(
            agentSystemPrompt = "You are a helpful assistant",
            discussionTopic = "Test topic",
            previousContributions = listOf("Previous message"),
            currentSummary = "Current summary",
            model = "claude-2"
        )

        // then
        assertThat(result).isEqualTo("Generated response")
        
        val recordedRequest = mockWebServer.takeRequest()
        assertThat(recordedRequest.method).isEqualTo("POST")
        assertThat(recordedRequest.getHeader("x-api-key")).isEqualTo("test-api-key")
        assertThat(recordedRequest.getHeader("anthropic-version")).isEqualTo("2023-06-01")
        assertThat(recordedRequest.body.readUtf8()).contains("claude-2")
    }

    @Test
    fun `should retry on server error`(): Unit = runBlocking {
        // given
        val successResponse = """
            {
                "content": [{
                    "text": "Generated response after retry"
                }]
            }
        """.trimIndent()

        // First request fails with 503
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(HttpURLConnection.HTTP_UNAVAILABLE)
        )
        
        // Second request succeeds
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(HttpURLConnection.HTTP_OK)
                .setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .setBody(successResponse)
        )

        // when
        val result = anthropicClient.generateContribution(
            agentSystemPrompt = "You are a helpful assistant",
            discussionTopic = "Test topic",
            previousContributions = listOf("Previous message"),
            currentSummary = "Current summary",
            model = "claude-2"
        )

        // then
        assertThat(result).isEqualTo("Generated response after retry")
        assertThat(mockWebServer.requestCount).isEqualTo(2)
    }

    @Test
    fun `should throw exception on validation error`() {
        assertThatThrownBy {
            runBlocking {
                anthropicClient.generateContribution(
                    agentSystemPrompt = "",  // blank system prompt
                    discussionTopic = "Test topic",
                    previousContributions = listOf(),
                    currentSummary = null,
                    model = "claude-2"
                )
            }
        }.isInstanceOf(LlmException.ValidationError::class.java)
            .hasMessageContaining("System prompt cannot be blank")
    }

    @Test
    fun `should throw exception after max retries`() {
        // given
        repeat(3) {
            mockWebServer.enqueue(
                MockResponse()
                    .setResponseCode(HttpURLConnection.HTTP_UNAVAILABLE)
            )
        }

        // when/then
        assertThatThrownBy {
            runBlocking {
                anthropicClient.generateContribution(
                    agentSystemPrompt = "You are a helpful assistant",
                    discussionTopic = "Test topic",
                    previousContributions = listOf(),
                    currentSummary = null,
                    model = "claude-2"
                )
            }
        }.isInstanceOf(LlmException.ApiError::class.java)
            .hasMessageContaining("Failed to generate contribution with Anthropic")

        assertThat(mockWebServer.requestCount).isEqualTo(3)
    }
} 