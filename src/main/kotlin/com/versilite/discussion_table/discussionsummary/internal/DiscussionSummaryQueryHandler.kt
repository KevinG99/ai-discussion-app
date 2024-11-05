package com.versilite.discussion_table.discussionsummary.internal

import com.versilite.discussion_table.common.Event
import com.versilite.discussion_table.discussionsummary.DiscussionSummaryQuery
import com.versilite.discussion_table.discussionsummary.DiscussionSummaryReadModel
import com.versilite.discussion_table.events.DiscussionSummaryGeneratedEvent
import org.axonframework.eventsourcing.eventstore.EventStore
import org.axonframework.queryhandling.QueryHandler
import org.springframework.stereotype.Component

@Component
class DiscussionSummaryQueryHandler(private val eventStore: EventStore) {
    @QueryHandler
    fun handle(query: DiscussionSummaryQuery): DiscussionSummaryReadModel? {
        // Read all events for the discussion
        val events =
            eventStore
            .readEvents(query.summaryId.toString())
            .asStream()
            .filter { it.payload is Event }
            .map { it.payload as Event }
            .toList()

        // Find the latest summary event
        return events
            .filterIsInstance<DiscussionSummaryGeneratedEvent>()
            .maxByOrNull { it.timestamp }
            ?.let { event ->
                DiscussionSummaryReadModel(
                    discussionId = event.discussionId,
                    summaryId = event.summaryId,
                    content = event.content,
                    timestamp = event.timestamp
                )
            }
    }
}
