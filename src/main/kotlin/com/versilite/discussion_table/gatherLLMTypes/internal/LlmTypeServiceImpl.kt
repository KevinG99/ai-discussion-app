package com.versilite.discussion_table.gatherLLMTypes.internal

import com.versilite.discussion_table.gatherLLMTypes.LlmTypeInfo
import com.versilite.discussion_table.gatherLLMTypes.LlmTypeService
import org.springframework.stereotype.Service

@Service
class LlmTypeServiceImpl : LlmTypeService {
    override fun getAllLlmTypes(): List<LlmTypeInfo> =
        LlmTypes.entries.map { it.toInfo() }

    override fun validateAndGetLlmType(name: String): LlmTypeInfo {
        try {
            return LlmTypes.valueOf(name).toInfo()
        } catch (e: IllegalArgumentException) {
            val validTypes = LlmTypes.entries.joinToString(", ") { it.name }
            throw IllegalArgumentException("Invalid LLM type: $name. Valid types are: $validTypes")
        }
    }

    override fun getAllLlmTypeNames(): List<String> =
        LlmTypes.entries.map { it.name }

    private fun LlmTypes.toInfo() = LlmTypeInfo(
        name = name,
        provider = provider.name,
        modelName = modelName,
        maxTokens = maxTokens
    )
} 