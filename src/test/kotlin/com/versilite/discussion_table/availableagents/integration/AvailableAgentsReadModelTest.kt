package com.versilite.discussion_table.availableagents.integration

import com.versilite.discussion_table.availableagents.AvailableAgentsReadModel
import com.versilite.discussion_table.availableagents.AvailableAgentsReadModelQuery
import com.versilite.discussion_table.common.support.BaseIntegrationTest
import com.versilite.discussion_table.common.support.awaitUntilAssserted
import com.versilite.discussion_table.domain.commands.configurellmtype.ConfigureLlmTypeCommand
import com.versilite.discussion_table.domain.commands.registeragent.RegisterAgentCommand
import org.assertj.core.api.Assertions.assertThat
import org.axonframework.commandhandling.gateway.CommandGateway
import org.axonframework.queryhandling.QueryGateway
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.util.*

class AvailableAgentsReadModelTest : BaseIntegrationTest() {

    @Autowired
    private lateinit var commandGateway: CommandGateway

    @Autowired
    private lateinit var queryGateway: QueryGateway

    @Test
    fun `should create available agent`() {
        // Given
        val aggregateId = UUID.randomUUID()
        val agentName = "Test_Agent"
        val systemPrompt = "Test system prompt"

        val registerCommand = RegisterAgentCommand(
            aggregateId = aggregateId,
            agent_name = agentName,
            system_prompt = systemPrompt
        )

        // When registering the agent
        commandGateway.sendAndWait<Unit>(registerCommand)

        // Then verify registration
        awaitUntilAssserted {
            val readModel = queryGateway
                .query(AvailableAgentsReadModelQuery(aggregateId), AvailableAgentsReadModel::class.java)
                .get()

            assertThat(readModel.data.aggregateId).isEqualTo(aggregateId)
            assertThat(readModel.data.agent_name).isEqualTo(agentName)
            assertThat(readModel.data.system_prompt).isEqualTo(systemPrompt)
        }
    }

    @Test
    fun `should update available agent with LLM configuration`() {
        // Given
        val aggregateId = UUID.randomUUID()
        val agentName = "Test_Agent"
        val systemPrompt = "Test system prompt"

        // First register the agent
        commandGateway.sendAndWait<Unit>(
            RegisterAgentCommand(
                aggregateId = aggregateId,
                agent_name = agentName,
                system_prompt = systemPrompt
            )
        )

        // Wait for the agent to be registered
        awaitUntilAssserted {
            val readModel = queryGateway
                .query(AvailableAgentsReadModelQuery(aggregateId), AvailableAgentsReadModel::class.java)
                .get()
            assertThat(readModel.data.aggregateId).isEqualTo(aggregateId)
        }

        // When configuring LLM
        val configureLLMCommand = ConfigureLlmTypeCommand(
            aggregateId = aggregateId,
            maxTokens = 4000,
            modelName = "gpt-4",
            provider = "OpenAI"
        )

        commandGateway.sendAndWait<Unit>(configureLLMCommand)

        // Then verify LLM configuration
        awaitUntilAssserted {
            val readModel = queryGateway
                .query(AvailableAgentsReadModelQuery(aggregateId), AvailableAgentsReadModel::class.java)
                .get()

            assertThat(readModel.data.maxTokens).isEqualTo(4000)
            assertThat(readModel.data.modelName).isEqualTo("gpt-4")
            assertThat(readModel.data.provider).isEqualTo("OpenAI")
            // Verify original data is still present
            assertThat(readModel.data.agent_name).isEqualTo(agentName)
            assertThat(readModel.data.system_prompt).isEqualTo(systemPrompt)
        }
    }

    @Test
    fun `should return null for non-existent agent`() {
        // Given
        val nonExistentId = UUID.randomUUID()

        // When & Then
        val readModel = queryGateway
            .query(AvailableAgentsReadModelQuery(nonExistentId), AvailableAgentsReadModel::class.java)
            .get()

        assertThat(readModel).isNull()
    }
} 