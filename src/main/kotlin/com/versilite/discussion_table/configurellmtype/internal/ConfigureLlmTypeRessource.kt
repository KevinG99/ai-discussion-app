package com.versilite.discussion_table.configurellmtype.internal

import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.RestController
import mu.KotlinLogging
import org.axonframework.commandhandling.gateway.CommandGateway
import com.versilite.discussion_table.domain.commands.configurellmtype.ConfigureLlmTypeCommand

import java.util.UUID;

import java.util.concurrent.CompletableFuture


data class ConfigureLlmTypePayload(	var aggregateId:UUID,
	var LLMType:String)

@RestController
class ConfigureLlmTypeRessource(private var commandGateway: CommandGateway) {

    var logger = KotlinLogging.logger {}

    
    @CrossOrigin
    @PostMapping("/debug/configurellmtype")
    fun processDebugCommand(@RequestParam aggregateId:UUID,
	@RequestParam LLMType:String):CompletableFuture<Any> {
        return commandGateway.send(ConfigureLlmTypeCommand(aggregateId,
	LLMType))
    }
    

    
       @CrossOrigin
       @PostMapping("/configurellmtype/{aggregateId}")
    fun processCommand(
        @PathVariable("aggregateId") aggregateId: UUID,
        @RequestBody payload: ConfigureLlmTypePayload
    ):CompletableFuture<Any> {
         return commandGateway.send(ConfigureLlmTypeCommand(			aggregateId=payload.aggregateId,
			LLMType=payload.LLMType))
        }
       

}
