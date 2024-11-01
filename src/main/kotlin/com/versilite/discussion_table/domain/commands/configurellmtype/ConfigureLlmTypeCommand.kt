package com.versilite.discussion_table.domain.commands.configurellmtype

import com.versilite.discussion_table.common.Command
import org.axonframework.modelling.command.TargetAggregateIdentifier
import java.util.*

data class ConfigureLlmTypeCommand(
    @TargetAggregateIdentifier override var aggregateId: UUID,
    val provider: String,
    val modelName: String,
    val maxTokens: Int
) : Command
