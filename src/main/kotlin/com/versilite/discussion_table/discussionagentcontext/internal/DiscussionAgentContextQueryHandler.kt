package com.versilite.discussion_table.discussionagentcontext.internal

import com.versilite.discussion_table.availableagents.AvailableAgentsEntity
import com.versilite.discussion_table.availableagents.AvailableAgentsQuery
import com.versilite.discussion_table.availableagents.AvailableAgentsReadModel
import com.versilite.discussion_table.discussionagentcontext.DiscussionAgentContextReadModel
import com.versilite.discussion_table.discussionagentcontext.DiscussionAgentContextReadModelQuery
import org.axonframework.messaging.responsetypes.ResponseTypes
import org.axonframework.queryhandling.QueryGateway
import org.axonframework.queryhandling.QueryHandler
import org.springframework.stereotype.Component

@Component
class DiscussionAgentContextQueryHandler(private val queryGateway: QueryGateway) {
    @QueryHandler
    fun handleQuery(query: DiscussionAgentContextReadModelQuery): DiscussionAgentContextReadModel {
        // Query for available agents
        val availableAgentsEntities =
            queryGateway
                .query(
                    AvailableAgentsQuery(),
                    ResponseTypes.multipleInstancesOf(AvailableAgentsEntity::class.java)
                )
                .join()

        val availableAgents = availableAgentsEntities.map { AvailableAgentsReadModel(it) }

        return DiscussionAgentContextReadModel(
            discussionId = query.discussionId!!,
            topic = query.topic!!,
            availableAgents = availableAgents
        )
    }
}
