package com.versilite.discussion_table.domain.commands.configurellmtype

import org.axonframework.modelling.command.TargetAggregateIdentifier
import com.versilite.discussion_table.common.Command
import java.util.UUID;


data class ConfigureLlmTypeCommand(
    @TargetAggregateIdentifier override var aggregateId:UUID,
	var LLMType:String
): Command
