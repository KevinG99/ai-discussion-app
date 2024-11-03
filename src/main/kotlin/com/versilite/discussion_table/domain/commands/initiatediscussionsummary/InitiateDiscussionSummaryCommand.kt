package com.versilite.discussion_table.domain.commands.initiatediscussionsummary

import com.versilite.discussion_table.common.Command
import org.axonframework.modelling.command.TargetAggregateIdentifier
import java.util.*

data class InitiateDiscussionSummaryCommand(
    @TargetAggregateIdentifier
    var summaryId: UUID,
    var discussionId: UUID
) : Command