package com.versilite.discussion_table.events

import com.versilite.discussion_table.common.Event
import java.util.*

data class AiContributionFailedEvent(
    val discussionId: UUID,
    val participantId: UUID,
    val errorMessage: String,
    val isFirstRound: Boolean,
) : Event
