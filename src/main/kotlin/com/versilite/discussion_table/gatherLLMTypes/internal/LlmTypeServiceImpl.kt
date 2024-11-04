package com.versilite.discussion_table.gatherLLMTypes.internal

import com.versilite.discussion_table.gatherLLMTypes.LlmTypeInfo
import com.versilite.discussion_table.gatherLLMTypes.LlmTypeService
import com.versilite.discussion_table.infrastructure.llm.api.LlmType
import org.springframework.stereotype.Service

@Service
class LlmTypeServiceImpl : LlmTypeService {
    override fun getAllLlmTypes(): List<LlmTypeInfo> =
        LlmType.values().map { it.toInfo() }

    override fun validateAndGetLlmType(name: String): LlmTypeInfo {
        try {
            return LlmType.valueOf(name).toInfo()
        } catch (e: IllegalArgumentException) {
            val validTypes = LlmType.values().joinToString(", ") { it.name }
            throw IllegalArgumentException("Invalid LLM type: $name. Valid types are: $validTypes")
        }
    }

    override fun getAllLlmTypeNames(): List<String> =
        LlmType.values().map { it.name }

    private fun LlmType.toInfo() = LlmTypeInfo(
        name = name,
        provider = provider,
        modelName = modelName,
        maxTokens = maxTokens
    )
}
