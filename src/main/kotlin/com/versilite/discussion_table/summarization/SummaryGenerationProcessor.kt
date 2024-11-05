package com.versilite.discussion_table.summarization

import com.versilite.discussion_table.common.Processor
import com.versilite.discussion_table.discussioncontributions.DiscussionContributionsReadModel
import com.versilite.discussion_table.discussioncontributions.DiscussionContributionsReadModelQuery
import com.versilite.discussion_table.domain.commands.failedtogeneratediscussionsummary.FailedToGenerateDiscussionSummaryCommand
import com.versilite.discussion_table.domain.commands.generatediscussionsummary.GenerateDiscussionSummaryCommand
import com.versilite.discussion_table.events.DiscussionSummaryRequestedEvent
import com.versilite.discussion_table.summarization.internal.SummaryLlmService
import kotlinx.coroutines.runBlocking
import mu.KotlinLogging
import org.axonframework.commandhandling.gateway.CommandGateway
import org.axonframework.eventhandling.DisallowReplay
import org.axonframework.eventhandling.EventHandler
import org.axonframework.queryhandling.QueryGateway
import org.springframework.stereotype.Component

@Component
@DisallowReplay
class SummaryGenerationProcessor(
    private val commandGateway: CommandGateway,
    private val queryGateway: QueryGateway,
    private val summaryLlmService: SummaryLlmService
) : Processor {
    private val logger = KotlinLogging.logger {}

    @EventHandler
    fun on(event: DiscussionSummaryRequestedEvent) {
        try {
            logger.info { "Generating summary for discussion ${event.discussionId}" }

            // Get all contributions for the discussion
            val contributions =
                queryGateway
                    .query(
                        DiscussionContributionsReadModelQuery(event.discussionId),
                        DiscussionContributionsReadModel::class.java
                    )
                    .join()

            // Filter contributions to only those requested in the event
            val relevantContributions =
                contributions.firstRoundContributions
                    .plus(contributions.subsequentContributions)
                    .filter { it.participantId in event.contributionIds }
                    .map { it.content }

            if (relevantContributions.isEmpty()) {
                logger.warn { "No contributions found to summarize for discussion ${event.discussionId}" }
                return
            }

            val summary = runBlocking { summaryLlmService.generateSummary(relevantContributions) }

            commandGateway.send<Unit>(
                GenerateDiscussionSummaryCommand(
                    summaryId = event.summaryId,
                    discussionId = event.discussionId,
                    content = summary,
                    contributionIds = event.contributionIds
                )
            )

            logger.info { "Successfully generated summary for discussion ${event.discussionId}" }
        } catch (e: Exception) {
            commandGateway.send<Unit>(
                FailedToGenerateDiscussionSummaryCommand(
                    summaryId = event.summaryId, discussionId = event.discussionId
                )
            )
            logger.error(e) { "Failed to generate summary for discussion ${event.discussionId}" }
        }
    }
}
