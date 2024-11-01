package com.versilite.discussion_table.gatherLLMTypes.internal

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.containers.GenericContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.assertj.core.api.Assertions.assertThat
import kotlinx.coroutines.runBlocking
import org.springframework.test.context.ActiveProfiles
import com.github.tomakehurst.wiremock.client.WireMock.*
import com.versilite.discussion_table.gatherLLMTypes.internal.exceptions.LlmException
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.assertThrows

@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
class OpenAiClientIntegrationTest {

    companion object {
        @Container
        private val wireMockContainer = GenericContainer("wiremock/wiremock:2.35.0")
            .withExposedPorts(8080)

        @JvmStatic
        @DynamicPropertySource
        fun properties(registry: DynamicPropertyRegistry) {
            wireMockContainer.start()

            registry.add("llm.openai.api.url") {
                "http://localhost:${wireMockContainer.getMappedPort(8080)}/v1/chat/completions"
            }
            registry.add("llm.openai.api.key") { "test-api-key" }
            registry.add("llm.openai.timeout.seconds") { 30 }
        }
    }

    @Autowired
    private lateinit var openAiClient: OpenAiClient

    @BeforeEach
    fun setUp() {
        configureFor(wireMockContainer.host, wireMockContainer.getMappedPort(8080))
        reset()
    }

    @Test
    fun `should successfully generate contribution in integration environment`() = runBlocking {
        // Setup stub for success case
        stubFor(
            post(urlPathMatching("/v1/chat/completions"))
                .withHeader("Authorization", equalTo("Bearer test-api-key"))
                .willReturn(
                    aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(
                            """
                            {
                                "choices": [{
                                    "message": {
                                        "role": "assistant",
                                        "content": "Generated response from integration test"
                                    },
                                    "finish_reason": "stop"
                                }]
                            }
                            """.trimIndent()
                        )
                )
        )

        // when
        val result = openAiClient.generateContribution(
            agentSystemPrompt = "You are a helpful assistant",
            discussionTopic = "Integration test topic",
            previousContributions = listOf("Previous message"),
            currentSummary = "Current summary",
            model = "gpt-4"
        )

        // then
        assertThat(result).isEqualTo("Generated response from integration test")
        
        // Verify the request was made with correct parameters
        verify(
            postRequestedFor(urlPathMatching("/v1/chat/completions"))
                .withHeader("Authorization", equalTo("Bearer test-api-key"))
                .withRequestBody(containing("gpt-4"))
                .withRequestBody(containing("Integration test topic"))
        )
    }

    @Test
    fun `should handle server errors gracefully`(): Unit = runBlocking {
        // Setup error scenario
        stubFor(
            post(urlPathMatching("/v1/chat/completions"))
                .withHeader("Authorization", equalTo("Bearer test-api-key"))
                .willReturn(
                    aResponse()
                        .withStatus(503)
                        .withFixedDelay(100)
                )
        )

        // when/then
        assertThrows<LlmException.ApiError> {
            runBlocking {
                openAiClient.generateContribution(
                    agentSystemPrompt = "You are a helpful assistant",
                    discussionTopic = "Error test topic",
                    previousContributions = listOf(),
                    currentSummary = null,
                    model = "gpt-4"
                )
            }
        }
    }
} 