package com.versilite.discussion_table.humancontributor

import com.versilite.discussion_table.common.Event
import com.versilite.discussion_table.common.Query
import com.versilite.discussion_table.common.ReadModel
import com.versilite.discussion_table.events.DiscussionSetupEvent
import com.versilite.discussion_table.events.HumanJoinedEvent
import java.util.*

data class HumanContributorReadModelQuery(
    val discussionId: UUID
) : Query

class HumanContributorReadModel : ReadModel {
    var discussionId: UUID? = null
    var topic: String? = null
    val humanParticipants = mutableSetOf<UUID>()


    fun applyEvent(events: List<Event>): HumanContributorReadModel {
        events.forEach { event ->
            when (event) {
                is DiscussionSetupEvent -> {
                    this.discussionId = event.discussionId
                    this.topic = event.topic
                }

                is HumanJoinedEvent -> {
                    this.discussionId = event.discussionId
                    this.humanParticipants.add(event.participantId)
                }
            }
        }
        return this
    }
}
