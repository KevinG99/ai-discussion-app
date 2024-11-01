package com.versilite.discussion_table.gatherLLMTypes.internal

import com.github.tomakehurst.wiremock.client.WireMock.*
import com.versilite.discussion_table.gatherLLMTypes.internal.exceptions.LlmException
import kotlinx.coroutines.runBlocking
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.containers.GenericContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers

@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
class AnthropicClientIntegrationTest {

    companion object {
        @Container
        private val wireMockContainer = GenericContainer("wiremock/wiremock:2.35.0")
            .withExposedPorts(8080)

        @JvmStatic
        @DynamicPropertySource
        fun properties(registry: DynamicPropertyRegistry) {
            wireMockContainer.start()

            // Configure application properties to use WireMock container
            registry.add("llm.anthropic.api.url") {
                "http://localhost:${wireMockContainer.getMappedPort(8080)}/v1/messages"
            }
            registry.add("llm.anthropic.api.key") { "test-api-key" }
            registry.add("llm.anthropic.timeout.seconds") { 30 }

        }
    }

    @Autowired
    private lateinit var anthropicClient: AnthropicClient

    @BeforeEach
    fun setUp() {
        configureFor(wireMockContainer.host, wireMockContainer.getMappedPort(8080))
        reset()
    }

    @Test
    fun `should successfully generate contribution in integration environment`() = runBlocking {
        // Setup stub for success case
        stubFor(
            post(urlPathMatching("/v1/messages"))
                .withHeader("x-api-key", equalTo("test-api-key"))
                .withHeader("anthropic-version", equalTo("2023-06-01"))
                .willReturn(
                    aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(
                            """
                            {
                                "content": [{
                                    "text": "Generated response from integration test"
                                }]
                            }
                            """.trimIndent()
                        )
                )
        )

        // when
        val result = anthropicClient.generateContribution(
            agentSystemPrompt = "You are a helpful assistant",
            discussionTopic = "Integration test topic",
            previousContributions = listOf("Previous message"),
            currentSummary = "Current summary",
            model = "claude-2"
        )

        // then
        assertThat(result).isEqualTo("Generated response from integration test")
        
        // Verify the request was made with correct parameters
        verify(
            postRequestedFor(urlPathMatching("/v1/messages"))
                .withHeader("x-api-key", equalTo("test-api-key"))
                .withHeader("anthropic-version", equalTo("2023-06-01"))
                .withRequestBody(containing("claude-2"))
                .withRequestBody(containing("Integration test topic"))
        )
    }

    @Test
    fun `should handle server errors gracefully`(): Unit = runBlocking {
        // Setup error scenario
        stubFor(
            post(urlPathMatching("/v1/messages"))
                .withHeader("x-api-key", equalTo("test-api-key"))
                .willReturn(
                    aResponse()
                        .withStatus(503)
                        .withFixedDelay(100)
                )
        )

        // when/then
        assertThrows<LlmException.ApiError> {
            runBlocking {
                anthropicClient.generateContribution(
                    agentSystemPrompt = "You are a helpful assistant",
                    discussionTopic = "Error test topic",
                    previousContributions = listOf(),
                    currentSummary = null,
                    model = "claude-2"
                )
            }
        }
    }
} 