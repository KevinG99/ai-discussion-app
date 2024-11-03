package com.versilite.discussion_table.domain.commands.completefirstround

import com.versilite.discussion_table.common.Command
import org.axonframework.modelling.command.TargetAggregateIdentifier
import java.util.*

data class CompleteFirstRoundCommand(
    @TargetAggregateIdentifier val discussionId: UUID
) : Command 