package com.versilite.discussion_table.discussiondetails

import com.versilite.discussion_table.common.support.BaseIntegrationTest
import com.versilite.discussion_table.common.support.awaitUntilAssserted
import com.versilite.discussion_table.domain.commands.agentjoinsdiscussion.AgentJoinsDiscussionCommand
import com.versilite.discussion_table.domain.commands.discussionsetup.SetupDiscussionCommand
import com.versilite.discussion_table.domain.commands.humanjoinsdiscussion.HumanJoinsDiscussionCommand
import org.assertj.core.api.Assertions.assertThat
import org.axonframework.commandhandling.gateway.CommandGateway
import org.axonframework.queryhandling.QueryGateway
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.util.*

class DiscussionDetailsReadModelTest : BaseIntegrationTest() {

    @Autowired
    private lateinit var commandGateway: CommandGateway

    @Autowired
    private lateinit var queryGateway: QueryGateway

    @Test
    fun `should track discussion details including topic and participants`() {
        // Given
        val discussionId = UUID.randomUUID()
        val topic = "Test Discussion Topic"
        val agentId = UUID.randomUUID()
        val humanId = UUID.randomUUID()

        // When setting up discussion
        commandGateway.sendAndWait<Unit>(
            SetupDiscussionCommand(
                discussionId = discussionId,
                topic = topic
            )
        )

        // And agent joins
        commandGateway.sendAndWait<Unit>(
            AgentJoinsDiscussionCommand(
                participantId = agentId,
                discussionId = discussionId
            )
        )

        // And human joins
        commandGateway.sendAndWait<Unit>(
            HumanJoinsDiscussionCommand(
                participantId = humanId,
                discussionId = discussionId
            )
        )

        // Then
        awaitUntilAssserted {
            val readModel = queryGateway.query(
                DiscussionDetailsReadModelQuery(discussionId),
                DiscussionDetailsReadModel::class.java
            ).get()

            assertThat(readModel.discussionId).isEqualTo(discussionId)
            assertThat(readModel.topic).isEqualTo(topic)
            assertThat(readModel.participants)
                .containsAll(listOf(agentId, humanId))
                .hasSize(2)
        }
    }
} 