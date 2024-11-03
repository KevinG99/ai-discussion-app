package com.versilite.discussion_table.configurellmtype

import com.versilite.discussion_table.domain.AgentAggregate
import com.versilite.discussion_table.domain.commands.configurellmtype.ConfigureLlmTypeCommand
import com.versilite.discussion_table.events.AgentRegisteredEvent
import com.versilite.discussion_table.events.LlmTypeConfiguredEvent
import com.versilite.discussion_table.gatherLLMTypes.LlmTypeInfo
import com.versilite.discussion_table.gatherLLMTypes.LlmTypeService
import io.mockk.every
import io.mockk.mockk
import org.axonframework.modelling.command.AggregateNotFoundException
import org.axonframework.test.aggregate.AggregateTestFixture
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.*

class ConfigureLlmTypeTest {
    private lateinit var fixture: AggregateTestFixture<AgentAggregate>
    private val llmTypeService = mockk<LlmTypeService>()

    @BeforeEach
    fun setUp() {
        fixture = AggregateTestFixture(AgentAggregate::class.java)
        fixture.registerInjectableResource(llmTypeService)

        // Setup default mock behavior
        every { llmTypeService.validateAndGetLlmType("GPT_4_TURBO") } returns LlmTypeInfo(
            name = "GPT_4_TURBO",
            provider = "OPENAI",
            modelName = "gpt-4-turbo-preview",
            maxTokens = 128000
        )
    }

    @Test
    fun `should configure llm type for registered agent`() {
        val aggregateId = UUID.randomUUID()

        fixture
            .given(
                AgentRegisteredEvent(
                    aggregateId = aggregateId,
                    agent_name = "test-agent",
                    system_prompt = "test prompt",
                )
            )
            .`when`(
                ConfigureLlmTypeCommand(
                    aggregateId = aggregateId,
                    llmType = "GPT_4_TURBO"
                )
            )
            .expectSuccessfulHandlerExecution()
            .expectEvents(
                LlmTypeConfiguredEvent(
                    aggregateId = aggregateId,
                    llmType = "GPT_4_TURBO",
                    provider = "OPENAI",
                    modelName = "gpt-4-turbo-preview",
                    maxTokens = 128000
                )
            )
    }

    @Test
    fun `should reject llm type configuration for unregistered agent`() {
        fixture
            .givenNoPriorActivity()
            .`when`(
                ConfigureLlmTypeCommand(
                    aggregateId = UUID.randomUUID(),
                    llmType = "GPT_4_TURBO"
                )
            )
            .expectException(AggregateNotFoundException::class.java)
    }

    @Test
    fun `should reject invalid llm type`() {
        val aggregateId = UUID.randomUUID()

        every { llmTypeService.validateAndGetLlmType("INVALID_TYPE") } throws
                IllegalArgumentException("Invalid LLM type")

        fixture
            .given(
                AgentRegisteredEvent(
                    aggregateId = aggregateId,
                    agent_name = "test-agent",
                    system_prompt = "test prompt",
                )
            )
            .`when`(
                ConfigureLlmTypeCommand(
                    aggregateId = aggregateId,
                    llmType = "INVALID_TYPE"
                )
            )
            .expectException(IllegalArgumentException::class.java)
    }
}
