package com.versilite.discussion_table.automaticaisatisfaction

import com.versilite.discussion_table.automaticaisatisfaction.internal.SatisfactionLlmService
import com.versilite.discussion_table.availableagents.AgentQuery
import com.versilite.discussion_table.availableagents.AvailableAgentsReadModel
import com.versilite.discussion_table.contributionstate.ContributionStateQuery
import com.versilite.discussion_table.contributionstate.ContributionStateReadModel
import com.versilite.discussion_table.discussionparticipants.DiscussionParticipantsReadModel
import com.versilite.discussion_table.discussionparticipants.DiscussionParticipantsReadModelQuery
import com.versilite.discussion_table.domain.commands.failsatisfactionassesment.FailSatisfactionAssesmentCommand
import com.versilite.discussion_table.domain.commands.recordparticipantsatisfaction.RecordParticipantSatisfactionCommand
import com.versilite.discussion_table.events.ContributionMadeEvent
import kotlinx.coroutines.runBlocking
import mu.KotlinLogging
import org.axonframework.commandhandling.gateway.CommandGateway
import org.axonframework.eventhandling.EventHandler
import org.axonframework.queryhandling.QueryGateway
import org.springframework.stereotype.Component

@Component
class AutomaticAiSatisfactionProcessor(
    private val commandGateway: CommandGateway,
    private val queryGateway: QueryGateway,
    private val satisfactionLlmService: SatisfactionLlmService
) {
    private val logger = KotlinLogging.logger {}

    @EventHandler
    fun on(event: ContributionMadeEvent) {
        val contributionState =
            queryGateway
                .query(
                    ContributionStateQuery(event.discussionId), ContributionStateReadModel::class.java
                )
                .get()
        if (!contributionState.isFirstRoundComplete) return

        val discussionParticipants =
            queryGateway
                .query(
                    DiscussionParticipantsReadModelQuery(event.discussionId),
                    DiscussionParticipantsReadModel::class.java
                )
                .join()

        discussionParticipants.participants.forEach { participantId ->
            try {
                val agentDetails =
                    queryGateway
                        .query(AgentQuery(participantId), AvailableAgentsReadModel::class.java)
                        .join()

                try {
                    val satisfactionResult = runBlocking {
                        satisfactionLlmService.assessSatisfaction(
                            agentSystemPrompt = agentDetails.data.system_prompt ?: "",
                            contribution = event.contribution
                        )
                    }

                    commandGateway.send<Unit>(
                        RecordParticipantSatisfactionCommand(
                            discussionId = event.discussionId,
                            participantId = participantId,
                            isSatisfied = satisfactionResult.isSatisfied,
                            reason = satisfactionResult.reason
                        )
                    )
                } catch (e: Exception) {
                    logger.error(e) { "Failed to assess satisfaction for AI agent $participantId" }
                    commandGateway.send<Unit>(
                        FailSatisfactionAssesmentCommand(
                            discussionId = event.discussionId,
                            participantId = participantId,
                            errorMessage = "Failed to assess AI satisfaction: ${e.message}"
                        )
                    )
                }
            } catch (e: Exception) {
                // Participant is not an AI agent - silently continue
                logger.debug { "Participant $participantId is not an AI agent" }
            }
        }
    }
}
