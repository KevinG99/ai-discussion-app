package com.versilite.discussion_table.availableagents

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import java.util.*


data class AvailableAgentsReadModelQuery(val aggregateId: UUID)


@Entity
class AvailableAgentsReadModelEntity {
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
}

data class AvailableAgentsReadModel(val data: AvailableAgentsReadModelEntity)
