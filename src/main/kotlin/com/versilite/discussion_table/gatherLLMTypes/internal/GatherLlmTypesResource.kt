package com.versilite.discussion_table.gatherLLMTypes.internal

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import mu.KotlinLogging
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@Tag(name = "LLM Types", description = "API endpoints for managing LLM types and configurations")
class GatherLlmTypesResource {
    private val logger = KotlinLogging.logger {}

    @Operation(
        summary = "Get available LLM types",
        description = "Returns a list of all available Language Model types with their configurations"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Successfully retrieved LLM types",
        content = [Content(mediaType = "application/json")]
    )
    @CrossOrigin
    @GetMapping("/gatherLLMTypes")
    fun getLlmTypes(): List<LlmTypeResponse> {
        logger.info { "Fetching available LLM types" }
        return LlmTypes.entries.map { llmType ->
            LlmTypeResponse(
                name = llmType.name,
                provider = llmType.provider.name,
                modelName = llmType.modelName,
                maxTokens = llmType.maxTokens
            )
        }
    }
}

data class LlmTypeResponse(
    val name: String,
    val provider: String,
    val modelName: String,
    val maxTokens: Int
)
