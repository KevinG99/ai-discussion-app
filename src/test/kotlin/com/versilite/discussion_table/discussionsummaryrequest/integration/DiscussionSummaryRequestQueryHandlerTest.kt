package com.versilite.discussion_table.discussionsummaryrequest.integration

import com.versilite.discussion_table.common.support.BaseIntegrationTest
import com.versilite.discussion_table.common.support.awaitUntilAssserted
import com.versilite.discussion_table.discussionsummaryrequest.DiscussionSummaryRequestData
import com.versilite.discussion_table.discussionsummaryrequest.DiscussionSummaryRequestQuery
import com.versilite.discussion_table.domain.commands.contributetodiscussion.ContributeToDiscussionCommand
import com.versilite.discussion_table.domain.commands.discussionsetup.SetupDiscussionCommand
import com.versilite.discussion_table.domain.commands.humanjoinsdiscussion.HumanJoinsDiscussionCommand
import org.assertj.core.api.Assertions.assertThat
import org.axonframework.commandhandling.gateway.CommandGateway
import org.axonframework.queryhandling.QueryGateway
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import java.util.*
import java.util.concurrent.ExecutionException

class DiscussionSummaryRequestQueryHandlerTest : BaseIntegrationTest() {

    @Autowired
    private lateinit var commandGateway: CommandGateway

    @Autowired
    private lateinit var queryGateway: QueryGateway

    @Test
    fun `should return summary data with contributor ids when discussion exists`() {
        // Given
        val discussionId = UUID.randomUUID()
        val participant1Id = UUID.randomUUID()
        val participant2Id = UUID.randomUUID()
        val topic = "Test Discussion"

        // Setup discussion
        commandGateway.sendAndWait<Unit>(
            SetupDiscussionCommand(discussionId = discussionId, topic = topic)
        )

        // Add participants
        commandGateway.sendAndWait<Unit>(
            HumanJoinsDiscussionCommand(discussionId = discussionId, participantId = participant1Id)
        )
        commandGateway.sendAndWait<Unit>(
            HumanJoinsDiscussionCommand(discussionId = discussionId, participantId = participant2Id)
        )

        // Make contributions
        commandGateway.sendAndWait<Unit>(
            ContributeToDiscussionCommand(
                discussionId = discussionId,
                participantId = participant1Id,
                contribution = "First contribution"
            )
        )
        commandGateway.sendAndWait<Unit>(
            ContributeToDiscussionCommand(
                discussionId = discussionId,
                participantId = participant2Id,
                contribution = "Second contribution"
            )
        )

        // Then
        awaitUntilAssserted {
            val result =
                queryGateway
                    .query(
                        DiscussionSummaryRequestQuery(discussionId),
                        DiscussionSummaryRequestData::class.java
                    )
                    .get()

            assertThat(result).isNotNull
            assertThat(result.summaryId).isNotNull
            assertThat(result.firstRoundContributorIds)
                .containsExactlyInAnyOrder(participant1Id, participant2Id)
        }
    }

    @Test
    fun `should throw exception when discussion does not exist`() {
        // Given
        val nonExistentDiscussionId = UUID.randomUUID()

        // Then
        assertThrows<ExecutionException> {
            queryGateway
                .query(
                    DiscussionSummaryRequestQuery(nonExistentDiscussionId),
                    DiscussionSummaryRequestData::class.java
                )
                .get()
        }
    }
}
