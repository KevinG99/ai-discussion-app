package com.versilite.discussion_table.summarization.internal

import com.versilite.discussion_table.infrastructure.llm.api.LlmClientFactory
import com.versilite.discussion_table.infrastructure.llm.api.LlmException
import com.versilite.discussion_table.infrastructure.llm.api.LlmService
import com.versilite.discussion_table.infrastructure.llm.api.LlmType
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class SummaryLlmServiceTest {
    private lateinit var llmClientFactory: LlmClientFactory
    private lateinit var llmClient: LlmService
    private lateinit var summaryLlmService: SummaryLlmService

    @BeforeEach
    fun setUp() {
        llmClient = mockk()
        llmClientFactory = mockk()
        coEvery { llmClientFactory.getClient(any()) } returns llmClient
        summaryLlmService = SummaryLlmService(llmClientFactory)
    }

    @Test
    fun `should generate summary successfully`(): Unit = runBlocking {
        // given
        val contributions = listOf(
            "First contribution about AI",
            "Second contribution about ethics"
        )
        val expectedSummary = "Summary of the discussion about AI ethics"

        coEvery {
            llmClient.generateText(match { request ->
                request.model == LlmType.CLAUDE_3_SONNET.modelName &&
                        request.systemPrompt.contains("discussion summarizer") &&
                        request.userPrompt.contains("First contribution") &&
                        request.userPrompt.contains("Second contribution") &&
                        request.context.previousMessages == contributions
            })
        } returns expectedSummary

        // when
        val result = summaryLlmService.generateSummary(contributions)

        // then
        assertThat(result).isEqualTo(expectedSummary)
    }

    @Test
    fun `should handle empty contributions list`(): Unit = runBlocking {
        // when/then
        assertThrows<LlmException.ValidationError> {
            summaryLlmService.generateSummary(emptyList())
        }
    }

    @Test
    fun `should use specified LLM type`(): Unit = runBlocking {
        // given
        val contributions = listOf("Test contribution")
        val customLlmType = LlmType.GPT_4_TURBO

        coEvery {
            llmClient.generateText(match { request ->
                request.model == customLlmType.modelName
            })
        } returns "Summary"

        // when
        summaryLlmService.generateSummary(contributions, customLlmType)

        // then - verify through coEvery matching above
    }

    @Test
    fun `should propagate LLM errors`(): Unit = runBlocking {
        // given
        val contributions = listOf("Test contribution")
        coEvery {
            llmClient.generateText(any())
        } throws LlmException.ApiError("API Error")

        // when/then
        assertThrows<LlmException.ApiError> {
            summaryLlmService.generateSummary(contributions)
        }
    }
}