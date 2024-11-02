package com.versilite.discussion_table.discussionsetup.internal

import com.versilite.discussion_table.domain.commands.discussionsetup.SetupDiscussionCommand
import mu.KotlinLogging
import org.axonframework.commandhandling.gateway.CommandGateway
import org.springframework.web.bind.annotation.*
import java.util.*
import java.util.concurrent.CompletableFuture


data class DiscussionSetupPayload(
    var topic: String,
    var discussionId: UUID
)

@RestController
class SetupDiscussionRessource(private var commandGateway: CommandGateway) {

    var logger = KotlinLogging.logger {}


    @CrossOrigin
    @PostMapping("/debug/discussionsetup")
    fun processDebugCommand(
        @RequestParam topic: String,
        @RequestParam discussionId: UUID
    ): CompletableFuture<Any> {
        return commandGateway.send(
            SetupDiscussionCommand(
                discussionId, topic
            )
        )
    }


    @CrossOrigin
    @PostMapping("/discussionsetup/{aggregateId}")
    fun processCommand(
        @PathVariable("aggregateId") aggregateId: UUID,
        @RequestBody payload: DiscussionSetupPayload
    ): CompletableFuture<Any> {
        return commandGateway.send(
            SetupDiscussionCommand(
                topic = payload.topic,
                discussionId = payload.discussionId
            )
        )
    }


}
