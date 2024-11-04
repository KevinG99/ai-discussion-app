package com.versilite.discussion_table.domain

import com.versilite.discussion_table.domain.commands.failedtogeneratediscussionsummary.FailedToGenerateDiscussionSummaryCommand
import com.versilite.discussion_table.domain.commands.generatediscussionsummary.GenerateDiscussionSummaryCommand
import com.versilite.discussion_table.domain.commands.initiatediscussionsummary.InitiateDiscussionSummaryCommand
import com.versilite.discussion_table.domain.commands.requestdiscussionsummary.RequestDiscussionSummaryCommand
import com.versilite.discussion_table.events.DiscussionSummaryFailedToGenerateEvent
import com.versilite.discussion_table.events.DiscussionSummaryGeneratedEvent
import com.versilite.discussion_table.events.DiscussionSummaryInitiatedEvent
import com.versilite.discussion_table.events.DiscussionSummaryRequestedEvent
import org.axonframework.commandhandling.CommandHandler
import org.axonframework.eventsourcing.EventSourcingHandler
import org.axonframework.modelling.command.AggregateCreationPolicy
import org.axonframework.modelling.command.AggregateIdentifier
import org.axonframework.modelling.command.AggregateLifecycle
import org.axonframework.modelling.command.CreationPolicy
import org.axonframework.spring.stereotype.Aggregate
import java.util.*

@Aggregate
class DiscussionSummaryAggregate() {
    @AggregateIdentifier
    lateinit var summaryId: UUID
    lateinit var discussionId: UUID

    private var lastSummaryTimestamp: Long = 0
    private var isGenerating: Boolean = false
    private val summarizedContributions = mutableSetOf<UUID>()

    @CommandHandler
    fun handle(command: RequestDiscussionSummaryCommand) {
        // Validate time threshold
        require(command.timeThresholdMs > 0) { "Time threshold must be positive" }
        require(command.contributionIds.isNotEmpty()) { "Contribution set cannot be empty" }

        // Only allow one summary generation at a time
        check(!isGenerating) { "Summary generation already in progress" }

        // Check if we need a new summary based on time or unsummarized contributions
        val hasNewContributions = command.contributionIds.any { it !in summarizedContributions }
        val timeThresholdExceeded =
            System.currentTimeMillis() - lastSummaryTimestamp >= command.timeThresholdMs

        if (hasNewContributions || timeThresholdExceeded) {
            AggregateLifecycle.apply(
                DiscussionSummaryRequestedEvent(
                    summaryId = command.summaryId,
                    discussionId = command.discussionId,
                    contributionIds = command.contributionIds
                )
            )
        }
    }

    @CommandHandler
    fun handle(command: GenerateDiscussionSummaryCommand) {
        check(isGenerating) { "No summary generation was requested" }
        require(command.content.isNotBlank()) { "Summary content cannot be empty" }

        val timestamp = System.currentTimeMillis()
        AggregateLifecycle.apply(
            DiscussionSummaryGeneratedEvent(
                summaryId = command.summaryId,
                discussionId = command.discussionId,
                content = command.content,
                contributionIds = command.contributionIds,
                timestamp = timestamp
            )
        )
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    fun handle(command: InitiateDiscussionSummaryCommand) {
        check(!this::summaryId.isInitialized) { "Summary with ID ${command.summaryId} already exists" }

        AggregateLifecycle.apply(
            DiscussionSummaryInitiatedEvent(
                summaryId = command.summaryId, discussionId = command.discussionId
            )
        )
    }

    @CommandHandler
    fun handle(command: FailedToGenerateDiscussionSummaryCommand) {
        check(isGenerating) { "No summary generation was requested" }

        AggregateLifecycle.apply(
            DiscussionSummaryFailedToGenerateEvent(
                discussionId = command.discussionId,
                summaryId = command.summaryId
            )
        )
    }

    @EventSourcingHandler
    fun on(event: DiscussionSummaryFailedToGenerateEvent) {
        isGenerating = false
    }

    @EventSourcingHandler
    fun on(event: DiscussionSummaryInitiatedEvent) {
        summaryId = event.summaryId
        discussionId = event.discussionId
    }

    @EventSourcingHandler
    fun on(event: DiscussionSummaryRequestedEvent) {
        isGenerating = true
    }

    @EventSourcingHandler
    fun on(event: DiscussionSummaryGeneratedEvent) {
        lastSummaryTimestamp = event.timestamp
        isGenerating = false
        summarizedContributions.addAll(event.contributionIds)
    }
}
