package com.versilite.discussion_table.domain.commands.failedtogeneratediscussionsummary

import org.axonframework.modelling.command.TargetAggregateIdentifier
import java.util.*

data class FailedToGenerateDiscussionSummaryCommand(
    val discussionId: UUID,
    @TargetAggregateIdentifier val summaryId: UUID,
)
