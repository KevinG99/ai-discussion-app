package com.versilite.discussion_table.registeragent.internal

import com.versilite.discussion_table.domain.commands.registeragent.RegisterAgentCommand
import mu.KotlinLogging
import org.axonframework.commandhandling.gateway.CommandGateway
import org.springframework.web.bind.annotation.*
import java.util.*
import java.util.concurrent.CompletableFuture

data class RegisterAgentPayload(
    var aggregateId: UUID,
    var agent_name: String,
    var system_prompt: String
)

@RestController
class RegisterAgentRessource(private var commandGateway: CommandGateway) {

  var logger = KotlinLogging.logger {}

  @CrossOrigin
  @PostMapping("/debug/registeragent")
  fun processDebugCommand(
      @RequestParam aggregateId: UUID,
      @RequestParam agent_name: String,
      @RequestParam system_prompt: String
  ): CompletableFuture<Any> {
    return commandGateway.send(RegisterAgentCommand(aggregateId, agent_name, system_prompt))
  }

  @CrossOrigin
  @PostMapping("/registeragent/{aggregateId}")
  fun processCommand(
      @PathVariable("aggregateId") aggregateId: UUID,
      @RequestBody payload: RegisterAgentPayload
  ): CompletableFuture<Any> {
    return commandGateway.send(
        RegisterAgentCommand(
            aggregateId = payload.aggregateId,
            agent_name = payload.agent_name,
            system_prompt = payload.system_prompt))
  }
}
