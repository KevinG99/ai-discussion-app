package com.versilite.discussion_table.domain

import com.versilite.discussion_table.domain.commands.configurellmtype.ConfigureLlmTypeCommand
import com.versilite.discussion_table.domain.commands.registeragent.RegisterAgentCommand
import com.versilite.discussion_table.events.AgentRegisteredEvent
import com.versilite.discussion_table.events.LlmTypeConfiguredEvent
import org.axonframework.commandhandling.CommandHandler
import org.axonframework.eventsourcing.EventSourcingHandler
import org.axonframework.modelling.command.AggregateCreationPolicy
import org.axonframework.modelling.command.AggregateIdentifier
import org.axonframework.modelling.command.AggregateLifecycle
import org.axonframework.modelling.command.CreationPolicy
import org.axonframework.spring.stereotype.Aggregate
import java.util.*

@Aggregate
class AgentAggregate {

    @AggregateIdentifier
    lateinit var aggregateId: UUID
    private var isRegistered: Boolean = false

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    fun handle(command: RegisterAgentCommand) {
        require(!isRegistered) { "Agent is already registered" }
        require(command.agent_name.isNotBlank()) { "Agent name cannot be empty" }
        require(command.system_prompt.isNotBlank()) { "System prompt cannot be empty" }

        // Business rule: Validate prompt lengths
        require(command.system_prompt.length <= 2000) { "System prompt too long (max 2000 chars)" }
        require(command.normal_prompt.length <= 1000) { "Normal prompt too long (max 1000 chars)" }

        // Business rule: Agent name format
        require(command.agent_name.matches(Regex("^[a-zA-Z0-9_-]{3,50}$"))) {
            "Agent name must be 3-50 characters long and contain only letters, numbers, underscores, and hyphens"
        }

        AggregateLifecycle.apply(AgentRegisteredEvent(
            aggregateId = command.aggregateId,
            agent_name = command.agent_name,
            system_prompt = command.system_prompt,
            normal_prompt = command.normal_prompt
        ))
    }

    @EventSourcingHandler
    fun on(event: AgentRegisteredEvent) {
        aggregateId = event.aggregateId
        isRegistered = true
    }

    @CommandHandler
    fun handle(command: ConfigureLlmTypeCommand) {
        require(isRegistered) { "Agent must be registered before configuring LLM type" }
        
        AggregateLifecycle.apply(LlmTypeConfiguredEvent(
            aggregateId = command.aggregateId,
            provider = command.provider,
            modelName = command.modelName,
            maxTokens = command.maxTokens
        ))
    }

    @EventSourcingHandler
    fun on(event: LlmTypeConfiguredEvent) {
        //we don't need to do anything here yet, no business rules to enforce
    }
}
