package com.versilite.discussion_table.domain.commands.generatediscussionsummary

import com.versilite.discussion_table.common.Command
import org.axonframework.modelling.command.TargetAggregateIdentifier
import java.util.*

data class GenerateDiscussionSummaryCommand(
    @TargetAggregateIdentifier
    var summaryId: UUID,
    var discussionId: UUID,
    var content: String,
    var contributionIds: List<UUID>
) : Command
