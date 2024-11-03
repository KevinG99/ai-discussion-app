package com.versilite.discussion_table.discussioncontributions

import com.versilite.discussion_table.common.Query
import com.versilite.discussion_table.common.ReadModel
import java.util.*

data class DiscussionContributionsReadModelQuery(
    val discussionId: UUID
) : Query

data class Contribution(
    val participantId: UUID,
    val content: String,
    val isFirstRound: Boolean
)

class DiscussionContributionsReadModel : ReadModel {
    lateinit var discussionId: UUID
    val firstRoundContributions = mutableListOf<Contribution>()
    val subsequentContributions = mutableListOf<Contribution>()
} 