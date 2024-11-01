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
    fun `should successfully generate contribution`(): Unit = runBlocking {
        // given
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

        // when
        val result = openAiClient.generateContribution(
            agentSystemPrompt = "You are a helpful assistant",
            discussionTopic = "Test topic",
            previousContributions = listOf("Previous message"),
            currentSummary = "Current summary",
            model = "gpt-3.5-turbo"
        )

        // then
        assertThat(result).isEqualTo("Generated response")
        
        val recordedRequest = mockWebServer.takeRequest()
        assertThat(recordedRequest.method).isEqualTo("POST")
        assertThat(recordedRequest.getHeader("Authorization")).isEqualTo("Bearer test-api-key")
        assertThat(recordedRequest.body.readUtf8()).contains("gpt-3.5-turbo")
    }

    @Test
    fun `should retry on server error`(): Unit = runBlocking {
        // given
        val successResponse = """
            {
                "choices": [{
                    "message": {
                        "role": "assistant",
                        "content": "Generated response after retry"
                    },
                    "finish_reason": "stop"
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
        val result = openAiClient.generateContribution(
            agentSystemPrompt = "You are a helpful assistant",
            discussionTopic = "Test topic",
            previousContributions = listOf("Previous message"),
            currentSummary = "Current summary",
            model = "gpt-3.5-turbo"
        )

        // then
        assertThat(result).isEqualTo("Generated response after retry")
        assertThat(mockWebServer.requestCount).isEqualTo(2)
    }

    @Test
    fun `should throw exception on validation error`() {
        assertThatThrownBy {
            runBlocking {
                openAiClient.generateContribution(
                    agentSystemPrompt = "",  // blank system prompt
                    discussionTopic = "Test topic",
                    previousContributions = listOf(),
                    currentSummary = null,
                    model = "gpt-3.5-turbo"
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
                openAiClient.generateContribution(
                    agentSystemPrompt = "You are a helpful assistant",
                    discussionTopic = "Test topic",
                    previousContributions = listOf(),
                    currentSummary = null,
                    model = "gpt-3.5-turbo"
                )
            }
        }.isInstanceOf(LlmException.ApiError::class.java)
            .hasMessageContaining("Failed to generate contribution with OpenAI")

        assertThat(mockWebServer.requestCount).isEqualTo(3)
    }
} 