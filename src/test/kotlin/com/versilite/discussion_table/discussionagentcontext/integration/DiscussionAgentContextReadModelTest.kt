package com.versilite.discussion_table.discussionagentcontext.integration

import com.versilite.discussion_table.common.support.BaseIntegrationTest
import com.versilite.discussion_table.common.support.RandomData
import com.versilite.discussion_table.common.support.awaitUntilAssserted
import com.versilite.discussion_table.discussionagentcontext.DiscussionAgentContextReadModel
import com.versilite.discussion_table.discussionagentcontext.DiscussionAgentContextReadModelQuery
import com.versilite.discussion_table.domain.commands.registeragent.RegisterAgentCommand
import org.assertj.core.api.Assertions.assertThat
import org.axonframework.commandhandling.gateway.CommandGateway
import org.axonframework.queryhandling.QueryGateway
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import java.util.*

@SpringBootTest
class DiscussionAgentContextReadModelTest : BaseIntegrationTest() {

    @Autowired
    private lateinit var commandGateway: CommandGateway

    @Autowired
    private lateinit var queryGateway: QueryGateway

    @Test
    fun `should return discussion context with available agents`() {
        // Given
        val agent1Id = UUID.randomUUID()
        val agent2Id = UUID.randomUUID()

        val registerAgent1Command =
            RandomData.newInstance<RegisterAgentCommand> {
                this.aggregateId = agent1Id
                this.agent_name = "Agent1"
                this.system_prompt = "System prompt 1"
        }

        val registerAgent2Command =
            RandomData.newInstance<RegisterAgentCommand> {
                this.aggregateId = agent2Id
                this.agent_name = "Agent2"
                this.system_prompt = "System prompt 2"
        }

        // When
        commandGateway.sendAndWait<Unit>(registerAgent1Command)
        commandGateway.sendAndWait<Unit>(registerAgent2Command)

        // Then
        awaitUntilAssserted {
            val discussionId = UUID.randomUUID()
            val topic = "Test Topic"

            val result =
                queryGateway
                    .query(
                        DiscussionAgentContextReadModelQuery(discussionId, topic),
                        DiscussionAgentContextReadModel::class.java
                    )
                    .get()

            assertThat(result.discussionId).isEqualTo(discussionId)
            assertThat(result.topic).isEqualTo(topic)

            assertThat(result.availableAgents).hasSize(2)

            val agentIds = result.availableAgents.map { it.data.aggregateId }
            assertThat(agentIds).contains(agent1Id, agent2Id)
        }
    }
}
