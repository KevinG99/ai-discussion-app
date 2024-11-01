package com.versilite.discussion_table.agentconfigoptions.internal

import com.versilite.discussion_table.agentconfigoptions.AgentConfigOptionsQuery
import com.versilite.discussion_table.agentconfigoptions.AgentConfigOptionsReadModel
import org.axonframework.queryhandling.QueryGateway
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import java.util.concurrent.CompletableFuture

@RestController
class AgentConfigOptionsResource(
    private val queryGateway: QueryGateway
) {
    @GetMapping("/agent-config-options")
    fun getAgentConfigOptions(): CompletableFuture<AgentConfigOptionsReadModel> {
        return queryGateway.query(
            AgentConfigOptionsQuery(),
            AgentConfigOptionsReadModel::class.java
        )
    }
}
