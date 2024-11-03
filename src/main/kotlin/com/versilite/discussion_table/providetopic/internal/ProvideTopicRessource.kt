package com.versilite.discussion_table.providetopic.internal

import com.versilite.discussion_table.domain.commands.providetopic.ProvideTopicCommand
import mu.KotlinLogging
import org.axonframework.commandhandling.gateway.CommandGateway
import org.springframework.web.bind.annotation.*
import java.util.*
import java.util.concurrent.CompletableFuture

data class ProvideTopicPayload(var topic: String, var discussionId: UUID)

@RestController
class ProvideTopicRessource(private var commandGateway: CommandGateway) {

    var logger = KotlinLogging.logger {}

    @CrossOrigin
    @PostMapping("/debug/providetopic")
    fun processDebugCommand(
        @RequestParam topic: String,
        @RequestParam discussionId: UUID
    ): CompletableFuture<Any> {
        return commandGateway.send(ProvideTopicCommand(discussionId, topic))
    }

    @CrossOrigin
    @PostMapping("/providetopic/{aggregateId}")
    fun processCommand(
        @PathVariable("aggregateId") aggregateId: UUID,
        @RequestBody payload: ProvideTopicPayload
    ): CompletableFuture<Any> {
        return commandGateway.send(
            ProvideTopicCommand(topic = payload.topic, discussionId = payload.discussionId)
        )
    }
}
