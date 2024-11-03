package com.versilite.discussion_table.discussiondetails.internal

import com.versilite.discussion_table.common.Event
import com.versilite.discussion_table.discussiondetails.DiscussionDetailsReadModel
import com.versilite.discussion_table.discussiondetails.DiscussionDetailsReadModelQuery
import org.axonframework.eventsourcing.eventstore.EventStore
import org.axonframework.queryhandling.QueryHandler
import org.springframework.stereotype.Component

@Component
class DiscussionDetailsReadModelQueryHandler(private val eventStore: EventStore) {

    @QueryHandler
    fun handleQuery(query: DiscussionDetailsReadModelQuery): DiscussionDetailsReadModel {
        val events =
            eventStore
            .readEvents(query.discussionId.toString())
            .asStream()
            .filter { it.payload is Event }
            .map { it.payload as Event }
            .toList()

        return DiscussionDetailsReadModel().applyEvent(events)
    }
}
