package com.versilite.discussion_table.aicontribution.internal

import com.versilite.discussion_table.infrastructure.llm.api.*
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.runBlocking
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ContributionLlmServiceTest {
    private lateinit var llmClientFactory: LlmClientFactory
    private lateinit var llmClient: LlmService
    private lateinit var contributionLlmService: ContributionLlmService

    @BeforeEach
    fun setUp() {
        llmClient = mockk()
        llmClientFactory = mockk()
        coEvery { llmClientFactory.getClient(any()) } returns llmClient
        contributionLlmService = ContributionLlmService(llmClientFactory)
    }

    @Test
    fun `should generate contribution with all context elements`(): Unit = runBlocking {
        // given
        val systemPrompt = "You are a helpful assistant"
        val topic = "Climate Change"
        val previousContributions = listOf(
            "First point about climate",
            "Second point about environment"
        )
        val currentSummary = "Discussion about environmental impact"
        val expectedResponse = "Generated contribution about climate"

        val requestSlot = slot<LlmRequest>()
        coEvery {
            llmClient.generateText(capture(requestSlot))
        } returns expectedResponse

        // when
        val result = contributionLlmService.generateContribution(
            agentSystemPrompt = systemPrompt,
            discussionTopic = topic,
            previousContributions = previousContributions,
            currentSummary = currentSummary
        )

        // then
        assertThat(result).isEqualTo(expectedResponse)

        // Verify request content
        val capturedRequest = requestSlot.captured
        assertThat(capturedRequest.systemPrompt).isEqualTo(systemPrompt)
        assertThat(capturedRequest.userPrompt).contains(topic)
        assertThat(capturedRequest.userPrompt).contains("Previous contributions:")
        assertThat(capturedRequest.userPrompt).contains("First point about climate")
        assertThat(capturedRequest.userPrompt).contains("Second point about environment")
        assertThat(capturedRequest.userPrompt).contains("Current discussion summary:")
        assertThat(capturedRequest.userPrompt).contains(currentSummary)
        assertThat(capturedRequest.model).isEqualTo(LlmType.GPT_4_TURBO.modelName)
    }

    @Test
    fun `should generate contribution without summary`(): Unit = runBlocking {
        // given
        val systemPrompt = "You are a helpful assistant"
        val topic = "Climate Change"
        val previousContributions = listOf("First point about climate")
        val expectedResponse = "Generated contribution"

        val requestSlot = slot<LlmRequest>()
        coEvery {
            llmClient.generateText(capture(requestSlot))
        } returns expectedResponse

        // when
        val result = contributionLlmService.generateContribution(
            agentSystemPrompt = systemPrompt,
            discussionTopic = topic,
            previousContributions = previousContributions,
            currentSummary = null
        )

        // then
        assertThat(result).isEqualTo(expectedResponse)

        // Verify request content
        val capturedRequest = requestSlot.captured
        assertThat(capturedRequest.userPrompt).contains(topic)
        assertThat(capturedRequest.userPrompt).contains("Previous contributions:")
        assertThat(capturedRequest.userPrompt).contains("First point about climate")
        assertThat(capturedRequest.userPrompt).doesNotContain("Current discussion summary:")
    }

    @Test
    fun `should generate contribution without previous contributions`(): Unit = runBlocking {
        // given
        val systemPrompt = "You are a helpful assistant"
        val topic = "Climate Change"
        val expectedResponse = "Generated contribution"

        val requestSlot = slot<LlmRequest>()
        coEvery {
            llmClient.generateText(capture(requestSlot))
        } returns expectedResponse

        // when
        val result = contributionLlmService.generateContribution(
            agentSystemPrompt = systemPrompt,
            discussionTopic = topic,
            previousContributions = emptyList(),
            currentSummary = null
        )

        // then
        assertThat(result).isEqualTo(expectedResponse)

        // Verify request content
        val capturedRequest = requestSlot.captured
        assertThat(capturedRequest.userPrompt).contains(topic)
        assertThat(capturedRequest.userPrompt).doesNotContain("Previous contributions:")
        assertThat(capturedRequest.userPrompt).doesNotContain("Current discussion summary:")
    }

    @Test
    fun `should use specified LLM type`(): Unit = runBlocking {
        // given
        val systemPrompt = "You are a helpful assistant"
        val topic = "Climate Change"
        val customLlmType = LlmType.CLAUDE_3_SONNET
        val expectedResponse = "Generated contribution"

        val requestSlot = slot<LlmRequest>()
        coEvery {
            llmClient.generateText(capture(requestSlot))
        } returns expectedResponse

        // when
        contributionLlmService.generateContribution(
            agentSystemPrompt = systemPrompt,
            discussionTopic = topic,
            previousContributions = emptyList(),
            currentSummary = null,
            llmType = customLlmType
        )

        // then
        assertThat(requestSlot.captured.model).isEqualTo(customLlmType.modelName)
    }

    @Test
    fun `should propagate LLM errors`(): Unit = runBlocking {
        // given
        val systemPrompt = "You are a helpful assistant"
        val topic = "Climate Change"

        coEvery {
            llmClient.generateText(any())
        } throws LlmException.ApiError("API Error")

        // when/then
        assertThrows<LlmException.ApiError> {
            contributionLlmService.generateContribution(
                agentSystemPrompt = systemPrompt,
                discussionTopic = topic,
                previousContributions = emptyList(),
                currentSummary = null
            )
        }
    }

    @Test
    fun `should properly format prompt with multiple previous contributions`(): Unit = runBlocking {
        // given
        val systemPrompt = "You are a helpful assistant"
        val topic = "Climate Change"
        val previousContributions = listOf(
            "First point about climate",
            "Second point about environment",
            "Third point about solutions"
        )
        val expectedResponse = "Generated contribution"

        val requestSlot = slot<LlmRequest>()
        coEvery {
            llmClient.generateText(capture(requestSlot))
        } returns expectedResponse

        // when
        contributionLlmService.generateContribution(
            agentSystemPrompt = systemPrompt,
            discussionTopic = topic,
            previousContributions = previousContributions,
            currentSummary = null
        )

        // then
        val prompt = requestSlot.captured.userPrompt
        assertThat(prompt).contains("1. First point about climate")
        assertThat(prompt).contains("2. Second point about environment")
        assertThat(prompt).contains("3. Third point about solutions")
        assertThat(prompt.indexOf("1.")).isLessThan(prompt.indexOf("2."))
        assertThat(prompt.indexOf("2.")).isLessThan(prompt.indexOf("3."))
    }
} 