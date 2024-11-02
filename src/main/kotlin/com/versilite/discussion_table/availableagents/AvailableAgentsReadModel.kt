package com.versilite.discussion_table.availableagents

import com.versilite.discussion_table.common.Query
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import java.util.*


data class AgentQuery(val aggregateId: UUID)

class AvailableAgentsQuery : Query

@Entity(name = "available_agents_read_model_entity")
class AvailableAgentsEntity {
    @Id
    @Column(name = "agent_id")
    var aggregateId: UUID? = null;

    @Column(name = "agent_name")
    var agent_name: String? = null;

    @Column(name = "system_prompt")
    var system_prompt: String? = null;

    @Column(name = "maxTokens")
    var maxTokens: Int? = null;

    @Column(name = "modelName")
    var modelName: String? = null;

    @Column(name = "provider")
    var provider: String? = null;

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is AvailableAgentsEntity) return false
        return aggregateId == other.aggregateId
    }

    override fun hashCode(): Int {
        return aggregateId?.hashCode() ?: 0
    }
}

data class AvailableAgentsReadModel(
    val data: AvailableAgentsEntity,
)