package com.versilite.discussion_table.events

import com.versilite.discussion_table.common.Event
import java.util.*

data class NextContributorSetEvent(
    val discussionId: UUID,
    val nextContributorId: UUID
) : Event 