package com.versilite.discussion_table.requestdiscussion

import com.versilite.discussion_table.common.IdGenerator
import com.versilite.discussion_table.common.support.BaseIntegrationTest
import com.versilite.discussion_table.common.support.StreamAssertions
import com.versilite.discussion_table.common.support.awaitUntilAssserted
import com.versilite.discussion_table.domain.commands.contributetodiscussion.ContributeToDiscussionCommand
import com.versilite.discussion_table.domain.commands.discussionsetup.SetupDiscussionCommand
import com.versilite.discussion_table.domain.commands.humanjoinsdiscussion.HumanJoinsDiscussionCommand
import com.versilite.discussion_table.events.DiscussionSummaryRequestedEvent
import org.axonframework.commandhandling.gateway.CommandGateway
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.MockBean
import java.util.*

class FirstRoundSummaryRequestProcessorTest : BaseIntegrationTest() {
    @Autowired
    private lateinit var commandGateway: CommandGateway

    @Autowired
    private lateinit var streamAssertions: StreamAssertions

    @MockBean
    private lateinit var idGenerator: IdGenerator

    @Test
    fun `should request summary when first round is completed`() {
        // Given
        val discussionId = UUID.randomUUID()
        val summaryId = UUID.randomUUID()
        val participant1Id = UUID.randomUUID()
        val participant2Id = UUID.randomUUID()
        Mockito.`when`(idGenerator.generateId()).thenReturn(summaryId)


        // Setup discussion
        commandGateway.sendAndWait<Unit>(
            SetupDiscussionCommand(discussionId = discussionId, topic = "Test Discussion")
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

        // Then verify DiscussionSummaryRequestedEvent was emitted
        awaitUntilAssserted {
            streamAssertions.assertEvent(summaryId.toString()) { event ->
                event is DiscussionSummaryRequestedEvent &&
                        event.discussionId == discussionId &&
                        event.contributionIds.containsAll(listOf(participant1Id, participant2Id))
            }
        }
    }
} 