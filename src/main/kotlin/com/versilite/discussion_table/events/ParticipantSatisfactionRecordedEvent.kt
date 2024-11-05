package com.versilite.discussion_table.events

import com.versilite.discussion_table.common.Event
import java.util.*

data class ParticipantSatisfactionRecordedEvent(
    var discussionId: UUID,
    var participantId: UUID,
    var isSatisfied: Boolean,
    var reason: String? = null,
) : Event
