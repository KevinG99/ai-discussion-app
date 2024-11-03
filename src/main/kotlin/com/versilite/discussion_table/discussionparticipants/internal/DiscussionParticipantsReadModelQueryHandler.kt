package com.versilite.discussion_table.discussionparticipants.internal

import com.versilite.discussion_table.common.Event
import com.versilite.discussion_table.discussionparticipants.DiscussionParticipantsReadModel
import com.versilite.discussion_table.discussionparticipants.DiscussionParticipantsReadModelQuery
import org.axonframework.eventsourcing.eventstore.EventStore
import org.axonframework.queryhandling.QueryHandler
import org.springframework.stereotype.Component

@Component
class DiscussionParticipantsReadModelQueryHandler(private val eventStore: EventStore) {

    @QueryHandler
    fun handleQuery(query: DiscussionParticipantsReadModelQuery): DiscussionParticipantsReadModel {
        val events =
            eventStore
            .readEvents(query.discussionId.toString())
            .asStream()
            .filter { it.payload is Event }
            .map { it.payload as Event }
            .toList()

        return DiscussionParticipantsReadModel().applyEvent(events)
    }
}
