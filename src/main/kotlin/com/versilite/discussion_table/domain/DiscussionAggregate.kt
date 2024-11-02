package com.versilite.discussion_table.domain

import com.versilite.discussion_table.domain.commands.discussionsetup.SetupDiscussionCommand
import com.versilite.discussion_table.domain.commands.providetopic.ProvideTopicCommand
import com.versilite.discussion_table.events.DiscussionSetupEvent
import com.versilite.discussion_table.events.TopicProvidedEvent
import org.axonframework.commandhandling.CommandHandler
import org.axonframework.eventsourcing.EventSourcingHandler
import org.axonframework.modelling.command.AggregateCreationPolicy
import org.axonframework.modelling.command.AggregateIdentifier
import org.axonframework.modelling.command.AggregateLifecycle
import org.axonframework.modelling.command.CreationPolicy
import org.axonframework.spring.stereotype.Aggregate
import java.util.*

@Aggregate
class DiscussionAggregate {

    @AggregateIdentifier
    lateinit var discussionId: UUID

    private var isSetup: Boolean = false

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    fun handle(command: ProvideTopicCommand) {
        // Basic topic validation
        require(command.topic.isNotBlank()) { "Topic cannot be empty" }
        require(command.topic.length in 3..500) { "Topic must be between 3 and 500 characters" }

        // Sanitize topic - remove excessive whitespace
        val sanitizedTopic = command.topic.trim().replace("\\s+".toRegex(), " ")

        AggregateLifecycle.apply(
            TopicProvidedEvent(
                topic = sanitizedTopic,
                discussionId = command.discussionId
            )
        )
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    fun handle(command: SetupDiscussionCommand) {
        // Validate discussion ID
        require(!command.discussionId.toString().isBlank()) { "Discussion ID cannot be empty" }

        // Validate topic
        require(command.topic.isNotBlank()) { "Topic cannot be empty" }
        require(command.topic.length in 3..500) { "Topic must be between 3 and 500 characters" }

        // Check if discussion can be setup
        require(!isSetup) { "Discussion is already setup" }

        // Sanitize topic - remove excessive whitespace
        val sanitizedTopic = command.topic.trim().replace("\\s+".toRegex(), " ")

        // Create and apply the event
        AggregateLifecycle.apply(
            DiscussionSetupEvent(
                topic = sanitizedTopic,
                discussionId = command.discussionId
            )
        )
    }

    @EventSourcingHandler
    fun on(event: TopicProvidedEvent) {
        discussionId = event.discussionId
    }

    @EventSourcingHandler
    fun on(event: DiscussionSetupEvent) {
        discussionId = event.discussionId
        isSetup = true
    }
}
