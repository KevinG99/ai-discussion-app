package com.versilite.discussion_table.events

import com.versilite.discussion_table.common.Event
import java.util.*

data class ParticipantSatisfactionRecordedEvent(
    val discussionId: UUID,
    val participantId: UUID,
    val isSatisfied: Boolean,
    val reason: String? = null,
) : Event