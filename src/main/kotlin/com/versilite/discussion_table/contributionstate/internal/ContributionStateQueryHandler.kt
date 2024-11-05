package com.versilite.discussion_table.contributionstate.internal

import com.versilite.discussion_table.contributionstate.ContributionStateQuery
import com.versilite.discussion_table.contributionstate.ContributionStateReadModel
import com.versilite.discussion_table.events.FirstRoundCompletedEvent
import com.versilite.discussion_table.events.NextContributorSetEvent
import org.axonframework.config.ProcessingGroup
import org.axonframework.eventhandling.EventHandler
import org.axonframework.queryhandling.QueryHandler
import org.springframework.stereotype.Component
import java.util.concurrent.ConcurrentLinkedDeque

@ProcessingGroup("contribution-state")
@Component
class ContributionStateQueryHandler(private val repository: ContributionStateRepository) {
    private val limitedDeque = ConcurrentLinkedDeque<ContributionStateReadModel>()

    @QueryHandler
    fun handle(query: ContributionStateQuery): ContributionStateReadModel {
        // First try memory cache
        val inMemoryEntity = limitedDeque.find { it.discussionId == query.discussionId }
        // Fallback to database if not in memory
        val persistedEntity =
            if (inMemoryEntity == null) repository.findByDiscussionId(query.discussionId) else null

        return (inMemoryEntity ?: persistedEntity)
            ?: throw IllegalStateException(
                "No contribution state found for discussion: ${query.discussionId}"
            )
    }

    @EventHandler
    fun on(event: NextContributorSetEvent) {
        // Maintain max size of 20
        while (limitedDeque.size > 20) {
            limitedDeque.pollFirst()
        }

        val entity =
            limitedDeque.find { it.discussionId == event.discussionId }
            ?: ContributionStateReadModel().apply {
                discussionId = event.discussionId
                isFirstRoundComplete = false
            }

        entity.currentContributorId = event.nextContributorId

        // Remove old version if exists
        limitedDeque.removeIf { it.discussionId == event.discussionId }
        // Add new version
        limitedDeque.push(entity)
    }

    @EventHandler
    fun on(event: FirstRoundCompletedEvent) {
        // Maintain max size of 20
        while (limitedDeque.size > 20) {
            limitedDeque.pollFirst()
        }

        val entity =
            limitedDeque.find { it.discussionId == event.discussionId }
                ?: ContributionStateReadModel().apply { discussionId = event.discussionId }

        entity.isFirstRoundComplete = true

        // Remove old version if exists
        limitedDeque.removeIf { it.discussionId == event.discussionId }
        // Add new version
        limitedDeque.push(entity)
    }
}
