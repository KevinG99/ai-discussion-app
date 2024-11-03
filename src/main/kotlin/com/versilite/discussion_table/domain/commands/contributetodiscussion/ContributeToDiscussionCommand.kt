package com.versilite.discussion_table.domain.commands.contributetodiscussion

import com.versilite.discussion_table.common.Command
import org.axonframework.modelling.command.TargetAggregateIdentifier
import java.util.*

data class ContributeToDiscussionCommand(
    @TargetAggregateIdentifier val discussionId: UUID,
    val participantId: UUID,
    val contribution: String
) : Command
