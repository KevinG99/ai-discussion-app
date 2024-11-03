package com.versilite.discussion_table.domain

import com.versilite.discussion_table.domain.commands.agentjoinsdiscussion.AgentJoinsDiscussionCommand
import com.versilite.discussion_table.domain.commands.decidediscussionformat.DecideDiscussionFormatCommand
import com.versilite.discussion_table.domain.commands.definemoderator.DefineModeratorCommand
import com.versilite.discussion_table.domain.commands.discussionsetup.SetupDiscussionCommand
import com.versilite.discussion_table.domain.commands.humanjoinsdiscussion.HumanJoinsDiscussionCommand
import com.versilite.discussion_table.domain.commands.providetopic.ProvideTopicCommand
import com.versilite.discussion_table.events.*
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
    private val participants: MutableSet<UUID> = mutableSetOf()
    private var moderatorId: UUID? = null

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

    @CommandHandler
    fun handle(command: AgentJoinsDiscussionCommand) {
        // Business rule: Discussion must be setup before agents can join
        require(isSetup) { "Discussion must be setup before agents can join" }

        // Business rule: Agent cannot join twice (if we track participants)
        require(!participants.contains(command.participantId)) { "Agent has already joined this discussion" }

        AggregateLifecycle.apply(
            AgentJoinedEvent(
                participantId = command.participantId,
                discussionId = command.discussionId
            )
        )
    }

    @CommandHandler
    fun handle(command: HumanJoinsDiscussionCommand) {
        // Business rule: Discussion must be setup before humans can join
        require(isSetup) { "Discussion must be setup before humans can join" }

        // Business rule: Human cannot join twice
        require(!participants.contains(command.participantId)) { "Human has already joined this discussion" }

        AggregateLifecycle.apply(
            HumanJoinedEvent(
                participantId = command.participantId,
                discussionId = command.discussionId
            )
        )
    }

    @CommandHandler
    fun handle(command: DefineModeratorCommand) {
        // Business rule: Discussion must be setup before defining moderator
        require(isSetup) { "Discussion must be setup before defining moderator" }

        // Business rule: Moderator must be a participant
        require(participants.contains(command.moderatorId)) {
            "Moderator must be a participant in the discussion"
        }

        AggregateLifecycle.apply(
            ModeratorDefinedEvent(
                discussionId = command.discussionId,
                moderatorId = command.moderatorId,
                nextContributorId = command.moderatorId
            )
        )
    }

    @CommandHandler
    fun handle(command: DecideDiscussionFormatCommand) {
        // Business rule: Discussion must be setup before format can be decided
        check(isSetup) { "Discussion must be setup before format can be decided" }

        // Business rule: Only moderator can decide format
        check(moderatorId != null) { "Moderator must be defined before deciding format" }

        // Business rule: Format must be one of the allowed types
        val allowedFormats = setOf("Round Robin", "Free Form", "Role Playing", "Structured Debate")
        require(command.discussionFormat in allowedFormats) {
            "Discussion format must be one of: ${allowedFormats.joinToString()}"
        }

        val allowedTurnOrderRules = setOf(
            "Moderator decides next contributor"
        )

        require(command.turnOrderRules.all { it in allowedTurnOrderRules }) {
            "Turn order rules must be one of: ${allowedTurnOrderRules.joinToString()}"
        }

        AggregateLifecycle.apply(
            DiscussionFormatDecidedEvent(
                discussionFormat = command.discussionFormat,
                turnOrderRules = command.turnOrderRules,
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

    @EventSourcingHandler
    fun on(event: AgentJoinedEvent) {
        // Track the participant for duplicate join prevention
        participants.add(event.participantId)
    }

    @EventSourcingHandler
    fun on(event: HumanJoinedEvent) {
        participants.add(event.participantId)
    }

    @EventSourcingHandler
    fun on(event: ModeratorDefinedEvent) {
        moderatorId = event.moderatorId
    }

    @EventSourcingHandler
    fun on(event: DiscussionFormatDecidedEvent) {
        // No state changes needed
    }
}
