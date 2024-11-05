package com.versilite.discussion_table.contributionstate.internal

import com.versilite.discussion_table.contributionstate.ContributionStateReadModel
import com.versilite.discussion_table.events.FirstRoundCompletedEvent
import com.versilite.discussion_table.events.NextContributorSetEvent
import org.axonframework.eventhandling.EventHandler
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Component
import java.util.*

interface ContributionStateRepository : JpaRepository<ContributionStateReadModel, UUID> {
    fun findByDiscussionId(discussionId: UUID): ContributionStateReadModel?
}

@Component
class ContributionStateProjector(private val repository: ContributionStateRepository) {
    @EventHandler
    fun on(event: NextContributorSetEvent) {
        val state =
            repository.findByDiscussionId(event.discussionId)
            ?: ContributionStateReadModel().apply { discussionId = event.discussionId }
        state.currentContributorId = event.nextContributorId
        repository.save(state)
    }

    @EventHandler
    fun on(event: FirstRoundCompletedEvent) {
        val state =
            repository.findByDiscussionId(event.discussionId)
            ?: ContributionStateReadModel().apply { discussionId = event.discussionId }
        state.isFirstRoundComplete = true
        repository.save(state)
    }
}
