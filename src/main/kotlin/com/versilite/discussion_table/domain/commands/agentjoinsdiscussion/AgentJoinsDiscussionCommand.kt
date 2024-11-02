package com.versilite.discussion_table.domain.commands.agentjoinsdiscussion

import com.versilite.discussion_table.common.Command
import org.axonframework.modelling.command.TargetAggregateIdentifier
import java.util.*


data class AgentJoinsDiscussionCommand(
    var participantId: UUID,
    @TargetAggregateIdentifier
    var discussionId: UUID
) : Command
