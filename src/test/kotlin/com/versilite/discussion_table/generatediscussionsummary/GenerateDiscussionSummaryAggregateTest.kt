package com.versilite.discussion_table.generatediscussionsummary

import com.versilite.discussion_table.common.support.RandomData
import com.versilite.discussion_table.domain.DiscussionSummaryAggregate
import com.versilite.discussion_table.domain.commands.generatediscussionsummary.GenerateDiscussionSummaryCommand
import com.versilite.discussion_table.events.DiscussionSummaryGeneratedEvent
import com.versilite.discussion_table.events.DiscussionSummaryInitiatedEvent
import com.versilite.discussion_table.events.DiscussionSummaryRequestedEvent
import org.axonframework.modelling.command.AggregateNotFoundException
import org.axonframework.test.aggregate.AggregateTestFixture
import org.axonframework.test.aggregate.FixtureConfiguration
import org.axonframework.test.matchers.Matchers
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class GenerateDiscussionSummaryAggregateTest {
    private lateinit var fixture: FixtureConfiguration<DiscussionSummaryAggregate>

    @BeforeEach
    fun setUp() {
        fixture = AggregateTestFixture(DiscussionSummaryAggregate::class.java)
    }

    @Test
    fun `should successfully generate discussion summary when requested`() {
        // Given
        val command = RandomData.newInstance<GenerateDiscussionSummaryCommand>()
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
            .expectSuccessfulHandlerExecution()
            .expectEventsMatching(
                Matchers.exactSequenceOf(
                    Matchers.messageWithPayload(
                        Matchers.matches { payload: Any? ->
                            val event = payload as DiscussionSummaryGeneratedEvent
                            event.summaryId == command.summaryId
                                    && event.discussionId == command.discussionId
                                    && event.content == command.content
                                    && event.contributionIds == command.contributionIds
                            //we skip timestamp verification since it's generated in the event
                        }
                    )
                )
            )
    }

    @Test
    fun `should fail when summary was not requested`() {
        // Given
        val command = RandomData.newInstance<GenerateDiscussionSummaryCommand>()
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
            .expectExceptionMessage("No summary generation was requested")
    }

    @Test
    fun `should fail when summary is not initiated`() {
        // Given
        val command = RandomData.newInstance<GenerateDiscussionSummaryCommand>()

        // Then
        fixture
            .given()
            .`when`(command)
            .expectException(AggregateNotFoundException::class.java)
    }
}