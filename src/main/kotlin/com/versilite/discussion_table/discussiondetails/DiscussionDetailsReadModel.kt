package com.versilite.discussion_table.discussiondetails

import com.versilite.discussion_table.common.Event
import com.versilite.discussion_table.common.Query
import com.versilite.discussion_table.common.ReadModel
import com.versilite.discussion_table.events.AgentJoinedEvent
import com.versilite.discussion_table.events.DiscussionSetupEvent
import com.versilite.discussion_table.events.HumanJoinedEvent
import java.util.*

data class DiscussionDetailsReadModelQuery(
    val discussionId: UUID
) : Query

class DiscussionDetailsReadModel : ReadModel {
    lateinit var discussionId: UUID
    var topic: String? = null
    val participants: MutableSet<UUID> = mutableSetOf()

    fun applyEvent(events: List<Event>): DiscussionDetailsReadModel {
        events.forEach { event ->
            when (event) {
                is DiscussionSetupEvent -> {
                    this.discussionId = event.discussionId
                    this.topic = event.topic
                }

                is AgentJoinedEvent -> {
                    this.discussionId = event.discussionId
                    this.participants.add(event.participantId)
                }

                is HumanJoinedEvent -> {
                    this.discussionId = event.discussionId
                    this.participants.add(event.participantId)
                }
            }
        }
        return this
    }
} 