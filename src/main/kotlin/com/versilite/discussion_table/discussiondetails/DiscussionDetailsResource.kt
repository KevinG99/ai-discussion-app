package com.versilite.discussion_table.discussiondetails

import org.axonframework.queryhandling.QueryGateway
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.*
import java.util.concurrent.CompletableFuture

@RestController
@RequestMapping("/api/discussions")
class DiscussionDetailsResource(
    private val queryGateway: QueryGateway
) {
    @GetMapping("/{discussionId}/details")
    fun getDiscussionDetails(
        @PathVariable discussionId: UUID
    ): CompletableFuture<DiscussionDetailsResponse> {
        return queryGateway
            .query(
                DiscussionDetailsReadModelQuery(discussionId),
                DiscussionDetailsReadModel::class.java
            )
            .thenApply { readModel ->
                DiscussionDetailsResponse(
                    discussionId = readModel.discussionId,
                    topic = readModel.topic,
                    participants = readModel.participants.toList()
                )
            }
    }
}

data class DiscussionDetailsResponse(
    val discussionId: UUID,
    val topic: String?,
    val participants: List<UUID>
) 