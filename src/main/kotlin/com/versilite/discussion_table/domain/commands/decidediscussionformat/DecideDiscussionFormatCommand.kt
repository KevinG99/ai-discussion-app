package com.versilite.discussion_table.domain.commands.decidediscussionformat

import com.versilite.discussion_table.common.Command
import org.axonframework.modelling.command.TargetAggregateIdentifier
import java.util.*

data class DecideDiscussionFormatCommand(
    @TargetAggregateIdentifier
    var discussionId: UUID,
    var discussionFormat: String,
    var turnOrderRules: List<String>
) : Command
