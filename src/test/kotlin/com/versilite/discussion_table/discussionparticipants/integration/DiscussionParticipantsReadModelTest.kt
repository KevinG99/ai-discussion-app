package com.versilite.discussion_table.discussionparticipants.integration

import com.versilite.discussion_table.common.support.BaseIntegrationTest
import com.versilite.discussion_table.common.support.awaitUntilAssserted
import com.versilite.discussion_table.discussionparticipants.DiscussionParticipantsReadModel
import com.versilite.discussion_table.discussionparticipants.DiscussionParticipantsReadModelQuery
import com.versilite.discussion_table.domain.commands.agentjoinsdiscussion.AgentJoinsDiscussionCommand
import com.versilite.discussion_table.domain.commands.discussionsetup.SetupDiscussionCommand
import com.versilite.discussion_table.domain.commands.humanjoinsdiscussion.HumanJoinsDiscussionCommand
import org.assertj.core.api.Assertions.assertThat
import org.axonframework.commandhandling.gateway.CommandGateway
import org.axonframework.queryhandling.QueryGateway
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.util.*

class DiscussionParticipantsReadModelTest : BaseIntegrationTest() {

    @Autowired
    private lateinit var commandGateway: CommandGateway

    @Autowired
    private lateinit var queryGateway: QueryGateway

    @Test
    fun `should track participants when agents and humans join discussion`() {
        // Given
        val discussionId = UUID.randomUUID()
        val agentId = UUID.randomUUID()
        val humanId = UUID.randomUUID()

        // Setup the discussion first
        val setupCommand = SetupDiscussionCommand(
            discussionId = discussionId,
            topic = "Test Discussion"
        )
        commandGateway.sendAndWait<Unit>(setupCommand)

        // When an agent joins
        val agentJoinsCommand = AgentJoinsDiscussionCommand(
            participantId = agentId,
            discussionId = discussionId
        )
        commandGateway.sendAndWait<Unit>(agentJoinsCommand)

        // And a human joins
        val humanJoinsCommand = HumanJoinsDiscussionCommand(
            participantId = humanId,
            discussionId = discussionId
        )
        commandGateway.sendAndWait<Unit>(humanJoinsCommand)

        // Then
        awaitUntilAssserted {
            val readModel = queryGateway.query(
                DiscussionParticipantsReadModelQuery(discussionId),
                DiscussionParticipantsReadModel::class.java
            ).get()

            assertThat(readModel).isNotNull
            assertThat(readModel.discussionId).isEqualTo(discussionId)
            assertThat(readModel.participants)
                .containsAll(listOf(agentId, humanId))
                .hasSize(2)
        }
    }
}
