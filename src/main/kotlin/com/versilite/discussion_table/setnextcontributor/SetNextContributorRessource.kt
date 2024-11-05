package com.versilite.discussion_table.setnextcontributor

import com.versilite.discussion_table.domain.commands.setnextcontributor.SetNextContributorCommand
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import mu.KotlinLogging
import org.axonframework.commandhandling.gateway.CommandGateway
import org.springframework.web.bind.annotation.*
import java.util.*
import java.util.concurrent.CompletableFuture

data class SetNextContributorPayload(
    val discussionId: UUID,
    val moderatorId: UUID,
    val nextContributorId: UUID
)

@RestController
@RequestMapping("/api/v1")
@Tag(
    name = "Discussion Flow",
    description = "API endpoints for managing discussion flow and turn order"
)
class SetNextContributorResource(private val commandGateway: CommandGateway) {
    private val logger = KotlinLogging.logger {}

    @Operation(
        summary = "Set next contributor",
        description =
        "Allows the moderator to designate the next participant who should contribute to the discussion"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Successfully set next contributor",
        content = [Content(mediaType = "application/json")]
    )
    @ApiResponse(
        responseCode = "400",
        description = "Invalid request (e.g., moderator not found, invalid participant)",
        content = [Content(mediaType = "application/json")]
    )
    @CrossOrigin
    @PostMapping("/discussions/{discussionId}/next-contributor")
    fun processCommand(
        @PathVariable discussionId: UUID,
        @RequestBody payload: SetNextContributorPayload
    ): CompletableFuture<Any> {
        logger.info {
            "Setting next contributor ${payload.nextContributorId} for discussion $discussionId"
        }

        require(discussionId == payload.discussionId) {
            "Path discussionId does not match payload discussionId"
        }

        return commandGateway.send(
            SetNextContributorCommand(
                discussionId = payload.discussionId,
                moderatorId = payload.moderatorId,
                nextContributorId = payload.nextContributorId
            )
        )
    }

    @CrossOrigin
    @PostMapping("/debug/set-next-contributor")
    fun processDebugCommand(
        @RequestParam discussionId: UUID,
        @RequestParam moderatorId: UUID,
        @RequestParam nextContributorId: UUID
    ): CompletableFuture<Any> {
        logger.info {
            "Debug endpoint: Setting next contributor $nextContributorId for discussion $discussionId"
        }

        return commandGateway.send(
            SetNextContributorCommand(
                discussionId = discussionId,
                moderatorId = moderatorId,
                nextContributorId = nextContributorId
            )
        )
    }
}
