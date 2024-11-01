package com.versilite.discussion_table.configurellmtype

import com.versilite.discussion_table.domain.AgentAggregate
import com.versilite.discussion_table.domain.commands.configurellmtype.ConfigureLlmTypeCommand
import com.versilite.discussion_table.events.AgentRegisteredEvent
import com.versilite.discussion_table.events.LlmTypeConfiguredEvent
import org.axonframework.modelling.command.AggregateNotFoundException
import org.axonframework.test.aggregate.AggregateTestFixture
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.*

class ConfigureLlmTypeTest {
    private lateinit var fixture: AggregateTestFixture<AgentAggregate>

    @BeforeEach
    fun setUp() {
        fixture = AggregateTestFixture(AgentAggregate::class.java)
    }

    @Test
    fun `should configure llm type for registered agent`() {
        val aggregateId = UUID.randomUUID()
        
        fixture.given(
            AgentRegisteredEvent(
                aggregateId = aggregateId,
                agent_name = "test-agent",
                system_prompt = "test prompt",
                normal_prompt = "normal prompt"
            )
        )
        .`when`(
            ConfigureLlmTypeCommand(
                aggregateId = aggregateId,
                provider = "OPENAI",
                modelName = "gpt-4-turbo-preview",
                maxTokens = 128000
            )
        )
        .expectSuccessfulHandlerExecution()
        .expectEvents(
            LlmTypeConfiguredEvent(
                aggregateId = aggregateId,
                provider = "OPENAI",
                modelName = "gpt-4-turbo-preview",
                maxTokens = 128000
            )
        )
    }

    @Test
    fun `should reject llm type configuration for unregistered agent`() {
        fixture.givenNoPriorActivity()
        .`when`(
            ConfigureLlmTypeCommand(
                aggregateId = UUID.randomUUID(),
                provider = "OPENAI",
                modelName = "gpt-4-turbo-preview",
                maxTokens = 128000
            )
        )
        .expectException(AggregateNotFoundException::class.java)
    }
} 