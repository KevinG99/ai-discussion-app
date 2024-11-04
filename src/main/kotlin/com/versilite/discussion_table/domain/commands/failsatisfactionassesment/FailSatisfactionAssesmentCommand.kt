package com.versilite.discussion_table.domain.commands.failsatisfactionassesment

import com.versilite.discussion_table.common.Command
import org.axonframework.modelling.command.TargetAggregateIdentifier
import java.util.*

data class FailSatisfactionAssesmentCommand(
    @TargetAggregateIdentifier val discussionId: UUID,
    val participantId: UUID,
    val errorMessage: String
) : Command

