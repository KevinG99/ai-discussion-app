package com.versilite.discussion_table.discussionsummary

import com.versilite.discussion_table.common.Query
import java.util.*

data class DiscussionSummaryQuery(val summaryId: UUID) : Query

data class DiscussionSummaryReadModel(
    val discussionId: UUID,
    val summaryId: UUID,
    val content: String,
    val timestamp: Long
)
