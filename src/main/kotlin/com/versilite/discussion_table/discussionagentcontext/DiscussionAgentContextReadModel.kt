package com.versilite.discussion_table.discussionagentcontext

import com.versilite.discussion_table.availableagents.AvailableAgentsReadModel
import java.util.*

data class DiscussionAgentContextReadModelQuery(
    val discussionId: UUID? = null,
    val topic: String? = null
)

data class DiscussionAgentContextReadModel(
    val discussionId: UUID,
    val topic: String,
    val availableAgents: List<AvailableAgentsReadModel>
)
