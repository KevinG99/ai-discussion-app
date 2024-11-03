package com.versilite.discussion_table.discussioncontributions.internal

import com.versilite.discussion_table.common.Event
import com.versilite.discussion_table.discussioncontributions.Contribution
import com.versilite.discussion_table.discussioncontributions.DiscussionContributionsReadModel
import com.versilite.discussion_table.discussioncontributions.DiscussionContributionsReadModelQuery
import com.versilite.discussion_table.events.ContributionMadeEvent
import org.axonframework.eventsourcing.eventstore.EventStore
import org.axonframework.queryhandling.QueryHandler
import org.springframework.stereotype.Component

@Component
class DiscussionContributionsReadModelQueryHandler(private val eventStore: EventStore) {
    @QueryHandler
    fun handle(query: DiscussionContributionsReadModelQuery): DiscussionContributionsReadModel {
        val events =
            eventStore
            .readEvents(query.discussionId.toString())
            .asStream()
            .filter { it.payload is Event }
            .map { it.payload as Event }
            .toList()

        return DiscussionContributionsReadModel().apply {
            discussionId = query.discussionId
            events.forEach { event ->
                when (event) {
                    is ContributionMadeEvent -> {
                        val contribution =
                            Contribution(
                                participantId = event.participantId,
                                content = event.contribution,
                                isFirstRound = event.isFirstRound
                            )
                        if (event.isFirstRound) {
                            firstRoundContributions.add(contribution)
                        } else {
                            subsequentContributions.add(contribution)
                        }
                    }
                }
            }
        }
    }
}
