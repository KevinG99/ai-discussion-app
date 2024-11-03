package com.versilite.discussion_table.gatherLLMTypes

import com.versilite.discussion_table.gatherLLMTypes.internal.LlmTypeServiceImpl
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LlmTypeServiceTest {
    private val service: LlmTypeService = LlmTypeServiceImpl()

    @Test
    fun `getAllLlmTypes returns all available LLM types`() {
        val types = service.getAllLlmTypes()

        assertTrue(types.isNotEmpty())
        assertTrue(types.any { it.name == "GPT_4_TURBO" })
    }

    @Test
    fun `validateAndGetLlmType returns correct type for valid name`() {
        val llmType = service.validateAndGetLlmType("GPT_4_TURBO")

        assertEquals("GPT_4_TURBO", llmType.name)
        assertTrue(llmType.maxTokens > 0)
    }

    @Test
    fun `validateAndGetLlmType throws exception for invalid name`() {
        val exception = assertThrows<IllegalArgumentException> {
            service.validateAndGetLlmType("INVALID_TYPE")
        }

        assertTrue(exception.message?.contains("Invalid LLM type") == true)
        assertTrue(exception.message?.contains("Valid types are:") == true)
    }

    @Test
    fun `getAllLlmTypeNames returns all valid type names`() {
        val typeNames = service.getAllLlmTypeNames()

        assertTrue(typeNames.isNotEmpty())
        assertTrue(typeNames.contains("GPT_4_TURBO"))
    }
} 