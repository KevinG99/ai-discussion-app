package com.versilite.discussion_table.existingopentopics

import com.versilite.discussion_table.common.Query
import com.versilite.discussion_table.events.TopicProvidedEvent
import com.versilite.discussion_table.existingopentopics.internal.ExistingOpenTopicsProjection
import com.versilite.discussion_table.existingopentopics.internal.ExistingOpenTopicsRepository
import org.axonframework.config.ProcessingGroup
import org.axonframework.eventhandling.EventHandler
import org.axonframework.queryhandling.QueryHandler
import org.springframework.stereotype.Component
import java.util.*
import java.util.concurrent.ConcurrentLinkedDeque

data class ExistingOpenTopicsReadModelQuery(val discussionId: UUID) : Query

data class ExistingOpenTopicsReadModel(val topic: String, val discussionId: UUID)

@ProcessingGroup("existing-open-topics")
@Component
class ExistingOpenTopicsQueryHandler(private val repository: ExistingOpenTopicsRepository) {
    private val limitedDeque = ConcurrentLinkedDeque<ExistingOpenTopicsProjection>()

    @QueryHandler
    fun handle(query: ExistingOpenTopicsReadModelQuery): ExistingOpenTopicsReadModel? {
        // First try memory cache
        val inMemoryEntity = limitedDeque.find { it.discussionId == query.discussionId }
        // Fallback to database if not in memory
        val persistedEntity =
            if (inMemoryEntity == null) repository.findByDiscussionId(query.discussionId) else null

        return (inMemoryEntity ?: persistedEntity)?.let { projection ->
            ExistingOpenTopicsReadModel(discussionId = projection.discussionId, topic = projection.topic)
        }
    }

    @EventHandler
    fun on(event: TopicProvidedEvent) {
        // Maintain max size of 20
        while (limitedDeque.size > 20) {
            limitedDeque.pollFirst()
        }

        val entity =
            ExistingOpenTopicsProjection().apply {
                discussionId = event.discussionId
                topic = event.topic
        }

        // Remove old version if exists
        limitedDeque.removeIf { it.discussionId == event.discussionId }
        // Add new version
        limitedDeque.push(entity)
    }
}
