package com.versilite.discussion_table.configurellmtype.internal

import com.versilite.discussion_table.gatherLLMTypes.internal.LlmTypes
import org.springframework.stereotype.Service

data class LlmConfiguration(
    val provider: String,
    val modelName: String,
    val maxTokens: Int
)

@Service
class LlmConfigurationService {
    fun validateAndGetConfig(llmType: String): LlmConfiguration {
        val type = try {
            LlmTypes.valueOf(llmType)
        } catch (e: IllegalArgumentException) {
            throw IllegalArgumentException(
                "Invalid LLM type. Must be one of: ${LlmTypes.values().joinToString()}"
            )
        }
        
        return LlmConfiguration(
            provider = type.provider.name,
            modelName = type.modelName,
            maxTokens = type.maxTokens
        )
    }
} 