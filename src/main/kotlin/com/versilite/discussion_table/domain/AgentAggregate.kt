package com.versilite.discussion_table.domain

import org.axonframework.modelling.command.AggregateIdentifier
import org.axonframework.spring.stereotype.Aggregate
import org.axonframework.commandhandling.CommandHandler
import org.axonframework.eventsourcing.EventSourcingHandler
import org.axonframework.modelling.command.AggregateLifecycle
import org.axonframework.modelling.command.AggregateCreationPolicy
import org.axonframework.modelling.command.CreationPolicy

import java.util.UUID

import com.versilite.discussion_table.domain.commands.configurellmtype.ConfigureLlmTypeCommand
import com.versilite.discussion_table.domain.commands.registeragent.RegisterAgentCommand
import com.versilite.discussion_table.events.LLMAgentConfiguredEvent
import com.versilite.discussion_table.events.AgentRegisteredEvent

@Aggregate
class AgentAggregate {

    @AggregateIdentifier
    lateinit var aggregateId: UUID

    
    
        @CommandHandler
        fun handle(command: ConfigureLlmTypeCommand) {
           
               AggregateLifecycle.apply(LLMAgentConfiguredEvent(			aggregateId=command.aggregateId,
			LLMType=command.LLMType))
               
        }
        
        
        @EventSourcingHandler
        fun on(event: LLMAgentConfiguredEvent){
        // handle event
            			aggregateId=event.aggregateId
        }
        

    
        @CommandHandler
        fun handle(command: RegisterAgentCommand) {
           
               AggregateLifecycle.apply(AgentRegisteredEvent(			aggregateId=command.aggregateId,
			agent_name=command.agent_name,
			system_prompt=command.system_prompt,
			normal_prompt=command.normal_prompt))
               
        }
        
        
        @EventSourcingHandler
        fun on(event: AgentRegisteredEvent){
        // handle event
            			aggregateId=event.aggregateId
        }
        


}
