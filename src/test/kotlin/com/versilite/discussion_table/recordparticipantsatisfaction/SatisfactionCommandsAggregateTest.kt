package com.versilite.discussion_table.recordparticipantsatisfaction

import com.versilite.discussion_table.domain.DiscussionAggregate
import com.versilite.discussion_table.domain.commands.recordparticipantsatisfaction.RecordParticipantSatisfactionCommand
import com.versilite.discussion_table.events.AgentJoinedEvent
import com.versilite.discussion_table.events.DiscussionSetupEvent
import com.versilite.discussion_table.events.ParticipantSatisfactionRecordedEvent
import org.axonframework.test.aggregate.AggregateTestFixture
import org.axonframework.test.aggregate.FixtureConfiguration
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.*

class RecordSatisfactionCommandsAggregateTest {
    private lateinit var fixture: FixtureConfiguration<DiscussionAggregate>

    @BeforeEach
    fun setUp() {
        fixture = AggregateTestFixture(DiscussionAggregate::class.java)
    }

    @Test
    fun `should record participant satisfaction for valid participant`() {
        // Given
        val discussionId = UUID.randomUUID()
        val participantId = UUID.randomUUID()
        val isSatisfied = true
        val reason = "The contribution was insightful"

        val setupEvents =
            listOf(
            DiscussionSetupEvent(discussionId = discussionId, topic = "Test Topic"),
                AgentJoinedEvent(discussionId = discussionId, participantId = participantId)
            )

        // When
        val command =
            RecordParticipantSatisfactionCommand(
            discussionId = discussionId,
            participantId = participantId,
            isSatisfied = isSatisfied,
                reason = reason
            )

        // Then
        fixture
            .given(setupEvents)
            .`when`(command)
            .expectSuccessfulHandlerExecution()
            .expectEvents(
                ParticipantSatisfactionRecordedEvent(
                    discussionId = discussionId,
                    participantId = participantId,
                    isSatisfied = isSatisfied,
                    reason = reason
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
            RecordParticipantSatisfactionCommand(
            discussionId = discussionId,
            participantId = nonParticipantId,
            isSatisfied = true,
                reason = "Some reason"
            )

        // Then
        fixture
            .given(setupEvents)
            .`when`(command)
            .expectException(IllegalArgumentException::class.java)
            .expectExceptionMessage("Only participants can update their satisfaction state")
    }
}
