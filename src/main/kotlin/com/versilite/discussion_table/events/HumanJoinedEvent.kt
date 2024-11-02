package com.versilite.discussion_table.events

import com.versilite.discussion_table.common.Event
import java.util.*


data class HumanJoinedEvent(
    var participantId: UUID,
    var discussionId: UUID
) : Event
