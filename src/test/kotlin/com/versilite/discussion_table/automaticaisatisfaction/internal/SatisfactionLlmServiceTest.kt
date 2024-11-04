package com.versilite.discussion_table.automaticaisatisfaction.internal

import com.versilite.discussion_table.infrastructure.llm.api.*
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.runBlocking
import org.assertj.core.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class SatisfactionLlmServiceTest {
    private lateinit var llmClientFactory: LlmClientFactory
    private lateinit var llmClient: LlmService
    private lateinit var satisfactionLlmService: SatisfactionLlmService

    @BeforeEach
    fun setUp() {
        llmClient = mockk()
        llmClientFactory = mockk()
        coEvery { llmClientFactory.getClient(any()) } returns llmClient
        satisfactionLlmService = SatisfactionLlmService(llmClientFactory)
    }

    @Test
    fun `should assess satisfaction successfully`(): Unit = runBlocking {
        // given
        val systemPrompt = "You are a helpful assistant"
        val contribution = "This is a great contribution"
        val expectedResponse = """
            {
                "isSatisfied": true,
                "reason": "The contribution was insightful and relevant"
            }
        """.trimIndent()

        val requestSlot = slot<LlmRequest>()
        coEvery {
            llmClient.generateText(capture(requestSlot))
        } returns expectedResponse

        // when
        val result = satisfactionLlmService.assessSatisfaction(
            agentSystemPrompt = systemPrompt,
            contribution = contribution
        )

        // then
        Assertions.assertThat(result.isSatisfied).isTrue()
        Assertions.assertThat(result.reason).isEqualTo("The contribution was insightful and relevant")

        // Verify request content
        val capturedRequest = requestSlot.captured
        Assertions.assertThat(capturedRequest.systemPrompt).contains("assessing your satisfaction")
        Assertions.assertThat(capturedRequest.userPrompt).contains(systemPrompt)
        Assertions.assertThat(capturedRequest.userPrompt).contains(contribution)
        Assertions.assertThat(capturedRequest.model).isEqualTo(LlmType.GPT_4_TURBO.modelName)
    }

    @Test
    fun `should handle invalid JSON response`(): Unit = runBlocking {
        // given
        val systemPrompt = "You are a helpful assistant"
        val contribution = "This is a contribution"

        coEvery {
            llmClient.generateText(any())
        } returns "Invalid JSON response"

        // when/then
        assertThrows<LlmException.ValidationError> {
            satisfactionLlmService.assessSatisfaction(
                agentSystemPrompt = systemPrompt,
                contribution = contribution
            )
        }
    }

    @Test
    fun `should use specified LLM type`(): Unit = runBlocking {
        // given
        val systemPrompt = "You are a helpful assistant"
        val contribution = "Test contribution"
        val customLlmType = LlmType.CLAUDE_3_SONNET
        val validResponse = """
            {
                "isSatisfied": false,
                "reason": "Test reason"
            }
        """.trimIndent()

        val requestSlot = slot<LlmRequest>()
        coEvery {
            llmClient.generateText(capture(requestSlot))
        } returns validResponse

        // when
        satisfactionLlmService.assessSatisfaction(
            agentSystemPrompt = systemPrompt,
            contribution = contribution,
            llmType = customLlmType
        )

        // then
        Assertions.assertThat(requestSlot.captured.model).isEqualTo(customLlmType.modelName)
    }
}