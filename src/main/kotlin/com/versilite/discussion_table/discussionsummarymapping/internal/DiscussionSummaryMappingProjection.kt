package com.versilite.discussion_table.discussionsummarymapping.internal

import com.versilite.discussion_table.events.DiscussionSummaryInitiatedEvent
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.axonframework.eventhandling.EventHandler
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Component
import java.util.*

interface DiscussionSummaryMappingRepository : JpaRepository<DiscussionSummaryMapping, UUID> {
    fun findByDiscussionId(discussionId: UUID): DiscussionSummaryMapping?
}

@Entity
@Table(name = "discussion_summary_mapping")
class DiscussionSummaryMapping {
    @Id
    @Column(name = "discussion_id")
    lateinit var discussionId: UUID

    @Column(name = "summary_id")
    lateinit var summaryId: UUID
}

@Component
class DiscussionSummaryMappingProjector(
    private val repository: DiscussionSummaryMappingRepository
) {
    @EventHandler
    fun on(event: DiscussionSummaryInitiatedEvent) {
        repository.save(
            DiscussionSummaryMapping().apply {
                discussionId = event.discussionId
                summaryId = event.summaryId
        })
    }
}
