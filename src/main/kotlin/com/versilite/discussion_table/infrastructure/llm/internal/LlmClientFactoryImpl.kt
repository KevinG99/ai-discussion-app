package com.versilite.discussion_table.infrastructure.llm.internal

import com.versilite.discussion_table.infrastructure.llm.api.LlmClientFactory
import com.versilite.discussion_table.infrastructure.llm.api.LlmService
import com.versilite.discussion_table.infrastructure.llm.api.LlmType
import com.versilite.discussion_table.infrastructure.llm.clients.AnthropicClient
import com.versilite.discussion_table.infrastructure.llm.clients.GeminiClient
import com.versilite.discussion_table.infrastructure.llm.clients.OpenAiClient
import org.springframework.stereotype.Component

@Component
class LlmClientFactoryImpl(
    private val openAiClient: OpenAiClient,
    private val anthropicClient: AnthropicClient,
    private val geminiClient: GeminiClient
) : LlmClientFactory {
    override fun getClient(llmType: LlmType): LlmService {
        return when (llmType.provider) {
            "OPENAI" -> openAiClient
            "ANTHROPIC" -> anthropicClient
            "GOOGLE" -> geminiClient
            else -> throw IllegalArgumentException("Unknown provider: ${llmType.provider}")
        }
    }
}
