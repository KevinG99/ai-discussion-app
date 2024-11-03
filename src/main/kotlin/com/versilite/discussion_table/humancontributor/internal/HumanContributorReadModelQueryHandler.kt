package com.versilite.discussion_table.humancontributor.internal

import com.versilite.discussion_table.common.Event
import com.versilite.discussion_table.humancontributor.HumanContributorReadModel
import com.versilite.discussion_table.humancontributor.HumanContributorReadModelQuery
import org.axonframework.eventsourcing.eventstore.EventStore
import org.axonframework.queryhandling.QueryHandler
import org.springframework.stereotype.Component

@Component
class HumanContributorReadModelQueryHandler(private val eventStore: EventStore) {

    @QueryHandler
    fun handleQuery(query: HumanContributorReadModelQuery): HumanContributorReadModel {
        val events =
            eventStore
            .readEvents(query.discussionId.toString())
            .asStream()
            .filter { it.payload is Event }
            .map { it.payload as Event }
            .toList()

        return HumanContributorReadModel().applyEvent(events)
    }
}
