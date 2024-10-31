package com.versilite.discussion_table.registeragent.internal

import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.RestController
import mu.KotlinLogging
import org.axonframework.commandhandling.gateway.CommandGateway
import com.versilite.discussion_table.domain.commands.registeragent.RegisterAgentCommand

import java.util.UUID;

import java.util.concurrent.CompletableFuture


data class RegisterAgentPayload(	var aggregateId:UUID,
	var agent_name:String,
	var system_prompt:String,
	var normal_prompt:String)

@RestController
class RegisterAgentRessource(private var commandGateway: CommandGateway) {

    var logger = KotlinLogging.logger {}

    
    @CrossOrigin
    @PostMapping("/debug/registeragent")
    fun processDebugCommand(@RequestParam aggregateId:UUID,
	@RequestParam agent_name:String,
	@RequestParam system_prompt:String,
	@RequestParam normal_prompt:String):CompletableFuture<Any> {
        return commandGateway.send(RegisterAgentCommand(aggregateId,
	agent_name,
	system_prompt,
	normal_prompt))
    }
    

    
       @CrossOrigin
       @PostMapping("/registeragent/{aggregateId}")
    fun processCommand(
        @PathVariable("aggregateId") aggregateId: UUID,
        @RequestBody payload: RegisterAgentPayload
    ):CompletableFuture<Any> {
         return commandGateway.send(RegisterAgentCommand(			aggregateId=payload.aggregateId,
			agent_name=payload.agent_name,
			system_prompt=payload.system_prompt,
			normal_prompt=payload.normal_prompt))
        }
       

}
