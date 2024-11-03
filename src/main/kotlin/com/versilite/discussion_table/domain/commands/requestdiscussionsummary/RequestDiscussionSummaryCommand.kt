package com.versilite.discussion_table.domain.commands.requestdiscussionsummary

import com.versilite.discussion_table.common.Command
import org.axonframework.modelling.command.TargetAggregateIdentifier
import java.util.*

data class RequestDiscussionSummaryCommand(
    @TargetAggregateIdentifier
    var summaryId: UUID,
    var discussionId: UUID,
    var contributionIds: List<UUID>,
    var timeThresholdMs: Long = 1 * 10 * 1000 // 10 seconds default
) : Command