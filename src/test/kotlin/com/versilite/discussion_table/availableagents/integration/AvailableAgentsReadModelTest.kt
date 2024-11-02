package com.versilite.discussion_table.availableagents.integration

import com.versilite.discussion_table.availableagents.AgentQuery
import com.versilite.discussion_table.availableagents.AvailableAgentsReadModel
import com.versilite.discussion_table.common.support.BaseIntegrationTest
import com.versilite.discussion_table.common.support.RandomData
import com.versilite.discussion_table.common.support.awaitUntilAssserted
import com.versilite.discussion_table.domain.commands.configurellmtype.ConfigureLlmTypeCommand
import com.versilite.discussion_table.domain.commands.registeragent.RegisterAgentCommand
import org.assertj.core.api.Assertions.assertThat
import org.axonframework.commandhandling.gateway.CommandGateway
import org.axonframework.queryhandling.QueryGateway
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import java.util.*
import java.util.concurrent.ExecutionException

class AvailableAgentsReadModelTest : BaseIntegrationTest() {

    @Autowired
    private lateinit var commandGateway: CommandGateway

    @Autowired
    private lateinit var queryGateway: QueryGateway

    @Test
    fun `should create available agent`() {
        // Given
        val aggregateId = UUID.randomUUID()

        val registerCommand = RandomData.newInstance<RegisterAgentCommand> {
            this.aggregateId = aggregateId
            this.agent_name = "Test_Agent"
            this.system_prompt = "Test system prompt"
        }

        // When registering the agent
        commandGateway.sendAndWait<Unit>(registerCommand)

        // Then verify registration
        awaitUntilAssserted {
            val readModel = queryGateway
                .query(AgentQuery(aggregateId), AvailableAgentsReadModel::class.java)

            assertThat(readModel.get().data.aggregateId).isEqualTo(aggregateId)
            assertThat(readModel.get().data.agent_name).isEqualTo(registerCommand.agent_name)
            assertThat(readModel.get().data.system_prompt).isEqualTo(registerCommand.system_prompt)
        }
    }

    @Test
    fun `should update available agent with LLM configuration`() {
        // Given
        val aggregateId = UUID.randomUUID()

        val registerCommand = RandomData.newInstance<RegisterAgentCommand> {
            this.aggregateId = aggregateId
            this.agent_name = "Test_Agent"
            this.system_prompt = "Test system prompt"
        }

        // First register the agent
        commandGateway.sendAndWait<Unit>(registerCommand)

        // Wait for the agent to be registered
        awaitUntilAssserted {
            val readModel = queryGateway
                .query(AgentQuery(aggregateId), AvailableAgentsReadModel::class.java)

            assertThat(readModel.get().data.aggregateId).isEqualTo(aggregateId)
            assertThat(readModel.get().data.agent_name).isEqualTo(registerCommand.agent_name)
            assertThat(readModel.get().data.system_prompt).isEqualTo(registerCommand.system_prompt)
        }

        // When configuring LLM
        val configureLLMCommand = RandomData.newInstance<ConfigureLlmTypeCommand> {
            this.aggregateId = aggregateId
            this.maxTokens = 4000
            this.modelName = "gpt-4"
            this.provider = "OpenAI"
        }

        commandGateway.sendAndWait<Unit>(configureLLMCommand)

        // Then verify LLM configuration
        awaitUntilAssserted {
            val readModel = queryGateway
                .query(AgentQuery(aggregateId), AvailableAgentsReadModel::class.java)
                .get()

            assertThat(readModel.data.maxTokens).isEqualTo(configureLLMCommand.maxTokens)
            assertThat(readModel.data.modelName).isEqualTo(configureLLMCommand.modelName)
            assertThat(readModel.data.provider).isEqualTo(configureLLMCommand.provider)
            // Verify original data is still present
            assertThat(readModel.data.agent_name).isEqualTo(registerCommand.agent_name)
            assertThat(readModel.data.system_prompt).isEqualTo(registerCommand.system_prompt)
        }
    }

    @Test
    fun `should throw exception for non-existent agent`() {
        // Given
        val nonExistentId = UUID.randomUUID()

        // When & Then
        val exception = assertThrows<ExecutionException> {
            queryGateway
                .query(AgentQuery(nonExistentId), AvailableAgentsReadModel::class.java)
                .get()
        }

        assertThat(exception.cause).isInstanceOf(IllegalStateException::class.java)
        assertThat(exception.cause?.message).isEqualTo("Agent not found with ID: $nonExistentId")
    }
} 