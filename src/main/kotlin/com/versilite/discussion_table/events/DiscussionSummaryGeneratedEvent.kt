package com.versilite.discussion_table.events

import com.versilite.discussion_table.common.Event
import java.util.*

data class DiscussionSummaryGeneratedEvent(
    var summaryId: UUID,
    var discussionId: UUID,
    var content: String,
    var contributionIds: List<UUID>,
    var timestamp: Long
) : Event
