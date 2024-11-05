package com.versilite.discussion_table.infrastructure.llm.clients.integration

import com.github.tomakehurst.wiremock.client.WireMock.*
import com.versilite.discussion_table.common.support.BaseIntegrationTest
import com.versilite.discussion_table.infrastructure.llm.api.LlmContext
import com.versilite.discussion_table.infrastructure.llm.api.LlmRequest
import com.versilite.discussion_table.infrastructure.llm.clients.AnthropicClient
import com.versilite.discussion_table.infrastructure.llm.clients.OpenAiClient
import kotlinx.coroutines.runBlocking
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.containers.GenericContainer
import org.testcontainers.junit.jupiter.Container

class LlmClientIntegrationTest : BaseIntegrationTest() {

    companion object {
        @Container
        private val wireMockContainer =
            GenericContainer("wiremock/wiremock:2.35.0").withExposedPorts(8080)

        @JvmStatic
        @DynamicPropertySource
        fun properties(registry: DynamicPropertyRegistry) {
            wireMockContainer.start()
            registry.add("llm.openai.api.url") {
                "http://localhost:${wireMockContainer.getMappedPort(8080)}/v1/chat/completions"
            }
            registry.add("llm.anthropic.api.url") {
                "http://localhost:${wireMockContainer.getMappedPort(8080)}/v1/messages"
            }
            // Replace with your actual API keys for testing (or use placeholders)
            registry.add("llm.openai.api.key") { "YOUR_OPENAI_API_KEY" }
            registry.add("llm.anthropic.api.key") { "YOUR_ANTHROPIC_API_KEY" }
        }
    }

    @Autowired
    private lateinit var openAiClient: OpenAiClient

    @Autowired
    private lateinit var anthropicClient: AnthropicClient

    @BeforeEach
    fun setUp() {
        configureFor("localhost", wireMockContainer.getMappedPort(8080))
        reset()
    }

    private val testRequest =
        LlmRequest(
            systemPrompt = "You are a helpful assistant",
            userPrompt = "Test prompt",
            context =
            LlmContext(
                previousMessages = listOf("Previous message"),
                currentSummary = "Current summary"
            ),
            model = "gpt-3.5-turbo" // Or appropriate model for Anthropic
        )

    @Test
    fun `OpenAI client integration test`(): Unit = runBlocking {
        stubFor(
            post(urlPathMatching("/v1/chat/completions"))
                .withHeader("Authorization", equalTo("Bearer YOUR_OPENAI_API_KEY"))
                .willReturn(
                    aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(
                            """{"choices":[{"message":{"role":"assistant","content":"OpenAI response"}}]}"""
                        )
                )
        )

        val response = openAiClient.generateText(testRequest)
        assertThat(response).isEqualTo("OpenAI response")
    }

    @Test
    fun `Anthropic client integration test`(): Unit = runBlocking {
        stubFor(
            post(urlPathMatching("/v1/messages"))
                .withHeader("x-api-key", equalTo("YOUR_ANTHROPIC_API_KEY"))
                .willReturn(
                    aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""{"content":[{"text":"Anthropic response"}]}""")
                )
        )

        val response = anthropicClient.generateText(testRequest)
        assertThat(response).isEqualTo("Anthropic response")
    }

    // Add more tests for error handling, etc.
}
