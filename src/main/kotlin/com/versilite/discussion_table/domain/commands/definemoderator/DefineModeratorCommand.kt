package com.versilite.discussion_table.domain.commands.definemoderator

import com.versilite.discussion_table.common.Command
import org.axonframework.modelling.command.TargetAggregateIdentifier
import java.util.*

data class DefineModeratorCommand(
    @TargetAggregateIdentifier
    val discussionId: UUID,
    val moderatorId: UUID
) : Command 