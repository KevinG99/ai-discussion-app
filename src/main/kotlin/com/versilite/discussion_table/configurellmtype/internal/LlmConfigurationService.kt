package com.versilite.discussion_table.configurellmtype.internal

import com.versilite.discussion_table.gatherLLMTypes.LlmTypeService
import org.springframework.stereotype.Service

data class LlmConfiguration(val provider: String, val modelName: String, val maxTokens: Int)

@Service
class LlmConfigurationService(private val llmTypeService: LlmTypeService) {
    fun validateAndGetConfig(llmTypeName: String): LlmConfiguration {
        val llmType = llmTypeService.validateAndGetLlmType(llmTypeName)
    return LlmConfiguration(
        provider = llmType.provider,
        modelName = llmType.modelName,
        maxTokens = llmType.maxTokens
    )
  }
}
