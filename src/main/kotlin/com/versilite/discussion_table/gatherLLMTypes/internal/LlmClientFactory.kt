package com.versilite.discussion_table.gatherLLMTypes.internal

import org.springframework.stereotype.Component


sealed interface LlmClient {
    suspend fun generateContribution(
        agentSystemPrompt: String,
        discussionTopic: String,
        previousContributions: List<String>,
        currentSummary: String?,
        model: String
    ): String
}

@Component
class LlmClientFactory(
    private val openAiClient: OpenAiClient,
    private val anthropicClient: AnthropicClient,
    private val geminiClient: GeminiClient
) {
    fun getClient(llmType: LlmTypes): LlmClient {
        return when (llmType.provider) {
            LlmProvider.OPENAI -> openAiClient
            LlmProvider.ANTHROPIC -> anthropicClient
            LlmProvider.GOOGLE -> geminiClient
        }
    }
}