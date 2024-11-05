package com.versilite.discussion_table.summarization.internal

import com.versilite.discussion_table.infrastructure.llm.api.LlmClientFactory
import com.versilite.discussion_table.infrastructure.llm.api.LlmContext
import com.versilite.discussion_table.infrastructure.llm.api.LlmRequest
import com.versilite.discussion_table.infrastructure.llm.api.LlmType
import org.springframework.stereotype.Service

@Service
class SummaryLlmService(private val llmClientFactory: LlmClientFactory) {
    private val summarySystemPrompt =
        """
        You are a discussion summarizer. Create a shared document that everyone consents to as correct.
        Focus on key points, main arguments, and areas of agreement/disagreement.
        Keep the summary objective and maintain the context of the discussion.
    """
            .trimIndent()

    suspend fun generateSummary(
        contributions: List<String>,
        llmType: LlmType = LlmType.CLAUDE_3_SONNET
    ): String {
        val client = llmClientFactory.getClient(llmType)

        return client.generateText(
            LlmRequest(
                systemPrompt = summarySystemPrompt,
                userPrompt = buildSummaryPrompt(contributions),
                context = LlmContext(previousMessages = contributions),
                model = llmType.modelName
            )
        )
    }

    private fun buildSummaryPrompt(contributions: List<String>): String {
        return buildString {
            appendLine("Please summarize the following discussion contributions:")
            appendLine()
            contributions.forEachIndexed { index, contribution ->
                appendLine("Contribution ${index + 1}:")
                appendLine(contribution)
                appendLine()
            }
            appendLine(
                "Create a comprehensive summary that captures the key points and progression of the discussion."
            )
        }
    }
}
