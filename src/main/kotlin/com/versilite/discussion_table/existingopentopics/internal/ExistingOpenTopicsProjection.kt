package com.versilite.discussion_table.existingopentopics.internal

import com.versilite.discussion_table.events.TopicProvidedEvent
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.axonframework.eventhandling.EventHandler
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Component
import java.util.*

@Entity
@Table(name = "existing_open_topics")
class ExistingOpenTopicsProjection {
    @Id
    @Column(name = "discussion_id")
    lateinit var discussionId: UUID

    @Column(name = "topic")
    lateinit var topic: String
}

interface ExistingOpenTopicsRepository : JpaRepository<ExistingOpenTopicsProjection, UUID> {
    fun findByDiscussionId(discussionId: UUID): ExistingOpenTopicsProjection?
}

@Component
class ExistingOpenTopicsEventHandler(private val repository: ExistingOpenTopicsRepository) {
    @EventHandler
    fun on(event: TopicProvidedEvent) {
        repository.save(
            ExistingOpenTopicsProjection().apply {
                discussionId = event.discussionId
                topic = event.topic
            }
        )
    }
} 