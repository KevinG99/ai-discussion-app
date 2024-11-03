package com.versilite.discussion_table.domain.commands.providetopic

import com.versilite.discussion_table.common.Command
import org.axonframework.modelling.command.TargetAggregateIdentifier
import java.util.*

data class ProvideTopicCommand(
    @TargetAggregateIdentifier var discussionId: UUID,
    var topic: String
) : Command
