package com.versilite.discussion_table.domain

import com.versilite.discussion_table.domain.commands.agentjoinsdiscussion.AgentJoinsDiscussionCommand
import com.versilite.discussion_table.domain.commands.aicontributionfailed.AiContributionFailedCommand
import com.versilite.discussion_table.domain.commands.checkconsensous.CheckConsensusCommand
import com.versilite.discussion_table.domain.commands.completefirstround.CompleteFirstRoundCommand
import com.versilite.discussion_table.domain.commands.contributetodiscussion.ContributeToDiscussionCommand
import com.versilite.discussion_table.domain.commands.decidediscussionformat.DecideDiscussionFormatCommand
import com.versilite.discussion_table.domain.commands.definemoderator.DefineModeratorCommand
import com.versilite.discussion_table.domain.commands.discussionsetup.SetupDiscussionCommand
import com.versilite.discussion_table.domain.commands.failsatisfactionassesment.FailSatisfactionAssesmentCommand
import com.versilite.discussion_table.domain.commands.humanjoinsdiscussion.HumanJoinsDiscussionCommand
import com.versilite.discussion_table.domain.commands.providetopic.ProvideTopicCommand
import com.versilite.discussion_table.domain.commands.recordparticipantsatisfaction.RecordParticipantSatisfactionCommand
import com.versilite.discussion_table.domain.commands.setnextcontributor.SetNextContributorCommand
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

    private val firstRoundContributions = mutableMapOf<UUID, Boolean>()
    private var isFirstRoundComplete = false
    private var nextContributorId: UUID? = null

    private val participantSatisfaction = mutableMapOf<UUID, Boolean>()

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    fun handle(command: ProvideTopicCommand) {
        // Basic topic validation
        require(command.topic.isNotBlank()) { "Topic cannot be empty" }
        require(command.topic.length in 3..500) { "Topic must be between 3 and 500 characters" }

        // Sanitize topic - remove excessive whitespace
        val sanitizedTopic = command.topic.trim().replace("\\s+".toRegex(), " ")

        AggregateLifecycle.apply(
            TopicProvidedEvent(topic = sanitizedTopic, discussionId = command.discussionId)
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
            DiscussionSetupEvent(topic = sanitizedTopic, discussionId = command.discussionId)
        )
    }

    @CommandHandler
    fun handle(command: AgentJoinsDiscussionCommand) {
        // Business rule: Discussion must be setup before agents can join
        require(isSetup) { "Discussion must be setup before agents can join" }

        // Business rule: Agent cannot join twice (if we track participants)
        require(!participants.contains(command.participantId)) {
            "Agent has already joined this discussion"
        }

        AggregateLifecycle.apply(
            AgentJoinedEvent(
                participantId = command.participantId, discussionId = command.discussionId
            )
        )
    }

    @CommandHandler
    fun handle(command: HumanJoinsDiscussionCommand) {
        // Business rule: Discussion must be setup before humans can join
        require(isSetup) { "Discussion must be setup before humans can join" }

        // Business rule: Human cannot join twice
        require(!participants.contains(command.participantId)) {
            "Human has already joined this discussion"
        }

        AggregateLifecycle.apply(
            HumanJoinedEvent(
                participantId = command.participantId, discussionId = command.discussionId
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
                discussionId = command.discussionId, moderatorId = command.moderatorId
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

        val allowedTurnOrderRules = setOf("Moderator decides next contributor")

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

    @CommandHandler
    fun handle(command: ContributeToDiscussionCommand) {
        // Validate discussion state - this is an invariant
        check(isSetup) { "Discussion must be setup before contributions can be made" }

        // Validate participant - this is a precondition about the command argument
        require(participants.contains(command.participantId)) { "Only participants can contribute" }

        // Validate contribution content - these are preconditions
        require(command.contribution.isNotBlank()) { "Contribution cannot be empty" }
        require(command.contribution.length <= 5000) { "Contribution too long (max 5000 chars)" }

        val isFirstContribution = !firstRoundContributions.containsKey(command.participantId)

        // Validate round state - this is an invariant
        if (!isFirstContribution) {
            check(isFirstRoundComplete) {
                "Cannot make subsequent contributions until first round is complete"
            }
        }

        // Business rule: Only the next contributor can contribute (except during first round)
        if (!isFirstContribution) {
            check(command.participantId == nextContributorId) {
                "Only the designated next contributor can make a contribution"
            }
        }

        AggregateLifecycle.apply(
            ContributionMadeEvent(
                discussionId = command.discussionId,
                participantId = command.participantId,
                contribution = command.contribution,
                isFirstRound = isFirstContribution
            )
        )
    }

    @CommandHandler
    fun handle(command: CompleteFirstRoundCommand) {
        // Validate round state - these are invariants about the aggregate's state
        check(!isFirstRoundComplete) { "First round is already complete" }
        check(firstRoundContributions.isNotEmpty()) {
            "Cannot complete first round with no contributions"
        }

        AggregateLifecycle.apply(FirstRoundCompletedEvent(discussionId = command.discussionId))
    }

    @CommandHandler
    fun handle(command: SetNextContributorCommand) {
        // Business rule: Only allow setting next contributor after moderator is defined
        check(moderatorId != null) { "Moderator must be defined before setting next contributor" }
        check(command.moderatorId == moderatorId) { "Only the moderator can set the next contributor" }

        // Business rule: Next contributor must be a participant
        require(participants.contains(command.nextContributorId)) {
            "Next contributor must be a participant in the discussion"
        }

        AggregateLifecycle.apply(
            NextContributorSetEvent(
                discussionId = command.discussionId, nextContributorId = command.nextContributorId
            )
        )
    }

    @CommandHandler
    fun handle(command: AiContributionFailedCommand) {
        // Validate that the participant exists
        require(participants.contains(command.participantId)) {
            "Participant not found in discussion"
        }

        AggregateLifecycle.apply(
            AiContributionFailedEvent(
                discussionId = command.discussionId,
                participantId = command.participantId,
                errorMessage = command.errorMessage,
                isFirstRound = command.isFirstRound
            )
        )
    }

    @CommandHandler
    fun handle(command: RecordParticipantSatisfactionCommand) {
        require(participants.contains(command.participantId)) {
            "Only participants can update their satisfaction state"
        }

        AggregateLifecycle.apply(
            ParticipantSatisfactionRecordedEvent(
                discussionId = command.discussionId,
                participantId = command.participantId,
                isSatisfied = command.isSatisfied,
                reason = command.reason
            )
        )
    }

    @CommandHandler
    fun handle(command: FailSatisfactionAssesmentCommand) {
        require(participants.contains(command.participantId)) {
            "Participant not found in discussion"
        }

        AggregateLifecycle.apply(
            SatisfactionAssessmentFailedEvent(
                discussionId = command.discussionId,
                participantId = command.participantId,
                errorMessage = command.errorMessage
            )
        )
    }

    @CommandHandler
    fun handle(command: CheckConsensusCommand) {
        // Validate discussion state
        check(isSetup) { "Discussion must be setup before consensus can be checked" }
        check(participants.isNotEmpty()) { "Discussion must have participants before consensus can be checked" }

        // Check if we have satisfaction recorded for all participants
        val allParticipantsRecorded = participants.all { participantId ->
            participantSatisfaction.containsKey(participantId)
        }
        check(allParticipantsRecorded) { "Not all participants have recorded their satisfaction" }

        // Check if all participants are satisfied
        val consensusReached = participantSatisfaction.values.all { it }

        if (consensusReached) {
            AggregateLifecycle.apply(
                ConsensusReachedEvent(
                    discussionId = command.discussionId
                )
            )
        }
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

    @EventSourcingHandler
    fun on(event: ContributionMadeEvent) {
        if (event.isFirstRound) {
            firstRoundContributions[event.participantId] = true
        }
    }

    @EventSourcingHandler
    fun on(event: FirstRoundCompletedEvent) {
        isFirstRoundComplete = true
    }

    @EventSourcingHandler
    fun on(event: NextContributorSetEvent) {
        // Update the state to track the next contributor
        nextContributorId = event.nextContributorId
    }

    @EventSourcingHandler
    fun on(event: AiContributionFailedEvent) {
        // We might want to track failed attempts or update state
        // depending on business requirements
    }

    @EventSourcingHandler
    fun on(event: ParticipantSatisfactionRecordedEvent) {
        participantSatisfaction[event.participantId] = event.isSatisfied
    }

    @EventSourcingHandler
    fun on(event: SatisfactionAssessmentFailedEvent) {
        // We might want to track failed attempts or update state
        // depending on business requirements
    }

    @EventSourcingHandler
    fun on(event: ConsensusReachedEvent) {
        // No state changes needed
    }

}
