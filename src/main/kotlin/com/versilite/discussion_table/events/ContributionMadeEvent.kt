package com.versilite.discussion_table.events

import com.versilite.discussion_table.common.Event
import java.util.*

data class ContributionMadeEvent(
    val discussionId: UUID,
    val participantId: UUID,
    val contribution: String,
    val isFirstRound: Boolean
) : Event 