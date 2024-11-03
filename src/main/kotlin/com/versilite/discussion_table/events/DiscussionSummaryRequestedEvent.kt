package com.versilite.discussion_table.events

import com.versilite.discussion_table.common.Event
import java.util.*

data class DiscussionSummaryRequestedEvent(
    var summaryId: UUID,
    var discussionId: UUID,
    var contributionIds: List<UUID>
) : Event 