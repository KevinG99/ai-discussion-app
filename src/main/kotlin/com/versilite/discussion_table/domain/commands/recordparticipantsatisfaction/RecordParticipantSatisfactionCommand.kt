package com.versilite.discussion_table.domain.commands.recordparticipantsatisfaction

import com.versilite.discussion_table.common.Command
import org.axonframework.modelling.command.TargetAggregateIdentifier
import java.util.*

data class RecordParticipantSatisfactionCommand(
    @TargetAggregateIdentifier val discussionId: UUID,
    val participantId: UUID,
    val isSatisfied: Boolean,
    val reason: String? = null
) : Command 