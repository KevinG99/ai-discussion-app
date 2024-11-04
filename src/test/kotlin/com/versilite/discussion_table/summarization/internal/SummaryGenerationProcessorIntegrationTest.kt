package com.versilite.discussion_table.summarization.internal

import com.ninjasquad.springmockk.MockkBean
import com.versilite.discussion_table.common.IdGenerator
import com.versilite.discussion_table.common.support.BaseIntegrationTest
import com.versilite.discussion_table.common.support.StreamAssertions
import com.versilite.discussion_table.common.support.awaitUntilAssserted
import com.versilite.discussion_table.domain.commands.contributetodiscussion.ContributeToDiscussionCommand
import com.versilite.discussion_table.domain.commands.discussionsetup.SetupDiscussionCommand
import com.versilite.discussion_table.domain.commands.humanjoinsdiscussion.HumanJoinsDiscussionCommand
import com.versilite.discussion_table.domain.commands.requestdiscussionsummary.RequestDiscussionSummaryCommand
import com.versilite.discussion_table.events.DiscussionSummaryFailedToGenerateEvent
import com.versilite.discussion_table.events.DiscussionSummaryGeneratedEvent
import com.versilite.discussion_table.infrastructure.llm.api.LlmType
import io.mockk.coEvery
import kotlinx.coroutines.runBlocking
import org.axonframework.commandhandling.gateway.CommandGateway
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.MockBean
import java.util.*

class SummaryGenerationProcessorIntegrationTest : BaseIntegrationTest() {
    @Autowired
    private lateinit var commandGateway: CommandGateway

    @Autowired
    private lateinit var streamAssertions: StreamAssertions

    @MockkBean
    private lateinit var summaryLlmService: SummaryLlmService

    @MockBean
    private lateinit var idGenerator: IdGenerator

    @Test
    fun `should generate discussion summary when requested`() = runBlocking {
        // Given
        val discussionId = UUID.randomUUID()
        val summaryId = UUID.randomUUID()
        val participant1Id = UUID.randomUUID()
        val participant2Id = UUID.randomUUID()
        val generatedSummary = "Generated summary of the discussion"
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


        // Mock LLM service
        coEvery {
            summaryLlmService.generateSummary(
                match { contributions ->
                    contributions.size == 2 &&
                            contributions.contains("First contribution") &&
                            contributions.contains("Second contribution")
                },
                LlmType.CLAUDE_3_SONNET
            )
        } returns generatedSummary

        // When
        commandGateway.sendAndWait<Unit>(
            RequestDiscussionSummaryCommand(
                discussionId = discussionId,
                summaryId = summaryId,
                contributionIds = listOf(participant1Id, participant2Id)
            )
        )


        awaitUntilAssserted {
            streamAssertions.assertEvent(summaryId.toString()) { event ->
                event is DiscussionSummaryGeneratedEvent &&
                        event.discussionId == discussionId &&
                        event.summaryId == summaryId &&
                        event.content == generatedSummary &&
                        event.contributionIds.containsAll(listOf(participant1Id, participant2Id))
            }
        }
    }

    @Test
    fun `should handle summary generation failure`() = runBlocking {
        // Given
        val discussionId = UUID.randomUUID()
        val summaryId = UUID.randomUUID()
        val participant1Id = UUID.randomUUID()
        val participant2Id = UUID.randomUUID()

        Mockito.`when`(idGenerator.generateId()).thenReturn(summaryId)

        // Setup discussion and contributions
        commandGateway.sendAndWait<Unit>(
            SetupDiscussionCommand(
                discussionId = discussionId,
                topic = "Test Discussion"
            )
        )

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

        // Mock LLM service to throw exception
        coEvery {
            summaryLlmService.generateSummary(
                match { contributions ->
                    contributions.size == 2 &&
                            contributions.contains("First contribution") &&
                            contributions.contains("Second contribution")
                },
                LlmType.CLAUDE_3_SONNET
            )
        } throws RuntimeException("LLM service failed")

        // When
        commandGateway.sendAndWait<Unit>(
            RequestDiscussionSummaryCommand(
                discussionId = discussionId,
                summaryId = summaryId,
                contributionIds = listOf(participant1Id, participant2Id)
            )
        )

        // Then verify DiscussionSummaryFailedToGenerateEvent was emitted
        awaitUntilAssserted {
            streamAssertions.assertEvent(summaryId.toString()) { event ->
                event is DiscussionSummaryFailedToGenerateEvent &&
                        event.discussionId == discussionId &&
                        event.summaryId == summaryId
            }
        }
    }
}