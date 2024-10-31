package com.versilite.discussion_table.domain.commands.registeragent

import org.axonframework.modelling.command.TargetAggregateIdentifier
import com.versilite.discussion_table.common.Command
import java.util.UUID;


data class RegisterAgentCommand(
    @TargetAggregateIdentifier override var aggregateId:UUID,
	var agent_name:String,
	var system_prompt:String,
	var normal_prompt:String
): Command
