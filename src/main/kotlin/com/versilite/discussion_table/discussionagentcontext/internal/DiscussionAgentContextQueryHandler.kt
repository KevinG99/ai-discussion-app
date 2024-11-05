package com.versilite.discussion_table.discussionagentcontext.internal

import com.versilite.discussion_table.availableagents.AvailableAgentsEntity
import com.versilite.discussion_table.availableagents.AvailableAgentsQuery
import com.versilite.discussion_table.availableagents.AvailableAgentsReadModel
import com.versilite.discussion_table.common.Event
import com.versilite.discussion_table.discussionagentcontext.DiscussionAgentContextReadModel
import com.versilite.discussion_table.discussionagentcontext.DiscussionAgentContextReadModelQuery
import com.versilite.discussion_table.discussionagentcontext.DiscussionNotFoundException
import org.axonframework.eventsourcing.eventstore.EventStore
import org.axonframework.messaging.responsetypes.ResponseTypes
import org.axonframework.queryhandling.QueryGateway
import org.axonframework.queryhandling.QueryHandler
import org.springframework.stereotype.Component

@Component
class DiscussionAgentContextQueryHandler(
    private val eventStore: EventStore,
    private val queryGateway: QueryGateway
) {
    @QueryHandler
    fun handleQuery(query: DiscussionAgentContextReadModelQuery): DiscussionAgentContextReadModel {
        // Get events from event store
        val events = eventStore
            .readEvents(query.discussionId.toString())
            .asStream()
            .filter { it.payload is Event }
            .map { it.payload as Event }
            .toList()

        if (events.isEmpty()) {
            throw DiscussionNotFoundException("Discussion not found with ID: ${query.discussionId}")
        }

        // Build the read model from events
        val readModel = DiscussionAgentContextReadModel().applyEvent(events)

        // Query for available agents
        val availableAgentsEntities = queryGateway
            .query(
                AvailableAgentsQuery(),
                ResponseTypes.multipleInstancesOf(AvailableAgentsEntity::class.java)
            )
            .join()

        // Set available agents in the read model
        readModel.availableAgents = availableAgentsEntities.map { AvailableAgentsReadModel(it) }

        return readModel
    }
}
