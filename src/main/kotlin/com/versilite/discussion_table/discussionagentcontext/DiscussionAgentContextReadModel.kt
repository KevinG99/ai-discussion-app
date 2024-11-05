package com.versilite.discussion_table.discussionagentcontext

import com.versilite.discussion_table.availableagents.AvailableAgentsReadModel
import com.versilite.discussion_table.common.Event
import com.versilite.discussion_table.common.Query
import com.versilite.discussion_table.common.ReadModel
import com.versilite.discussion_table.events.DiscussionSetupEvent
import java.util.*

data class DiscussionAgentContextReadModelQuery(
    val discussionId: UUID
) : Query

class DiscussionAgentContextReadModel : ReadModel {
    lateinit var discussionId: UUID
    var topic: String? = null
    var availableAgents: List<AvailableAgentsReadModel> = emptyList()

    fun applyEvent(events: List<Event>): DiscussionAgentContextReadModel {
    
        events.forEach { event ->
            when (event) {
                is DiscussionSetupEvent -> {
                    this.discussionId = event.discussionId
                    this.topic = event.topic
                }
            }
        }
        return this
    }
}

class DiscussionNotFoundException(message: String) : RuntimeException(message)