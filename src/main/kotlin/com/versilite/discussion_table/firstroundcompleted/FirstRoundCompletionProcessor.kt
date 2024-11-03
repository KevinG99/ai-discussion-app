package com.versilite.discussion_table.firstroundcompleted

import com.versilite.discussion_table.common.Processor
import com.versilite.discussion_table.discussioncontributions.DiscussionContributionsReadModel
import com.versilite.discussion_table.discussioncontributions.DiscussionContributionsReadModelQuery
import com.versilite.discussion_table.discussionparticipants.DiscussionParticipantsReadModel
import com.versilite.discussion_table.discussionparticipants.DiscussionParticipantsReadModelQuery
import com.versilite.discussion_table.domain.commands.completefirstround.CompleteFirstRoundCommand
import com.versilite.discussion_table.events.ContributionMadeEvent
import mu.KotlinLogging
import org.axonframework.commandhandling.gateway.CommandGateway
import org.axonframework.eventhandling.DisallowReplay
import org.axonframework.eventhandling.EventHandler
import org.axonframework.queryhandling.QueryGateway
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

@DisallowReplay
@Component
class FirstRoundCompletionProcessor : Processor {
    private val logger = KotlinLogging.logger {}

    @Autowired
    private lateinit var commandGateway: CommandGateway

    @Autowired
    private lateinit var queryGateway: QueryGateway

    @EventHandler
    fun on(event: ContributionMadeEvent) {
        if (!event.isFirstRound) {
            return
        }

        val participants =
            queryGateway
                .query(
                    DiscussionParticipantsReadModelQuery(event.discussionId),
                    DiscussionParticipantsReadModel::class.java
                )
                .join()

        val contributions =
            queryGateway
                .query(
                    DiscussionContributionsReadModelQuery(event.discussionId),
                    DiscussionContributionsReadModel::class.java
                )
                .join()

        val firstRoundContributors = contributions.firstRoundContributions.map { it.participantId }
        if (firstRoundContributors.containsAll(participants.participants)) {
            logger.info { "First round completed for discussion ${event.discussionId}" }
            commandGateway.send<Unit>(CompleteFirstRoundCommand(discussionId = event.discussionId))
        }
    }
}
