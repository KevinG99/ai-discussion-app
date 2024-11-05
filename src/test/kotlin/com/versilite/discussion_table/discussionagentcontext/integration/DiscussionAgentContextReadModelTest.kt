package com.versilite.discussion_table.discussionagentcontext.integration

import com.versilite.discussion_table.common.support.BaseIntegrationTest
import com.versilite.discussion_table.common.support.RandomData
import com.versilite.discussion_table.common.support.awaitUntilAssserted
import com.versilite.discussion_table.discussionagentcontext.DiscussionAgentContextReadModel
import com.versilite.discussion_table.discussionagentcontext.DiscussionAgentContextReadModelQuery
import com.versilite.discussion_table.discussionagentcontext.DiscussionNotFoundException
import com.versilite.discussion_table.domain.commands.providetopic.ProvideTopicCommand
import com.versilite.discussion_table.domain.commands.registeragent.RegisterAgentCommand
import org.assertj.core.api.Assertions.assertThat
import org.axonframework.commandhandling.gateway.CommandGateway
import org.axonframework.queryhandling.QueryGateway
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import java.util.*
import java.util.concurrent.ExecutionException

@SpringBootTest
class DiscussionAgentContextReadModelTest : BaseIntegrationTest() {

    @Autowired
    private lateinit var commandGateway: CommandGateway

    @Autowired
    private lateinit var queryGateway: QueryGateway

    @Test
    fun `should return discussion context with topic and available agents`() {
        // Given
        val discussionId = UUID.randomUUID()
        val topic = "Test Discussion Topic"

        // First provide the topic to create the discussion
        val provideTopicCommand = ProvideTopicCommand(
            discussionId = discussionId,
            topic = topic
        )
        commandGateway.sendAndWait<Unit>(provideTopicCommand)

        // Then register agents
        val agent1Id = UUID.randomUUID()
        val agent2Id = UUID.randomUUID()

        val registerAgent1Command = RandomData.newInstance<RegisterAgentCommand> {
            this.aggregateId = agent1Id
            this.agent_name = "Agent1"
            this.system_prompt = "System prompt 1"
        }

        val registerAgent2Command = RandomData.newInstance<RegisterAgentCommand> {
            this.aggregateId = agent2Id
            this.agent_name = "Agent2"
            this.system_prompt = "System prompt 2"
        }

        commandGateway.sendAndWait<Unit>(registerAgent1Command)
        commandGateway.sendAndWait<Unit>(registerAgent2Command)

        // When/Then
        awaitUntilAssserted {
            val result = queryGateway
                .query(
                    DiscussionAgentContextReadModelQuery(discussionId),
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

    @Test
    fun `should throw DiscussionNotFoundException when discussion does not exist`() {
        // Given
        val nonExistentDiscussionId = UUID.randomUUID()

        // When/Then
        val exception = assertThrows<ExecutionException> {
            queryGateway
                .query(
                    DiscussionAgentContextReadModelQuery(nonExistentDiscussionId),
                    DiscussionAgentContextReadModel::class.java
                )
                .get()
        }

        assertThat(exception.cause).isInstanceOf(DiscussionNotFoundException::class.java)
        assertThat(exception.cause?.message).contains(nonExistentDiscussionId.toString())
    }
}
