package com.versilite.discussion_table.domain.commands.registeragent

import com.versilite.discussion_table.common.Command
import org.axonframework.modelling.command.TargetAggregateIdentifier
import java.util.*

data class RegisterAgentCommand(
    @TargetAggregateIdentifier override var aggregateId: UUID,
    var agent_name: String,
    var system_prompt: String,
) : Command
