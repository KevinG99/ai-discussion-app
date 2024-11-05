package com.versilite.discussion_table.gatherLLMTypes

import com.versilite.discussion_table.gatherLLMTypes.internal.GatherLlmTypesQuery
import com.versilite.discussion_table.gatherLLMTypes.internal.GatherLlmTypesQueryHandler
import io.mockk.every
import io.mockk.mockk
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class GatherLlmTypesQueryHandlerTest {
    private val llmTypeService = mockk<LlmTypeService>()
    private val queryHandler = GatherLlmTypesQueryHandler(llmTypeService)

    @Test
    fun `should return all available LLM types`() {
        // Given
        val llmTypes =
            listOf(
            LlmTypeInfo("GPT_4_TURBO", "OPENAI", "gpt-4-turbo-preview", 128000),
                LlmTypeInfo("CLAUDE_3_SONNET", "ANTHROPIC", "claude-3-sonnet", 200000)
            )
        every { llmTypeService.getAllLlmTypes() } returns llmTypes

        // When
        val result = queryHandler.handle(GatherLlmTypesQuery())

        // Then
        assertThat(result).hasSize(2)
        assertThat(result[0].name).isEqualTo("GPT_4_TURBO")
        assertThat(result[0].provider).isEqualTo("OPENAI")
        assertThat(result[1].name).isEqualTo("CLAUDE_3_SONNET")
        assertThat(result[1].provider).isEqualTo("ANTHROPIC")
    }
}
