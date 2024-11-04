package com.versilite.discussion_table.failedtogeneratediscussionsummary

import com.versilite.discussion_table.common.support.RandomData
import com.versilite.discussion_table.domain.DiscussionSummaryAggregate
import com.versilite.discussion_table.domain.commands.failedtogeneratediscussionsummary.FailedToGenerateDiscussionSummaryCommand
import com.versilite.discussion_table.domain.commands.generatediscussionsummary.GenerateDiscussionSummaryCommand
import com.versilite.discussion_table.events.DiscussionSummaryFailedToGenerateEvent
import com.versilite.discussion_table.events.DiscussionSummaryInitiatedEvent
import com.versilite.discussion_table.events.DiscussionSummaryRequestedEvent
import org.axonframework.modelling.command.AggregateNotFoundException
import org.axonframework.test.aggregate.AggregateTestFixture
import org.axonframework.test.aggregate.FixtureConfiguration
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class FailedToGenerateDiscussionSummaryAggregateTest {
    private lateinit var fixture: FixtureConfiguration<DiscussionSummaryAggregate>

    @BeforeEach
    fun setUp() {
        fixture = AggregateTestFixture(DiscussionSummaryAggregate::class.java)
    }

    @Test
    fun `should successfully generate event DiscussionSummaryFailedToGenerate`() {
        // Given
        val command = RandomData.newInstance<FailedToGenerateDiscussionSummaryCommand>()
        val events =
            listOf(
                RandomData.newInstance<DiscussionSummaryInitiatedEvent> {
                    this.summaryId = command.summaryId
                    this.discussionId = command.discussionId
                },
                RandomData.newInstance<DiscussionSummaryRequestedEvent> {
                    this.summaryId = command.summaryId
                    this.discussionId = command.discussionId
                })

        // Then
        fixture
            .given(events)
            .`when`(command)
            .expectSuccessfulHandlerExecution()
            .expectEvents(
                RandomData.newInstance<DiscussionSummaryFailedToGenerateEvent> {
                    this.summaryId = command.summaryId
                    this.discussionId = command.discussionId
                }
            )
    }

    @Test
    fun `should fail when summary was not requested`() {
        // Given
        val command = RandomData.newInstance<FailedToGenerateDiscussionSummaryCommand>()
        val events =
            listOf(
                RandomData.newInstance<DiscussionSummaryInitiatedEvent> {
                    this.summaryId = command.summaryId
                    this.discussionId = command.discussionId
                })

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
        fixture.given().`when`(command).expectException(AggregateNotFoundException::class.java)
    }
}
