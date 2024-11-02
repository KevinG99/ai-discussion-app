package com.versilite.discussion_table.events

import com.versilite.discussion_table.common.Event
import java.util.*

data class DiscussionSetupEvent(
    var discussionId: UUID,
    var topic: String
) : Event
