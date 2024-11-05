package com.versilite.discussion_table.requestdiscussion

import com.versilite.discussion_table.common.Processor
import com.versilite.discussion_table.discussionsummaryrequest.DiscussionSummaryRequestData
import com.versilite.discussion_table.discussionsummaryrequest.DiscussionSummaryRequestQuery
import com.versilite.discussion_table.domain.commands.requestdiscussionsummary.RequestDiscussionSummaryCommand
import com.versilite.discussion_table.events.FirstRoundCompletedEvent
import mu.KotlinLogging
import org.axonframework.commandhandling.gateway.CommandGateway
import org.axonframework.eventhandling.DisallowReplay
import org.axonframework.eventhandling.EventHandler
import org.axonframework.queryhandling.QueryGateway
import org.springframework.stereotype.Component

@Component
@DisallowReplay
class FirstRoundSummaryRequestProcessor(
    private val commandGateway: CommandGateway,
    private val queryGateway: QueryGateway
) : Processor {
    private val logger = KotlinLogging.logger {}

    @EventHandler
    fun on(event: FirstRoundCompletedEvent) {
        try {
            logger.info {
                "Requesting summary for completed first round of discussion ${event.discussionId}"
            }

            val summaryData =
                queryGateway
                    .query(
                        DiscussionSummaryRequestQuery(event.discussionId),
                        DiscussionSummaryRequestData::class.java
                    )
                    .join()

            if (summaryData.firstRoundContributorIds.isEmpty()) {
                logger.warn { "No first round contributions found for discussion ${event.discussionId}" }
                return
            }

            commandGateway.send<Unit>(
                RequestDiscussionSummaryCommand(
                    summaryId = summaryData.summaryId,
                    discussionId = event.discussionId,
                    contributionIds = summaryData.firstRoundContributorIds,
                    timeThresholdMs = 10000
                )
            )

            logger.info {
                "Successfully requested summary for discussion ${event.discussionId} " +
                        "with ${summaryData.firstRoundContributorIds.size} contributions"
            }
        } catch (e: Exception) {
            logger.error(e) { "Failed to request summary for discussion ${event.discussionId}" }
            throw e
        }
    }
}
