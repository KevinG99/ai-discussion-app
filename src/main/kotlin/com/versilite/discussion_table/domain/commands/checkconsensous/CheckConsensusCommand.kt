package com.versilite.discussion_table.domain.commands.checkconsensous

import com.versilite.discussion_table.common.Command
import org.axonframework.modelling.command.TargetAggregateIdentifier
import java.util.*

data class CheckConsensusCommand(
    @TargetAggregateIdentifier var discussionId: UUID
) : Command
