package com.versilite.discussion_table.discussionparticipants

import com.versilite.discussion_table.common.Event
import com.versilite.discussion_table.common.Query
import com.versilite.discussion_table.common.ReadModel
import com.versilite.discussion_table.events.AgentJoinedEvent
import com.versilite.discussion_table.events.HumanJoinedEvent
import java.util.*

data class DiscussionParticipantsReadModelQuery(
    val discussionId: UUID
) : Query

class DiscussionParticipantsReadModel : ReadModel {
    lateinit var discussionId: UUID
    val participants: MutableSet<UUID> = mutableSetOf()

    fun applyEvent(events: List<Event>): DiscussionParticipantsReadModel {
        events.forEach { event ->
            when (event) {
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
