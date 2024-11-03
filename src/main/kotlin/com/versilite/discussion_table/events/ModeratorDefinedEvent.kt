package com.versilite.discussion_table.events

import com.versilite.discussion_table.common.Event
import java.util.*

data class ModeratorDefinedEvent(
    var discussionId: UUID,
    var moderatorId: UUID,
    var nextContributorId: UUID
) : Event