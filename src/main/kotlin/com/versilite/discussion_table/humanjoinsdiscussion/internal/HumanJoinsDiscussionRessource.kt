package com.versilite.discussion_table.humanjoinsdiscussion.internal

import com.versilite.discussion_table.domain.commands.humanjoinsdiscussion.HumanJoinsDiscussionCommand
import mu.KotlinLogging
import org.axonframework.commandhandling.gateway.CommandGateway
import org.springframework.web.bind.annotation.*
import java.util.*
import java.util.concurrent.CompletableFuture

data class HumanJoinsDiscussionPayload(
    val participantId: UUID,
    val discussionId: UUID
)

@RestController
@RequestMapping("/api/v1")
class HumanJoinsDiscussionResource(private val commandGateway: CommandGateway) {
    private val logger = KotlinLogging.logger {}

    @CrossOrigin
    @PostMapping("/debug/human-joins-discussion")
    fun processDebugCommand(
        @RequestParam participantId: UUID,
        @RequestParam discussionId: UUID
    ): CompletableFuture<Any> {
        logger.info { "Debug endpoint: Human $participantId joining discussion $discussionId" }
        return commandGateway.send(
            HumanJoinsDiscussionCommand(
                participantId = participantId,
                discussionId = discussionId
            )
        )
    }

    @CrossOrigin
    @PostMapping("/discussions/{discussionId}/join-human")
    fun processCommand(
        @PathVariable discussionId: UUID,
        @RequestBody payload: HumanJoinsDiscussionPayload
    ): CompletableFuture<Any> {
        logger.info { "Human ${payload.participantId} joining discussion $discussionId" }

        require(discussionId == payload.discussionId) {
            "Path discussionId does not match payload discussionId"
        }

        return commandGateway.send(
            HumanJoinsDiscussionCommand(
                participantId = payload.participantId,
                discussionId = payload.discussionId
            )
        )
    }
}