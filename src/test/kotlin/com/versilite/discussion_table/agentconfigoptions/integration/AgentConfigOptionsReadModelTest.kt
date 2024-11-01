package com.versilite.discussion_table.agentconfigoptions.integration

import com.versilite.discussion_table.agentconfigoptions.AgentConfigOptionsQuery
import com.versilite.discussion_table.agentconfigoptions.AgentConfigOptionsReadModel
import com.versilite.discussion_table.common.support.BaseIntegrationTest
import com.versilite.discussion_table.common.support.awaitUntilAssserted
import com.versilite.discussion_table.domain.commands.registeragent.RegisterAgentCommand
import org.assertj.core.api.Assertions.assertThat
import org.axonframework.commandhandling.gateway.CommandGateway
import org.axonframework.queryhandling.QueryGateway
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.util.*

class AgentConfigOptionsReadModelTest : BaseIntegrationTest() {

    @Autowired
    private lateinit var commandGateway: CommandGateway

    @Autowired
    private lateinit var queryGateway: QueryGateway

    @Test
    fun `should return registered agents and available LLM types`() {
        // Given
        val aggregateId = UUID.randomUUID()
        val agentName = "Test_Agent"

        val registerCommand = RegisterAgentCommand(
            aggregateId = aggregateId,
            agent_name = agentName,
            system_prompt = "system prompt",
            normal_prompt = "normal prompt"
        )

        // When
        commandGateway.sendAndWait<Unit>(registerCommand)

        // Then
        awaitUntilAssserted {
            val readModel = queryGateway.query(
                AgentConfigOptionsQuery(),
                AgentConfigOptionsReadModel::class.java
            ).get()

            assertThat(readModel.agents).anySatisfy { agent ->
                assertThat(agent.id).isEqualTo(aggregateId)
                assertThat(agent.name).isEqualTo(agentName)
            }
            
            assertThat(readModel.availableLlmTypes).isNotEmpty()
        }
    }
} 