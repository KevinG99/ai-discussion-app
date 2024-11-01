package com.versilite.discussion_table.agentconfigoptions.internal

import com.versilite.discussion_table.events.AgentRegisteredEvent
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.axonframework.eventhandling.EventHandler
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Component
import java.util.*

@Entity
@Table(name = "agent_config_options")
class AgentConfigOptionsProjection {
    @Id
    @Column(name = "agent_id")
    lateinit var id: UUID

    @Column(name = "agent_name")
    lateinit var name: String
}

interface AgentConfigOptionsRepository : JpaRepository<AgentConfigOptionsProjection, UUID>

@Component
class AgentConfigOptionsEventHandler(
    private val repository: AgentConfigOptionsRepository
) {
    @EventHandler
    fun on(event: AgentRegisteredEvent) {
        repository.save(AgentConfigOptionsProjection().apply {
            id = event.aggregateId
            name = event.agent_name
        })
    }
} 