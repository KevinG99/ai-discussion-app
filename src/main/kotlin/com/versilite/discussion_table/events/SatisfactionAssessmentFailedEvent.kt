package com.versilite.discussion_table.events

import com.versilite.discussion_table.common.Event
import org.axonframework.modelling.command.TargetAggregateIdentifier
import java.util.*

data class SatisfactionAssessmentFailedEvent(
    @TargetAggregateIdentifier val discussionId: UUID,
    val participantId: UUID,
    val errorMessage: String
) : Event
