package com.versilite.discussion_table.availableagents.internal


import com.versilite.discussion_table.availableagents.AvailableAgentsEntity
import com.versilite.discussion_table.events.AgentRegisteredEvent
import com.versilite.discussion_table.events.LlmTypeConfiguredEvent
import org.axonframework.eventhandling.EventHandler
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Component
import java.util.*

interface AvailableAgentsReadModelRepository : JpaRepository<AvailableAgentsEntity, UUID> {

}

@Component
class AvailableAgentsReadModelProjector(
    var repository: AvailableAgentsReadModelRepository
) {


    @EventHandler
    fun on(event: AgentRegisteredEvent) {
        repository.save(
            AvailableAgentsEntity().apply {
                aggregateId = event.aggregateId
                agent_name = event.agent_name
                system_prompt = event.system_prompt
            })
    }

    @EventHandler
    fun on(event: LlmTypeConfiguredEvent) {
        val entity = repository.findById(event.aggregateId)
            .orElse(AvailableAgentsEntity())

        entity.maxTokens = event.maxTokens
        entity.modelName = event.modelName
        entity.provider = event.provider

        repository.save(entity)
    }

}
