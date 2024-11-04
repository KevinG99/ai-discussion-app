package com.versilite.discussion_table.automaticaisatisfaction

import com.ninjasquad.springmockk.MockkBean
import com.versilite.discussion_table.automaticaisatisfaction.internal.SatisfactionLlmService
import com.versilite.discussion_table.common.support.BaseIntegrationTest
import com.versilite.discussion_table.common.support.StreamAssertions
import com.versilite.discussion_table.common.support.awaitUntilAssserted
import com.versilite.discussion_table.domain.commands.agentjoinsdiscussion.AgentJoinsDiscussionCommand
import com.versilite.discussion_table.domain.commands.contributetodiscussion.ContributeToDiscussionCommand
import com.versilite.discussion_table.domain.commands.definemoderator.DefineModeratorCommand
import com.versilite.discussion_table.domain.commands.discussionsetup.SetupDiscussionCommand
import com.versilite.discussion_table.domain.commands.humanjoinsdiscussion.HumanJoinsDiscussionCommand
import com.versilite.discussion_table.domain.commands.registeragent.RegisterAgentCommand
import com.versilite.discussion_table.domain.commands.setnextcontributor.SetNextContributorCommand
import com.versilite.discussion_table.events.FirstRoundCompletedEvent
import com.versilite.discussion_table.events.ParticipantSatisfactionRecordedEvent
import com.versilite.discussion_table.events.SatisfactionAssessmentFailedEvent
import com.versilite.discussion_table.summarization.internal.SummaryLlmService
import io.mockk.coEvery
import kotlinx.coroutines.runBlocking
import org.axonframework.commandhandling.gateway.CommandGateway
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.util.*

class AutomaticAiSatisfactionProcessorTest : BaseIntegrationTest() {

    @Autowired
    private lateinit var commandGateway: CommandGateway

    @Autowired
    private lateinit var streamAssertions: StreamAssertions

    @MockkBean
    private lateinit var satisfactionLlmService: SatisfactionLlmService

    @MockkBean
    private lateinit var summaryLlmService: SummaryLlmService

    @BeforeEach
    fun setUp() {
        coEvery {
            summaryLlmService.generateSummary(any(), any())
        } returns "This is a summary"
    }

    @Test
    fun `should handle failure in satisfaction assessment`() = runBlocking {
        // Given
        val discussionId = UUID.randomUUID()
        val agentId = UUID.randomUUID()
        val moderatorId = UUID.randomUUID()
        val contribution = "This is an AI contribution"
        val errorMessage = "Failed to assess satisfaction"

        // Mock satisfaction assessment failure - note we're not matching specific system prompt
        coEvery {
            satisfactionLlmService.assessSatisfaction(
                agentSystemPrompt = any(),  // Use any() instead of specific value
                contribution = contribution
            )
        } throws RuntimeException(errorMessage)

        // Register AI agent first
        commandGateway.sendAndWait<Unit>(
            RegisterAgentCommand(
                aggregateId = agentId,
                agent_name = "Test Agent",
                system_prompt = "You are a helpful AI assistant"
            )
        )

        // Setup discussion
        commandGateway.sendAndWait<Unit>(
            SetupDiscussionCommand(discussionId = discussionId, topic = "Test Discussion")
        )

        // Add participants
        commandGateway.sendAndWait<Unit>(
            AgentJoinsDiscussionCommand(
                discussionId = discussionId,
                participantId = agentId
            )
        )
        commandGateway.sendAndWait<Unit>(
            HumanJoinsDiscussionCommand(
                discussionId = discussionId,
                participantId = moderatorId
            )
        )

        // Define moderator
        commandGateway.sendAndWait<Unit>(
            DefineModeratorCommand(
                discussionId = discussionId,
                moderatorId = moderatorId
            )
        )

        // Complete first round
        commandGateway.sendAndWait<Unit>(
            ContributeToDiscussionCommand(
                discussionId = discussionId,
                participantId = moderatorId,
                contribution = "First contribution"
            )
        )
        commandGateway.sendAndWait<Unit>(
            ContributeToDiscussionCommand(
                discussionId = discussionId,
                participantId = agentId,
                contribution = "Second contribution"
            )
        )

        awaitUntilAssserted {
            streamAssertions.assertEvent(discussionId.toString()) { event ->
                event is FirstRoundCompletedEvent
            }
        }

        // When making a subsequent contribution
        commandGateway.sendAndWait<Unit>(
            ContributeToDiscussionCommand(
                discussionId = discussionId,
                participantId = moderatorId,
                contribution = contribution
            )
        )

        // Then verify failure event is recorded
        awaitUntilAssserted {
            streamAssertions.assertEvent(discussionId.toString()) { event ->
                event is SatisfactionAssessmentFailedEvent &&
                        event.discussionId == discussionId &&
                        event.participantId == agentId &&
                        event.errorMessage.contains(errorMessage)
            }
        }
    }

    @Test
    fun `should silently continue for non-AI participants`() = runBlocking {
        // Given
        val discussionId = UUID.randomUUID()
        val humanId = UUID.randomUUID()
        val moderatorId = UUID.randomUUID()
        val contribution = "This is a human contribution"

        // Setup discussion
        commandGateway.sendAndWait<Unit>(
            SetupDiscussionCommand(discussionId = discussionId, topic = "Test Discussion")
        )

        // Add participants
        commandGateway.sendAndWait<Unit>(
            HumanJoinsDiscussionCommand(
                discussionId = discussionId,
                participantId = humanId
            )
        )
        commandGateway.sendAndWait<Unit>(
            HumanJoinsDiscussionCommand(
                discussionId = discussionId,
                participantId = moderatorId
            )
        )

        // Define moderator
        commandGateway.sendAndWait<Unit>(
            DefineModeratorCommand(
                discussionId = discussionId,
                moderatorId = moderatorId
            )
        )

        // Complete first round
        commandGateway.sendAndWait<Unit>(
            ContributeToDiscussionCommand(
                discussionId = discussionId,
                participantId = humanId,
                contribution = "First contribution"
            )
        )

        // Set next contributor
        commandGateway.sendAndWait<Unit>(
            SetNextContributorCommand(
                discussionId = discussionId,
                nextContributorId = moderatorId,
                moderatorId = moderatorId
            )
        )

        // When making a subsequent contribution
        commandGateway.sendAndWait<Unit>(
            ContributeToDiscussionCommand(
                discussionId = discussionId,
                participantId = moderatorId,
                contribution = "Second contribution"
            )
        )

        awaitUntilAssserted {
            streamAssertions.assertEvent(discussionId.toString()) { event ->
                event is FirstRoundCompletedEvent
            }
        }

        // Set next contributor
        commandGateway.sendAndWait<Unit>(
            SetNextContributorCommand(
                discussionId = discussionId,
                nextContributorId = humanId,
                moderatorId = moderatorId
            )
        )

        // When making a subsequent contribution
        commandGateway.sendAndWait<Unit>(
            ContributeToDiscussionCommand(
                discussionId = discussionId,
                participantId = humanId,
                contribution = contribution
            )
        )

        // Then verify no satisfaction events are recorded
        awaitUntilAssserted {
            streamAssertions.assertEvent(discussionId.toString()) { event ->
                event !is ParticipantSatisfactionRecordedEvent &&
                        event !is SatisfactionAssessmentFailedEvent
            }
        }
    }

    @Test
    fun `should silently continue when not in first round`() = runBlocking {
        // Given
        val discussionId = UUID.randomUUID()
        val agentId = UUID.randomUUID()
        val moderatorId = UUID.randomUUID()
        val contribution = "This is a contribution before first round completion"

        // Setup discussion
        commandGateway.sendAndWait<Unit>(
            SetupDiscussionCommand(discussionId = discussionId, topic = "Test Discussion")
        )

        // Register and configure AI agent
        commandGateway.sendAndWait<Unit>(
            RegisterAgentCommand(
                aggregateId = agentId,
                agent_name = "Test Agent",
                system_prompt = "You are a helpful AI assistant"
            )
        )

        // Add participants
        commandGateway.sendAndWait<Unit>(
            AgentJoinsDiscussionCommand(
                discussionId = discussionId,
                participantId = agentId
            )
        )
        commandGateway.sendAndWait<Unit>(
            HumanJoinsDiscussionCommand(
                discussionId = discussionId,
                participantId = moderatorId
            )
        )

        // Define moderator
        commandGateway.sendAndWait<Unit>(
            DefineModeratorCommand(
                discussionId = discussionId,
                moderatorId = moderatorId
            )
        )

        // When making a contribution (first round not complete)
        commandGateway.sendAndWait<Unit>(
            ContributeToDiscussionCommand(
                discussionId = discussionId,
                participantId = agentId,
                contribution = contribution
            )
        )

        // Then verify no satisfaction events are recorded
        awaitUntilAssserted {
            streamAssertions.assertEvent(discussionId.toString()) { event ->
                event !is ParticipantSatisfactionRecordedEvent &&
                        event !is SatisfactionAssessmentFailedEvent
            }
        }
    }
}