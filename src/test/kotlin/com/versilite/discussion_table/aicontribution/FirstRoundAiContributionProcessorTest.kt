package com.versilite.discussion_table.aicontribution

import com.versilite.discussion_table.aicontribution.internal.ContributionLlmService
import com.versilite.discussion_table.common.support.BaseIntegrationTest
import com.versilite.discussion_table.common.support.StreamAssertions
import com.versilite.discussion_table.common.support.awaitUntilAssserted
import com.versilite.discussion_table.domain.commands.agentjoinsdiscussion.AgentJoinsDiscussionCommand
import com.versilite.discussion_table.domain.commands.definemoderator.DefineModeratorCommand
import com.versilite.discussion_table.domain.commands.discussionsetup.SetupDiscussionCommand
import com.versilite.discussion_table.domain.commands.humanjoinsdiscussion.HumanJoinsDiscussionCommand
import com.versilite.discussion_table.domain.commands.registeragent.RegisterAgentCommand
import com.versilite.discussion_table.domain.commands.setnextcontributor.SetNextContributorCommand
import com.versilite.discussion_table.events.AiContributionFailedEvent
import com.versilite.discussion_table.events.ContributionMadeEvent
import com.versilite.discussion_table.infrastructure.llm.api.LlmException
import kotlinx.coroutines.runBlocking
import org.axonframework.commandhandling.gateway.CommandGateway
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.MockBean
import java.util.*

class FirstRoundAiContributionProcessorTest : BaseIntegrationTest() {

    @Autowired
    private lateinit var commandGateway: CommandGateway

    @Autowired
    private lateinit var streamAssertions: StreamAssertions

    @MockBean
    private lateinit var contributionLlmService: ContributionLlmService

    @BeforeEach
    fun setUp() {
        Mockito.reset(contributionLlmService)
    }

    @Test
    fun `should generate and submit AI contribution for first round`() {
        // Given
        val discussionId = UUID.randomUUID()
        val agentId = UUID.randomUUID()
        val moderatorId = UUID.randomUUID()
        val topic = "Test Discussion"
        val systemPrompt = "You are a helpful AI assistant"
        val generatedContribution = "This is an AI generated contribution"

        // Setup discussion
        commandGateway.sendAndWait<Unit>(
            SetupDiscussionCommand(discussionId = discussionId, topic = topic)
        )

        // Register and configure AI agent
        commandGateway.sendAndWait<Unit>(
            RegisterAgentCommand(
                aggregateId = agentId,
                agent_name = "Test Agent",
                system_prompt = systemPrompt
            )
        )

        // Add agent to discussion
        commandGateway.sendAndWait<Unit>(
            AgentJoinsDiscussionCommand(
                discussionId = discussionId,
                participantId = agentId
            )
        )
        // Add Human to discussion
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

        // Mock LLM service response
        runBlocking {
            Mockito.`when`(
                contributionLlmService.generateContribution(
                    agentSystemPrompt = systemPrompt,
                    discussionTopic = topic,
                    previousContributions = emptyList(),
                    currentSummary = null
                )
            ).thenReturn(generatedContribution)
        }

        // When setting the AI agent as next contributor
        commandGateway.sendAndWait<Unit>(
            SetNextContributorCommand(
                discussionId = discussionId,
                moderatorId = moderatorId,
                nextContributorId = agentId
            )
        )

        // Then verify contribution was made
        awaitUntilAssserted {
            streamAssertions.assertEvent(discussionId.toString()) { event ->
                event is ContributionMadeEvent &&
                        event.discussionId == discussionId &&
                        event.participantId == agentId &&
                        event.contribution == generatedContribution &&
                        event.isFirstRound
            }
        }
    }

    @Test
    fun `should handle LLM service failure`() {
        // Given
        val discussionId = UUID.randomUUID()
        val agentId = UUID.randomUUID()
        val moderatorId = UUID.randomUUID()
        val topic = "Test Discussion"
        val systemPrompt = "You are a helpful AI assistant"
        val errorMessage = "LLM service unavailable"

        // Setup discussion
        commandGateway.sendAndWait<Unit>(
            SetupDiscussionCommand(discussionId = discussionId, topic = topic)
        )

        // Register and configure AI agent
        commandGateway.sendAndWait<Unit>(
            RegisterAgentCommand(
                aggregateId = agentId,
                agent_name = "Test Agent",
                system_prompt = systemPrompt
            )
        )

        // Add agent to discussion
        commandGateway.sendAndWait<Unit>(
            AgentJoinsDiscussionCommand(
                discussionId = discussionId,
                participantId = agentId
            )
        )

        // Add Human to discussion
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

        // Mock LLM service failure
        runBlocking {
            Mockito.`when`(
                contributionLlmService.generateContribution(
                    agentSystemPrompt = systemPrompt,
                    discussionTopic = topic,
                    previousContributions = emptyList(),
                    currentSummary = null
                )
            ).thenThrow(LlmException.ApiError(errorMessage))
        }

        // When setting the AI agent as next contributor
        commandGateway.sendAndWait<Unit>(
            SetNextContributorCommand(
                discussionId = discussionId,
                nextContributorId = agentId,
                moderatorId = moderatorId
            )
        )

        // Then verify failure event was published
        awaitUntilAssserted {
            streamAssertions.assertEvent(discussionId.toString()) { event ->
                event is AiContributionFailedEvent &&
                        event.discussionId == discussionId &&
                        event.participantId == agentId &&
                        event.errorMessage.contains(errorMessage) &&
                        event.isFirstRound
            }
        }
    }
}