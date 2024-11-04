package com.versilite.discussion_table.events

import java.util.*

data class DiscussionSummaryFailedToGenerateEvent(
    var discussionId: UUID,
    var summaryId: UUID,
)
