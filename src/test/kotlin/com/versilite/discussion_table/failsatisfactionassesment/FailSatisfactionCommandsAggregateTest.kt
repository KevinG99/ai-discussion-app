package com.versilite.discussion_table.failsatisfactionassesment

import com.versilite.discussion_table.domain.DiscussionAggregate
import com.versilite.discussion_table.domain.commands.failsatisfactionassesment.FailSatisfactionAssesmentCommand
import com.versilite.discussion_table.events.AgentJoinedEvent
import com.versilite.discussion_table.events.DiscussionSetupEvent
import com.versilite.discussion_table.events.SatisfactionAssessmentFailedEvent
import org.axonframework.test.aggregate.AggregateTestFixture
import org.axonframework.test.aggregate.FixtureConfiguration
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.*

class FailSatisfactionCommandsAggregateTest {
    private lateinit var fixture: FixtureConfiguration<DiscussionAggregate>

    @BeforeEach
    fun setUp() {
        fixture = AggregateTestFixture(DiscussionAggregate::class.java)
    }

    @Test
    fun `should record failure to assess satisfaction for valid participant`() {
        // Given
        val discussionId = UUID.randomUUID()
        val participantId = UUID.randomUUID()

        val setupEvents =
            listOf(
            DiscussionSetupEvent(discussionId = discussionId, topic = "Test Topic"),
                AgentJoinedEvent(discussionId = discussionId, participantId = participantId)
            )

        // When
        val command =
            FailSatisfactionAssesmentCommand(
            discussionId = discussionId,
            participantId = participantId,
                errorMessage = "The contribution was insightful"
            )

        // Then
        fixture
            .given(setupEvents)
            .`when`(command)
            .expectSuccessfulHandlerExecution()
            .expectEvents(
                SatisfactionAssessmentFailedEvent(
                    discussionId = discussionId,
                    participantId = participantId,
                    errorMessage = "The contribution was insightful"
                )
            )
    }

    @Test
    fun `should fail to record satisfaction for non-participant`() {
        // Given
        val discussionId = UUID.randomUUID()
        val nonParticipantId = UUID.randomUUID()

        val setupEvents =
            listOf(DiscussionSetupEvent(discussionId = discussionId, topic = "Test Topic"))

        // When
        val command =
            FailSatisfactionAssesmentCommand(
            discussionId = discussionId,
            participantId = nonParticipantId,
                errorMessage = "The contribution was insightful"
            )

        // Then
        fixture
            .given(setupEvents)
            .`when`(command)
            .expectException(IllegalArgumentException::class.java)
            .expectExceptionMessage("Only participants can update their satisfaction state")
    }
}
