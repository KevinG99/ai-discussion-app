package com.versilite.discussion_table.configurellmtype.internal

import com.versilite.discussion_table.domain.commands.configurellmtype.ConfigureLlmTypeCommand
import org.axonframework.commandhandling.gateway.CommandGateway
import org.springframework.web.bind.annotation.*
import java.util.*
import java.util.concurrent.CompletableFuture

@RestController
class ConfigureLlmTypeResource(
    private val commandGateway: CommandGateway,
    private val llmConfigurationService: LlmConfigurationService
) {
    @CrossOrigin
    @PostMapping("/agents/{aggregateId}/configurellmtype/")
    fun processCommand(
        @PathVariable aggregateId: UUID,
        @RequestBody llmType: String
    ): CompletableFuture<Any> {
        val config = llmConfigurationService.validateAndGetConfig(llmType)
        
        return commandGateway.send(
            ConfigureLlmTypeCommand(
                aggregateId = aggregateId,
                provider = config.provider,
                modelName = config.modelName,
                maxTokens = config.maxTokens
            )
        )
    }

    @CrossOrigin
    @PostMapping("/debug/configurellmtype")
    fun processDebugCommand(
        @RequestParam aggregateId: UUID,
        @RequestParam llmType: String
    ): CompletableFuture<Any> {
        val config = llmConfigurationService.validateAndGetConfig(llmType)

        return commandGateway.send(
            ConfigureLlmTypeCommand(
                aggregateId = aggregateId,
                provider = config.provider,
                modelName = config.modelName,
                maxTokens = config.maxTokens
            )
        )
    }
} 