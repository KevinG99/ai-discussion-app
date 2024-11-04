package com.versilite.discussion_table.domain.commands.aicontributionfailed

import com.versilite.discussion_table.common.Command
import org.axonframework.modelling.command.TargetAggregateIdentifier
import java.util.*

data class AiContributionFailedCommand(
    @TargetAggregateIdentifier val discussionId: UUID,
    val participantId: UUID,
    val errorMessage: String,
    val isFirstRound: Boolean
) : Command 