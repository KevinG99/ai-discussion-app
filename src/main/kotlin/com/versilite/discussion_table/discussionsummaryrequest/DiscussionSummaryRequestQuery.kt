package com.versilite.discussion_table.discussionsummaryrequest

import java.util.*

data class DiscussionSummaryRequestQuery(val discussionId: UUID)

data class DiscussionSummaryRequestData(
    val summaryId: UUID,
    val firstRoundContributorIds: List<UUID>
) 