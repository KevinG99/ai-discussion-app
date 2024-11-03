package com.versilite.discussion_table.decidediscussionformat.internal

import com.versilite.discussion_table.domain.commands.decidediscussionformat.DecideDiscussionFormatCommand
import mu.KotlinLogging
import org.axonframework.commandhandling.gateway.CommandGateway
import org.springframework.web.bind.annotation.*
import java.util.*
import java.util.concurrent.CompletableFuture


data class DecideDiscussionFormatPayload(
    var discussionFormat: String,
    var turnOrderRules: List<String>,
    var discussionId: UUID
)

@RestController
class DecideDiscussionFormatRessource(private var commandGateway: CommandGateway) {

    var logger = KotlinLogging.logger {}


    @CrossOrigin
    @PostMapping("/debug/decidediscussionformat")
    fun processDebugCommand(
        @RequestParam discussionFormat: String,
        @RequestParam turnOrderRules: List<String>,
        @RequestParam discussionId: UUID
    ): CompletableFuture<Any> {
        return commandGateway.send(
            DecideDiscussionFormatCommand(
                discussionFormat = discussionFormat,
                turnOrderRules = turnOrderRules,
                discussionId = discussionId
            )
        )
    }


    @CrossOrigin
    @PostMapping("/decidediscussionformat/{aggregateId}")
    fun processCommand(
        @PathVariable("aggregateId") aggregateId: UUID,
        @RequestBody payload: DecideDiscussionFormatPayload
    ): CompletableFuture<Any> {
        return commandGateway.send(
            DecideDiscussionFormatCommand(
                discussionFormat = payload.discussionFormat,
                turnOrderRules = payload.turnOrderRules,
                discussionId = payload.discussionId
            )
        )
    }


}
