package com.versilite.discussion_table.discussionagentcontext.internal

import com.versilite.discussion_table.discussionagentcontext.DiscussionAgentContextReadModel
import com.versilite.discussion_table.discussionagentcontext.DiscussionAgentContextReadModelQuery
import com.versilite.discussion_table.discussionagentcontext.DiscussionNotFoundException
import org.axonframework.queryhandling.QueryGateway
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.*
import java.util.concurrent.CompletableFuture

@RestController
@RequestMapping("/api/v1")
class DiscussionAgentContextResource(private val queryGateway: QueryGateway) {
    
    @CrossOrigin
    @GetMapping("/discussions/{discussionId}/context")
    fun getDiscussionContext(
        @PathVariable discussionId: UUID
    ): CompletableFuture<DiscussionAgentContextReadModel> {
        return queryGateway
            .query(
                DiscussionAgentContextReadModelQuery(discussionId),
                DiscussionAgentContextReadModel::class.java
            )
    }

    @ExceptionHandler(DiscussionNotFoundException::class)
    fun handleDiscussionNotFound(ex: DiscussionNotFoundException): ResponseEntity<String> {
        return ResponseEntity.notFound().build()
    }
} 