package com.versilite.discussion_table.domain

import com.versilite.discussion_table.domain.commands.providetopic.ProvideTopicCommand
//import com.versilite.discussion_table.domain.commands.agentjoinsdiscussion.AgentJoinsDiscussionCommand
//import com.versilite.discussion_table.domain.commands.decidediscussionformat.DecideDiscussionFormatCommand
//import com.versilite.discussion_table.domain.commands.definemoderator.DefineModeratorCommand
//import com.versilite.discussion_table.domain.commands.discussionsetup.SetupDiscussionCommand
//import com.versilite.discussion_table.domain.commands.humanjoinsdiscussion.HumanJoinsDiscussionCommand
//import com.versilite.discussion_table.domain.commands.moderateassignnextcontributor.ModeratorAssignsNextContributorCommand
//import com.versilite.discussion_table.domain.commands.participantjoinsdiscussion.ParticipantJoinsDiscussionCommand
//import com.versilite.discussion_table.domain.commands.raisehumanobjection.RaiseHumanObjectionCommand
//import com.versilite.discussion_table.domain.commands.raiseobjection.RaiseObjectionCommand
//import com.versilite.discussion_table.domain.commands.reachconsensus.ReachConsensusCommand
//import com.versilite.discussion_table.domain.commands.receivecontributionagent.ReceiveContributionAgentCommand
//import com.versilite.discussion_table.domain.commands.receivecontributionagent.ReceiveContributionCommand
//import com.versilite.discussion_table.domain.commands.receivecontributionhuman.ReceiveContributionHumanCommand
//import com.versilite.discussion_table.domain.commands.satisfyagent.SatisfyAgentCommand
//import com.versilite.discussion_table.domain.commands.satisfyhuman.SatisfyHumanCommand
//import com.versilite.discussion_table.domain.commands.summarizediscussion.SummarizeDiscussionCommand
//import com.versilite.discussion_table.events.AgentContributedEvent
//import com.versilite.discussion_table.events.AgentJoinedEvent
//import com.versilite.discussion_table.events.AgentSatisfiedEvent
//import com.versilite.discussion_table.events.ConsensusReachedEvent
//import com.versilite.discussion_table.events.ContributionMadeEvent
//import com.versilite.discussion_table.events.DiscussionFormatDecidedEvent
//import com.versilite.discussion_table.events.DiscussionSetupEvent
//import com.versilite.discussion_table.events.DiscussionSummarizedEvent
//import com.versilite.discussion_table.events.HumanContributedEvent
//import com.versilite.discussion_table.events.HumanJoinedEvent
//import com.versilite.discussion_table.events.HumanObjectionRaisedEvent
//import com.versilite.discussion_table.events.HumanSatisfiedEvent
//import com.versilite.discussion_table.events.ModeratorDefinedEvent
//import com.versilite.discussion_table.events.NextContributorAssignedEvent
//import com.versilite.discussion_table.events.ObjectionRaisedEvent
//import com.versilite.discussion_table.events.ParticipantJoinedEvent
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


//        @CommandHandler
//        fun handle(command: ReachConsensusCommand) {
//
//               AggregateLifecycle.apply(ConsensusReachedEvent(			discussionId=command.discussionId))
//
//        }
//
//
//        @EventSourcingHandler
//        fun on(event: ConsensusReachedEvent){
//        // handle event
//            			discussionId=event.discussionId
//        }
//
//
//
//        @CommandHandler
//        fun handle(command: RaiseObjectionCommand) {
//
//               AggregateLifecycle.apply(ObjectionRaisedEvent(			discussionId=command.discussionId,
//			participantId=command.participantId))
//
//        }
//
//
//        @EventSourcingHandler
//        fun on(event: ObjectionRaisedEvent){
//        // handle event
//            			discussionId=event.discussionId
//        }
//
//
//
//        @CommandHandler
//        fun handle(command: SatisfyHumanCommand) {
//
//               AggregateLifecycle.apply(HumanSatisfiedEvent(			discussionId=command.discussionId,
//			participantId=command.participantId))
//
//        }
//
//
//        @EventSourcingHandler
//        fun on(event: HumanSatisfiedEvent){
//        // handle event
//            			discussionId=event.discussionId
//        }
//
//
//
//        @CommandHandler
//        fun handle(command: SatisfyAgentCommand) {
//
//               AggregateLifecycle.apply(AgentSatisfiedEvent(			discussionId=command.discussionId,
//			participantId=command.participantId))
//
//        }
//
//
//        @EventSourcingHandler
//        fun on(event: AgentSatisfiedEvent){
//        // handle event
//            			discussionId=event.discussionId
//        }
//
//
//
//        @CommandHandler
//        fun handle(command: RaiseHumanObjectionCommand) {
//
//               AggregateLifecycle.apply(HumanObjectionRaisedEvent(			discussionId=command.discussionId,
//			participantId=command.participantId))
//
//        }
//
//
//        @EventSourcingHandler
//        fun on(event: HumanObjectionRaisedEvent){
//        // handle event
//            			discussionId=event.discussionId
//        }
//
//
//
//        @CommandHandler
//        fun handle(command: SummarizeDiscussionCommand) {
//
//               AggregateLifecycle.apply(DiscussionSummarizedEvent(			discussionId=command.discussionId,
//			discussionSummary=command.discussionSummary))
//
//        }
//
//
//        @EventSourcingHandler
//        fun on(event: DiscussionSummarizedEvent){
//        // handle event
//            			discussionId=event.discussionId
//        }
//
//
//
//        @CommandHandler
//        fun handle(command: ModeratorAssignsNextContributorCommand) {
//
//               AggregateLifecycle.apply(NextContributorAssignedEvent(			participantId=command.participantId))
//
//        }
//
//
//        @EventSourcingHandler
//        fun on(event: NextContributorAssignedEvent){
//        // handle event
//
//        }
//
//
//
//        @CommandHandler
//        fun handle(command: ReceiveContributionCommand) {
//
//               AggregateLifecycle.apply(ContributionMadeEvent(			contribution=command.contribution,
//			participantId=command.participantId,
//			discussionId=command.discussionId))
//
//        }
//
//
//        @EventSourcingHandler
//        fun on(event: ContributionMadeEvent){
//        // handle event
//            			discussionId=event.discussionId
//        }
//
//
//
//        @CommandHandler
//        fun handle(command: ReceiveContributionAgentCommand) {
//
//               AggregateLifecycle.apply(AgentContributedEvent(			contribution=command.contribution,
//			participantId=command.participantId,
//			discussionId=command.discussionId))
//
//        }
//
//
//        @EventSourcingHandler
//        fun on(event: AgentContributedEvent){
//        // handle event
//            			discussionId=event.discussionId
//        }
//
//
//
//        @CommandHandler
//        fun handle(command: ReceiveContributionHumanCommand) {
//
//               AggregateLifecycle.apply(HumanContributedEvent(			contribution=command.contribution,
//			participantId=command.participantId,
//			discussionId=command.discussionId))
//
//        }
//
//
//        @EventSourcingHandler
//        fun on(event: HumanContributedEvent){
//        // handle event
//            			discussionId=event.discussionId
//        }
//
//
//
//        @CommandHandler
//        fun handle(command: DecideDiscussionFormatCommand) {
//
//               AggregateLifecycle.apply(DiscussionFormatDecidedEvent(			discussionFormat=command.discussionFormat,
//			turnOrderRules=command.turnOrderRules))
//
//        }
//
//
//        @EventSourcingHandler
//        fun on(event: DiscussionFormatDecidedEvent){
//        // handle event
//
//        }
//
//
//
//        @CommandHandler
//        fun handle(command: DefineModeratorCommand) {
//
//               AggregateLifecycle.apply(ModeratorDefinedEvent(			participantId=command.participantId))
//
//        }
//
//
//        @EventSourcingHandler
//        fun on(event: ModeratorDefinedEvent){
//        // handle event
//
//        }
//
//
//
//        @CommandHandler
//        fun handle(command: ParticipantJoinsDiscussionCommand) {
//
//               AggregateLifecycle.apply(ParticipantJoinedEvent(			participantId=command.participantId,
//			discussionId=command.discussionId))
//
//        }
//
//
//        @EventSourcingHandler
//        fun on(event: ParticipantJoinedEvent){
//        // handle event
//            			discussionId=event.discussionId
//        }
//
//
//
//        @CommandHandler
//        fun handle(command: HumanJoinsDiscussionCommand) {
//
//               AggregateLifecycle.apply(HumanJoinedEvent(			discussionId=command.discussionId,
//			participantId=command.participantId))
//
//        }
//
//
//        @EventSourcingHandler
//        fun on(event: HumanJoinedEvent){
//        // handle event
//            			discussionId=event.discussionId
//        }
//
//
//
//        @CommandHandler
//        fun handle(command: AgentJoinsDiscussionCommand) {
//
//               AggregateLifecycle.apply(AgentJoinedEvent(			participantId=command.participantId,
//			discussionId=command.discussionId))
//
//        }
//
//
//        @EventSourcingHandler
//        fun on(event: AgentJoinedEvent){
//        // handle event
//            			discussionId=event.discussionId
//        }
//
//
//
//        @CommandHandler
//        fun handle(command: SetupDiscussionCommand) {
//
//               AggregateLifecycle.apply(DiscussionSetupEvent(			topic=command.topic,
//			discussionId=command.discussionId))
//
//        }
//
//
//        @EventSourcingHandler
//        fun on(event: DiscussionSetupEvent){
//        // handle event
//            			discussionId=event.discussionId
//        }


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


    @EventSourcingHandler
    fun on(event: TopicProvidedEvent) {
        // handle event
        discussionId = event.discussionId
    }
}
