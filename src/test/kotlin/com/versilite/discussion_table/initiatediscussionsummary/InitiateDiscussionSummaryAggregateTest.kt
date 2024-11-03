package com.versilite.discussion_table.initiatediscussionsummary

import com.versilite.discussion_table.common.Event
import com.versilite.discussion_table.common.support.RandomData
import com.versilite.discussion_table.domain.DiscussionSummaryAggregate
import com.versilite.discussion_table.domain.commands.initiatediscussionsummary.InitiateDiscussionSummaryCommand
import com.versilite.discussion_table.events.DiscussionSummaryInitiatedEvent
import org.axonframework.test.aggregate.AggregateTestFixture
import org.axonframework.test.aggregate.FixtureConfiguration
import org.axonframework.test.matchers.Matchers
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class InitiateDiscussionSummaryAggregateTest {
    private lateinit var fixture: FixtureConfiguration<DiscussionSummaryAggregate>

    @BeforeEach
    fun setUp() {
        fixture = AggregateTestFixture(DiscussionSummaryAggregate::class.java)
    }

    @Test
    fun `should successfully initiate discussion summary`() {
        // Given
        val events = mutableListOf<Event>()

        // When
        val command = RandomData.newInstance<InitiateDiscussionSummaryCommand>()

        // Then
        val expectedEvents = mutableListOf<DiscussionSummaryInitiatedEvent>()
        expectedEvents.add(
            DiscussionSummaryInitiatedEvent(
                summaryId = command.summaryId,
                discussionId = command.discussionId
            )
        )

        fixture
            .given(events)
            .`when`(command)
            .expectSuccessfulHandlerExecution()
            .expectEventsMatching(
                Matchers.exactSequenceOf(
                    Matchers.messageWithPayload(
                        Matchers.matches { payload: Any? ->
                            val event = payload as DiscussionSummaryInitiatedEvent
                            event.summaryId == command.summaryId
                                    && event.discussionId == command.discussionId
                        }
                    )))
    }

    @Test
    fun `should not allow initiating summary with existing summaryId`() {
        // Given
        val command = RandomData.newInstance<InitiateDiscussionSummaryCommand>()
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
            .expectException(IllegalStateException::class.java)
            .expectExceptionMessage("Summary with ID ${command.summaryId} already exists")
    }
}

