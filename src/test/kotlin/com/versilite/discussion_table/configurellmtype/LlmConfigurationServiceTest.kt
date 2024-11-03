package com.versilite.discussion_table.configurellmtype

import com.versilite.discussion_table.configurellmtype.internal.LlmConfigurationService
import com.versilite.discussion_table.gatherLLMTypes.LlmTypeInfo
import com.versilite.discussion_table.gatherLLMTypes.LlmTypeService
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals

class LlmConfigurationServiceTest {
    private val llmTypeService = mockk<LlmTypeService>()
    private val service = LlmConfigurationService(llmTypeService)

    @Test
    fun `validateAndGetConfig returns correct configuration for valid type`() {
        val mockLlmType = LlmTypeInfo(
            name = "GPT_4",
            provider = "OPENAI",
            modelName = "gpt-4",
            maxTokens = 8192
        )
        every { llmTypeService.validateAndGetLlmType("GPT_4") } returns mockLlmType

        val config = service.validateAndGetConfig("GPT_4")

        assertEquals("OPENAI", config.provider)
        assertEquals("gpt-4", config.modelName)
        assertEquals(8192, config.maxTokens)
    }

    @Test
    fun `validateAndGetConfig propagates exception for invalid type`() {
        every { llmTypeService.validateAndGetLlmType("INVALID") } throws
                IllegalArgumentException("Invalid LLM type")

        assertThrows<IllegalArgumentException> {
            service.validateAndGetConfig("INVALID")
        }
    }
} 