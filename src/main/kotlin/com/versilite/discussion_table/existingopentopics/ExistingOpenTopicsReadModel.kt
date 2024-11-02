package com.versilite.discussion_table.existingopentopics

import com.versilite.discussion_table.common.Query
import com.versilite.discussion_table.existingopentopics.internal.ExistingOpenTopicsRepository
import org.axonframework.queryhandling.QueryHandler
import org.springframework.stereotype.Component
import java.util.*

data class ExistingOpenTopicsReadModelQuery(val discussionId: UUID) : Query

data class ExistingOpenTopicsReadModel(
    val topic: String,
    val discussionId: UUID
)

@Component
class ExistingOpenTopicsQueryHandler(private val repository: ExistingOpenTopicsRepository) {
    @QueryHandler
    fun handle(query: ExistingOpenTopicsReadModelQuery): ExistingOpenTopicsReadModel? {
        return repository.findByDiscussionId(query.discussionId)?.let { projection ->
            ExistingOpenTopicsReadModel(
                discussionId = projection.discussionId,
                topic = projection.topic
            )
        }
    }
} 