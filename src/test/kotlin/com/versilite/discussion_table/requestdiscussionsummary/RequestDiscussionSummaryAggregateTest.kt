package com.versilite.discussion_table.requestdiscussionsummary

import com.versilite.discussion_table.common.support.RandomData
import com.versilite.discussion_table.domain.DiscussionSummaryAggregate
import com.versilite.discussion_table.domain.commands.requestdiscussionsummary.RequestDiscussionSummaryCommand
import com.versilite.discussion_table.events.DiscussionSummaryGeneratedEvent
import com.versilite.discussion_table.events.DiscussionSummaryInitiatedEvent
import com.versilite.discussion_table.events.DiscussionSummaryRequestedEvent
import org.axonframework.test.aggregate.AggregateTestFixture
import org.axonframework.test.aggregate.FixtureConfiguration
import org.axonframework.test.matchers.Matchers
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.*

class RequestDiscussionSummaryAggregateTest {
    private lateinit var fixture: FixtureConfiguration<DiscussionSummaryAggregate>

    @BeforeEach
    fun setUp() {
        fixture = AggregateTestFixture(DiscussionSummaryAggregate::class.java)
    }

    @Test
    fun `should successfully request summary when no previous summary exists`() {
        // Given
        val command = RandomData.newInstance<RequestDiscussionSummaryCommand> {
            this.timeThresholdMs = 1000
        }
        val events = listOf(
            RandomData.newInstance<DiscussionSummaryInitiatedEvent> {
                this.summaryId = command.summaryId
                this.discussionId = command.discussionId
            }
        )

        // Then
        fixture
            .given(events)
            .`when`(command)
            .expectSuccessfulHandlerExecution()
            .expectEventsMatching(
                Matchers.exactSequenceOf(
                    Matchers.messageWithPayload(
                        Matchers.matches { payload: Any? ->
                            val event = payload as DiscussionSummaryRequestedEvent
                            event.summaryId == command.summaryId &&
                                    event.discussionId == command.discussionId &&
                                    event.contributionIds == command.contributionIds
                        }
                    )
                )
            )
    }

    @Test
    fun `should request new summary when there are new contributions`() {
        // Given
        val command = RandomData.newInstance<RequestDiscussionSummaryCommand> {
            this.timeThresholdMs = 1000
        }
        val previousContributions = listOf(UUID.randomUUID())
        val events = listOf(
            RandomData.newInstance<DiscussionSummaryInitiatedEvent> {
                this.summaryId = command.summaryId
                this.discussionId = command.discussionId
            },
            RandomData.newInstance<DiscussionSummaryGeneratedEvent> {
                this.summaryId = command.summaryId
                this.discussionId = command.discussionId
                this.contributionIds = previousContributions
                this.content = "Previous summary"
                this.timestamp = System.currentTimeMillis()
            }
        )

        // Then
        fixture
            .given(events)
            .`when`(command)
            .expectSuccessfulHandlerExecution()
            .expectEventsMatching(
                Matchers.exactSequenceOf(
                    Matchers.messageWithPayload(
                        Matchers.matches { payload: Any? ->
                            val event = payload as DiscussionSummaryRequestedEvent
                            event.summaryId == command.summaryId &&
                                    event.discussionId == command.discussionId &&
                                    event.contributionIds == command.contributionIds
                        }
                    )
                )
            )
    }

    @Test
    fun `should fail when time threshold is negative`() {
        // Given
        val command = RandomData.newInstance<RequestDiscussionSummaryCommand> {
            this.timeThresholdMs = -1000
        }
        val events = listOf(
            RandomData.newInstance<DiscussionSummaryInitiatedEvent> {
                this.summaryId = command.summaryId
                this.discussionId = command.discussionId
            }
        )

        // Then
        fixture
            .given(events)
            .`when`(command)
            .expectException(IllegalArgumentException::class.java)
            .expectExceptionMessage("Time threshold must be positive")
    }

    @Test
    fun `should fail when contribution set is empty`() {
        // Given
        val command = RandomData.newInstance<RequestDiscussionSummaryCommand> {
            this.contributionIds = emptyList()
            this.timeThresholdMs = 1000
        }
        val events = listOf(
            RandomData.newInstance<DiscussionSummaryInitiatedEvent> {
                this.summaryId = command.summaryId
                this.discussionId = command.discussionId
            }
        )

        // Then
        fixture
            .given(events)
            .`when`(command)
            .expectException(IllegalArgumentException::class.java)
            .expectExceptionMessage("Contribution set cannot be empty")
    }

    @Test
    fun `should fail when summary generation is already in progress`() {
        // Given
        val command = RandomData.newInstance<RequestDiscussionSummaryCommand> {
            this.timeThresholdMs = 1000
        }
        val events = listOf(
            RandomData.newInstance<DiscussionSummaryInitiatedEvent> {
                this.summaryId = command.summaryId
                this.discussionId = command.discussionId
            },
            RandomData.newInstance<DiscussionSummaryRequestedEvent> {
                this.summaryId = command.summaryId
                this.discussionId = command.discussionId
                this.contributionIds = command.contributionIds
            }
        )

        // Then
        fixture
            .given(events)
            .`when`(command)
            .expectException(IllegalStateException::class.java)
            .expectExceptionMessage("Summary generation already in progress")
    }
}