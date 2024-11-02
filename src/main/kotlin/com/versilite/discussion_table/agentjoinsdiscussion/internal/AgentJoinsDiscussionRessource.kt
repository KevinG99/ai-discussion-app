package com.versilite.discussion_table.agentjoinsdiscussion.internal

import com.versilite.discussion_table.domain.commands.agentjoinsdiscussion.AgentJoinsDiscussionCommand
import mu.KotlinLogging
import org.axonframework.commandhandling.gateway.CommandGateway
import org.springframework.web.bind.annotation.*
import java.util.*
import java.util.concurrent.CompletableFuture

data class AgentJoinsDiscussionPayload(
    val participantId: UUID,
    val discussionId: UUID
)

@RestController
@RequestMapping("/api/v1")
class AgentJoinsDiscussionRessource(private val commandGateway: CommandGateway) {
    private val logger = KotlinLogging.logger {}

    @CrossOrigin
    @PostMapping("/debug/agent-joins-discussion")
    fun processDebugCommand(
        @RequestParam participantId: UUID,
        @RequestParam discussionId: UUID
    ): CompletableFuture<Any> {
        logger.info { "Debug endpoint: Agent $participantId joining discussion $discussionId" }
        return commandGateway.send(
            AgentJoinsDiscussionCommand(
                participantId = participantId,
                discussionId = discussionId
            )
        )
    }

    @CrossOrigin
    @PostMapping("/discussions/{discussionId}/join-agent")
    fun processCommand(
        @PathVariable discussionId: UUID,
        @RequestBody payload: AgentJoinsDiscussionPayload
    ): CompletableFuture<Any> {
        logger.info { "Agent ${payload.participantId} joining discussion $discussionId" }

        require(discussionId == payload.discussionId) {
            "Path discussionId does not match payload discussionId"
        }

        return commandGateway.send(
            AgentJoinsDiscussionCommand(
                participantId = payload.participantId,
                discussionId = payload.discussionId
            )
        )
    }
}
