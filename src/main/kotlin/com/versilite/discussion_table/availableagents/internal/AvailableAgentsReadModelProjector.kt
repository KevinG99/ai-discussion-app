package com.versilite.discussion_table.availableagents.internal


import com.versilite.discussion_table.availableagents.AvailableAgentsReadModelEntity
import com.versilite.discussion_table.events.AgentRegisteredEvent
import com.versilite.discussion_table.events.LlmTypeConfiguredEvent
import org.axonframework.eventhandling.EventHandler
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Component
import java.util.*

interface AvailableAgentsReadModelRepository : JpaRepository<AvailableAgentsReadModelEntity, UUID>

@Component
class AvailableAgentsReadModelProjector(
    var repository: AvailableAgentsReadModelRepository
) {


    @EventHandler
    fun on(event: AgentRegisteredEvent) {
        repository.save(
            AvailableAgentsReadModelEntity().apply {
                aggregateId = event.aggregateId
                agent_name = event.agent_name
                system_prompt = event.system_prompt
            })
    }

    @EventHandler
    fun on(event: LlmTypeConfiguredEvent) {
        val entity = this.repository.findById(event.aggregateId)
            .orElseThrow { IllegalStateException("Agent not found with ID: ${event.aggregateId}") }
        
        entity.apply {
            maxTokens = event.maxTokens
            modelName = event.modelName
            provider = event.provider
        }.also { this.repository.save(it) }
    }

}
