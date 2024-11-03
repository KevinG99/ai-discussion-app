package com.versilite.discussion_table.definemoderator.internal

import com.versilite.discussion_table.domain.commands.definemoderator.DefineModeratorCommand
import mu.KotlinLogging
import org.axonframework.commandhandling.gateway.CommandGateway
import org.springframework.web.bind.annotation.*
import java.util.*
import java.util.concurrent.CompletableFuture


data class DefineModeratorPayload(
    var moderatorId: UUID,
    var discussionId: UUID
)

@RestController
class DefineModeratorRessource(private var commandGateway: CommandGateway) {

    var logger = KotlinLogging.logger {}


    @CrossOrigin
    @PostMapping("/debug/definemoderator")
    fun processDebugCommand(
        @RequestParam participantId: UUID,
        @RequestParam discussionId: UUID
    ): CompletableFuture<Any> {
        return commandGateway.send(
            DefineModeratorCommand(
                participantId,
                discussionId
            )
        )
    }


    @CrossOrigin
    @PostMapping("/definemoderator/{aggregateId}")
    fun processCommand(
        @PathVariable("aggregateId") aggregateId: UUID,
        @RequestBody payload: DefineModeratorPayload
    ): CompletableFuture<Any> {
        return commandGateway.send(
            DefineModeratorCommand(
                payload.moderatorId,
                payload.discussionId
            )
        )
    }
}
