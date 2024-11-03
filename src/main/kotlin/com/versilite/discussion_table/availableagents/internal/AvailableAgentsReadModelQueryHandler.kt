package com.versilite.discussion_table.availableagents.internal

import com.versilite.discussion_table.availableagents.AgentQuery
import com.versilite.discussion_table.availableagents.AvailableAgentsEntity
import com.versilite.discussion_table.availableagents.AvailableAgentsQuery
import com.versilite.discussion_table.availableagents.AvailableAgentsReadModel
import com.versilite.discussion_table.events.AgentRegisteredEvent
import com.versilite.discussion_table.events.LlmTypeConfiguredEvent
import org.axonframework.config.ProcessingGroup
import org.axonframework.eventhandling.EventHandler
import org.axonframework.queryhandling.QueryHandler
import org.springframework.stereotype.Component
import java.util.concurrent.ConcurrentLinkedDeque

@ProcessingGroup("available-agents")
@Component
class AvailableAgentsReadModelQueryHandler(
    private val repository: AvailableAgentsReadModelRepository
) {
    private val limitedDeque = ConcurrentLinkedDeque<AvailableAgentsEntity>()

    @QueryHandler
    fun handleQuery(query: AgentQuery): AvailableAgentsReadModel {
        val inMemoryEntity = limitedDeque.find { it.aggregateId == query.aggregateId }
        val persistedEntity =
            if (inMemoryEntity == null) repository.findById(query.aggregateId).orElse(null) else null

        return AvailableAgentsReadModel(
            inMemoryEntity
                ?: persistedEntity
                ?: throw IllegalStateException("Agent not found with ID: ${query.aggregateId}")
        )
    }

    @QueryHandler
    fun handleQuery(query: AvailableAgentsQuery): List<AvailableAgentsEntity> {
        val persisted = repository.findAll()
        val set = persisted.toMutableSet()
        set.addAll(limitedDeque)
        return set.toList()
    }

    @EventHandler
    fun on(event: AgentRegisteredEvent) {
        while (limitedDeque.size > 20) {
            limitedDeque.pollFirst()
        }
        val entity =
            AvailableAgentsEntity().apply {
                aggregateId = event.aggregateId
                agent_name = event.agent_name
                system_prompt = event.system_prompt
        }
        if (!limitedDeque.contains(entity)) {
            limitedDeque.push(entity)
        }
    }

    @EventHandler
    fun on(event: LlmTypeConfiguredEvent) {
        while (limitedDeque.size > 20) {
            limitedDeque.pollFirst()
        }

        // Find existing entity or create new one
        val entity =
            limitedDeque.find { it.aggregateId == event.aggregateId }
            ?: AvailableAgentsEntity().apply { aggregateId = event.aggregateId }

        // Update the entity
        entity.maxTokens = event.maxTokens
        entity.modelName = event.modelName
        entity.provider = event.provider

        // Remove old version if exists
        limitedDeque.removeIf { it.aggregateId == event.aggregateId }

        // Add updated version
        limitedDeque.push(entity)
    }
}
