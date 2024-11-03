package com.versilite.discussion_table.firstroundcompleted

import com.versilite.discussion_table.common.support.BaseIntegrationTest
import com.versilite.discussion_table.common.support.StreamAssertions
import com.versilite.discussion_table.common.support.awaitUntilAssserted
import com.versilite.discussion_table.domain.commands.contributetodiscussion.ContributeToDiscussionCommand
import com.versilite.discussion_table.domain.commands.discussionsetup.SetupDiscussionCommand
import com.versilite.discussion_table.domain.commands.humanjoinsdiscussion.HumanJoinsDiscussionCommand
import com.versilite.discussion_table.events.FirstRoundCompletedEvent
import org.axonframework.commandhandling.gateway.CommandGateway
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.util.*

class FirstRoundCompletionProcessorTest : BaseIntegrationTest() {
    @Autowired
    private lateinit var commandGateway: CommandGateway

    @Autowired
    private lateinit var streamAssertions: StreamAssertions

    @Test
    fun `should complete first round when all participants have contributed`() {
        val discussionId = UUID.randomUUID()
        val participant1Id = UUID.randomUUID()
        val participant2Id = UUID.randomUUID()

        // Setup discussion
        commandGateway.sendAndWait<Unit>(
            SetupDiscussionCommand(
                discussionId = discussionId,
                topic = "Test Discussion"
            )
        )

        // Add participants
        commandGateway.sendAndWait<Unit>(
            HumanJoinsDiscussionCommand(
                discussionId = discussionId,
                participantId = participant1Id
            )
        )
        commandGateway.sendAndWait<Unit>(
            HumanJoinsDiscussionCommand(
                discussionId = discussionId,
                participantId = participant2Id
            )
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

        // Verify FirstRoundCompletedEvent was emitted
        awaitUntilAssserted {
            streamAssertions.assertEvent(discussionId.toString()) {
                it is FirstRoundCompletedEvent && it.discussionId == discussionId
            }
        }
    }
} 