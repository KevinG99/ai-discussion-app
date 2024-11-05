package com.versilite.discussion_table.aicontribution.internal

import com.versilite.discussion_table.infrastructure.llm.api.LlmClientFactory
import com.versilite.discussion_table.infrastructure.llm.api.LlmContext
import com.versilite.discussion_table.infrastructure.llm.api.LlmRequest
import com.versilite.discussion_table.infrastructure.llm.api.LlmType
import org.springframework.stereotype.Service

@Service
class ContributionLlmService(private val llmClientFactory: LlmClientFactory) {
    suspend fun generateContribution(
        agentSystemPrompt: String,
        discussionTopic: String,
        previousContributions: List<String>,
        currentSummary: String?,
        llmType: LlmType = LlmType.GPT_4_TURBO
    ): String {
        val client = llmClientFactory.getClient(llmType)

        val userPrompt = buildContributionPrompt(discussionTopic, previousContributions, currentSummary)

        return client.generateText(
            LlmRequest(
                systemPrompt = agentSystemPrompt,
                userPrompt = userPrompt,
                context =
                LlmContext(
                    previousMessages = previousContributions, currentSummary = currentSummary
                ),
                model = llmType.modelName
            )
        )
    }

    private fun buildContributionPrompt(
        topic: String,
        previousContributions: List<String>,
        currentSummary: String?
    ): String {
        return buildString {
            appendLine("Topic: $topic")
            appendLine()

            if (previousContributions.isNotEmpty()) {
                appendLine("Previous contributions:")
                previousContributions.forEachIndexed { index, contribution ->
                    appendLine("${index + 1}. $contribution")
                }
                appendLine()
            }

            if (currentSummary != null) {
                appendLine("Current discussion summary:")
                appendLine(currentSummary)
                appendLine()
            }

            appendLine(
                "Please provide your contribution to this discussion, keeping in mind your role and the context provided."
            )
        }
    }
}
