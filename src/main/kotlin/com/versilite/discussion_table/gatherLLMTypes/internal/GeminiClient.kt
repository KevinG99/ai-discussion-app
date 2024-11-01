package com.versilite.discussion_table.gatherLLMTypes.internal

import org.springframework.stereotype.Component

@Component
data object GeminiClient : LlmClient {
    override suspend fun generateContribution(
        agentSystemPrompt: String,
        discussionTopic: String,
        previousContributions: List<String>,
        currentSummary: String?,
        model: String
    ): String {
        TODO("Not yet implemented")
    }

}