package com.versilite.discussion_table.domain.commands.configurellmtype

import com.versilite.discussion_table.common.Command
import org.axonframework.modelling.command.TargetAggregateIdentifier
import java.util.*

data class ConfigureLlmTypeCommand(
    @TargetAggregateIdentifier var aggregateId: UUID,
    var llmType: String
) : Command
