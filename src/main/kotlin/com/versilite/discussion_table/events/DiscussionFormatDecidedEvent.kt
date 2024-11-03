package com.versilite.discussion_table.events

import com.versilite.discussion_table.common.Event
import java.util.*

data class DiscussionFormatDecidedEvent(
    var discussionId: UUID,
    var discussionFormat: String,
    var turnOrderRules: List<String>
) : Event
