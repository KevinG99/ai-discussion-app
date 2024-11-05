package com.versilite.discussion_table.discussionagentcontext.internal

import com.versilite.discussion_table.discussionagentcontext.DiscussionAgentContextReadModel
import com.versilite.discussion_table.discussionagentcontext.DiscussionAgentContextReadModelQuery
import org.axonframework.queryhandling.QueryGateway
import org.springframework.web.bind.annotation.*
import java.util.*
import java.util.concurrent.CompletableFuture

@RestController
@RequestMapping("/api/v1")
class DiscussionAgentContextResource(private val queryGateway: QueryGateway) {
    
    @CrossOrigin
    @GetMapping("/discussions/context/{discussionId}")
    fun getDiscussionContext(
        @PathVariable discussionId: UUID,
        @RequestParam topic: String
    ): CompletableFuture<DiscussionAgentContextReadModel> {
        return queryGateway.query(
            DiscussionAgentContextReadModelQuery(
                discussionId = discussionId,
                topic = topic
            ),
            DiscussionAgentContextReadModel::class.java
        )
    }
} 