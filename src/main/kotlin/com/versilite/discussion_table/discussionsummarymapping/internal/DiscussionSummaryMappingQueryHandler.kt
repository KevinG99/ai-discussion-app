package com.versilite.discussion_table.discussionsummarymapping.internal

import com.versilite.discussion_table.discussionsummarymapping.FindSummaryIdQuery
import com.versilite.discussion_table.events.DiscussionSummaryInitiatedEvent
import org.axonframework.config.ProcessingGroup
import org.axonframework.eventhandling.EventHandler
import org.axonframework.queryhandling.QueryHandler
import org.springframework.stereotype.Component
import java.util.*
import java.util.concurrent.ConcurrentHashMap

@ProcessingGroup("discussion-summary-mapping")
@Component
class DiscussionSummaryMappingQueryHandler(
    private val repository: DiscussionSummaryMappingRepository
) {
    // In-memory cache for quick lookups
    private val mappingCache = ConcurrentHashMap<UUID, UUID>() // discussionId -> summaryId

    @EventHandler
    fun on(event: DiscussionSummaryInitiatedEvent) {
        mappingCache[event.discussionId] = event.summaryId
    }

    @QueryHandler
    fun handle(query: FindSummaryIdQuery): UUID? {
        // First try cache
        return mappingCache[query.discussionId]
        // Fallback to database if not in cache
            ?: repository.findByDiscussionId(query.discussionId)?.summaryId?.also {
                // Update cache if found in database
                mappingCache[query.discussionId] = it
            }
    }

    // For testing
    fun clearCache() {
        mappingCache.clear()
    }
}
