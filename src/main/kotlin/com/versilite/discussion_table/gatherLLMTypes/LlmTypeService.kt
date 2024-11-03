package com.versilite.discussion_table.gatherLLMTypes

data class LlmTypeInfo(
    val name: String,
    val provider: String,
    val modelName: String,
    val maxTokens: Int
)

interface LlmTypeService {
    fun getAllLlmTypes(): List<LlmTypeInfo>

    fun validateAndGetLlmType(name: String): LlmTypeInfo

    fun getAllLlmTypeNames(): List<String>
}
