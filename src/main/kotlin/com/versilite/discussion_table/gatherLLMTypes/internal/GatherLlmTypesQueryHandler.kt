package com.versilite.discussion_table.gatherLLMTypes.internal

import com.versilite.discussion_table.common.Query
import com.versilite.discussion_table.gatherLLMTypes.LlmTypeResponse
import com.versilite.discussion_table.gatherLLMTypes.LlmTypeService
import org.axonframework.queryhandling.QueryHandler
import org.springframework.stereotype.Component

class GatherLlmTypesQuery : Query

@Component
class GatherLlmTypesQueryHandler(
    private val llmTypeService: LlmTypeService
) {
    @QueryHandler
    fun handle(query: GatherLlmTypesQuery): List<LlmTypeResponse> {
        return llmTypeService.getAllLlmTypes().map { llmType ->
            LlmTypeResponse(
                name = llmType.name,
                provider = llmType.provider,
                modelName = llmType.modelName,
                maxTokens = llmType.maxTokens
            )
        }
    }
} 