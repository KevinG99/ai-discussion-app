package com.versilite.discussion_table.agentconfigoptions

import com.versilite.discussion_table.agentconfigoptions.internal.AgentConfigOptionsRepository
import com.versilite.discussion_table.common.Query
import com.versilite.discussion_table.gatherLLMTypes.LlmTypeService
import java.util.*
import org.axonframework.queryhandling.QueryHandler
import org.springframework.stereotype.Component

class AgentConfigOptionsQuery : Query

data class AgentConfigOptionsReadModel(
    val agents: List<AgentInfo>,
    val availableLlmTypes: List<AvailableLlmType>
)

data class AgentInfo(val id: UUID, val name: String)

data class AvailableLlmType(
    val name: String,
    val provider: String,
    val modelName: String,
    val maxTokens: Int
)

@Component
class AgentConfigOptionsQueryHandler(
    private val repository: AgentConfigOptionsRepository,
    private val llmTypeService: LlmTypeService
) {
    @QueryHandler
    fun handleQuery(query: AgentConfigOptionsQuery): AgentConfigOptionsReadModel {
        val agents =
            repository.findAll().map { projection ->
                AgentInfo(id = projection.id, name = projection.name)
        }

        return AgentConfigOptionsReadModel(
            agents = agents,
            availableLlmTypes =
            llmTypeService.getAllLlmTypes().map { llmType ->
                AvailableLlmType(
                    name = llmType.name,
                    provider = llmType.provider,
                    modelName = llmType.modelName,
                    maxTokens = llmType.maxTokens
                )
            })
    }
}
