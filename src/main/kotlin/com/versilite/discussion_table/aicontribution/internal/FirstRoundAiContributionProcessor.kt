package com.versilite.discussion_table.aicontribution.internal

import com.versilite.discussion_table.availableagents.AgentQuery
import com.versilite.discussion_table.availableagents.AvailableAgentsReadModel
import com.versilite.discussion_table.contributionstate.ContributionStateQuery
import com.versilite.discussion_table.contributionstate.ContributionStateReadModel
import com.versilite.discussion_table.discussiondetails.DiscussionDetailsReadModel
import com.versilite.discussion_table.discussiondetails.DiscussionDetailsReadModelQuery
import com.versilite.discussion_table.domain.commands.aicontributionfailed.AiContributionFailedCommand
import com.versilite.discussion_table.domain.commands.contributetodiscussion.ContributeToDiscussionCommand
import com.versilite.discussion_table.events.NextContributorSetEvent
import kotlinx.coroutines.runBlocking
import mu.KotlinLogging
import org.axonframework.commandhandling.gateway.CommandGateway
import org.axonframework.eventhandling.DisallowReplay
import org.axonframework.eventhandling.EventHandler
import org.axonframework.queryhandling.QueryGateway
import org.springframework.stereotype.Component

@Component
@DisallowReplay
class FirstRoundAiContributionProcessor(
    private val commandGateway: CommandGateway,
    private val queryGateway: QueryGateway,
    private val contributionLlmService: ContributionLlmService
) {
    private val logger = KotlinLogging.logger {}

    @EventHandler
    fun on(event: NextContributorSetEvent) {
        try {
            // Check if we're still in first round
            val state =
                queryGateway
                    .query(
                        ContributionStateQuery(event.discussionId),
                        ContributionStateReadModel::class.java
                    )
                    .join()

            if (state.isFirstRoundComplete) {
                return // Let the subsequent processor handle it
            }

            // Check if next contributor is an AI agent
            val agentDetails =
                queryGateway
                    .query(AgentQuery(event.nextContributorId), AvailableAgentsReadModel::class.java)
                    .runCatching { join() }
                    .getOrElse {
                return
                    }

            // Get discussion details for topic
            val discussionDetails =
                queryGateway
                    .query(
                        DiscussionDetailsReadModelQuery(event.discussionId),
                        DiscussionDetailsReadModel::class.java
                    )
                    .join()

            // Generate AI contribution
            val contribution = runBlocking {
                contributionLlmService.generateContribution(
                    agentSystemPrompt = agentDetails.data.system_prompt ?: "",
                    discussionTopic = discussionDetails.topic ?: "",
                    previousContributions = emptyList(), // First round has no previous contributions
                    currentSummary = null // First round has no summary
                )
            }

            // Submit the contribution
            commandGateway.send<Unit>(
                ContributeToDiscussionCommand(
                    discussionId = event.discussionId,
                    participantId = event.nextContributorId,
                    contribution = contribution
                )
            )

            logger.info {
                "Successfully generated and submitted first round AI contribution for discussion ${event.discussionId}"
            }
        } catch (e: Exception) {
            logger.error(e) { "Failed to generate AI contribution for discussion ${event.discussionId}" }

            // Send failure command
            commandGateway.send<Unit>(
                AiContributionFailedCommand(
                    discussionId = event.discussionId,
                    participantId = event.nextContributorId,
                    errorMessage = e.message ?: "Unknown error occurred",
                    isFirstRound = true
                )
            )
        }
    }
}
