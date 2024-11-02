package com.versilite.discussion_table.humanjoinsdiscussion

import com.versilite.discussion_table.common.Event
import com.versilite.discussion_table.domain.DiscussionAggregate
import com.versilite.discussion_table.domain.commands.humanjoinsdiscussion.HumanJoinsDiscussionCommand
import com.versilite.discussion_table.events.DiscussionSetupEvent
import com.versilite.discussion_table.events.HumanJoinedEvent
import org.axonframework.modelling.command.AggregateNotFoundException
import org.axonframework.test.aggregate.AggregateTestFixture
import org.axonframework.test.aggregate.FixtureConfiguration
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.*

class HumanJoinsDiscussionAggregateTest {
    private lateinit var fixture: FixtureConfiguration<DiscussionAggregate>

    @BeforeEach
    fun setUp() {
        fixture = AggregateTestFixture(DiscussionAggregate::class.java)
    }

    @Test
    fun `Should successfully join discussion when valid`() {
        // GIVEN
        val events = mutableListOf<Event>()
        val discussionId = UUID.randomUUID()
        val participantId = UUID.randomUUID()
        val topic = "Test Topic"

        events.add(
            DiscussionSetupEvent(
                discussionId = discussionId,
                topic = topic
            )
        )

        // WHEN
        val command = HumanJoinsDiscussionCommand(
            participantId = participantId,
            discussionId = discussionId
        )

        // THEN
        fixture
            .given(events)
            .`when`(command)
            .expectSuccessfulHandlerExecution()
            .expectEvents(
                HumanJoinedEvent(
                    participantId = command.participantId,
                    discussionId = command.discussionId
                )
            )
    }

    @Test
    fun `Should fail when discussion is not setup`() {
        val command = HumanJoinsDiscussionCommand(
            participantId = UUID.randomUUID(),
            discussionId = UUID.randomUUID()
        )

        fixture
            .given()
            .`when`(command)
            .expectException(AggregateNotFoundException::class.java)
    }

    @Test
    fun `Should fail when human tries to join twice`() {
        // GIVEN
        val events = mutableListOf<Event>()
        val discussionId = UUID.randomUUID()
        val participantId = UUID.randomUUID()
        val topic = "Test Topic"

        events.add(
            DiscussionSetupEvent(
                discussionId = discussionId,
                topic = topic
            )
        )
        events.add(
            HumanJoinedEvent(
                participantId = participantId,
                discussionId = discussionId
            )
        )

        // WHEN
        val command = HumanJoinsDiscussionCommand(
            participantId = participantId,
            discussionId = discussionId
        )

        // THEN
        fixture
            .given(events)
            .`when`(command)
            .expectException(IllegalArgumentException::class.java)
            .expectExceptionMessage("Human has already joined this discussion")
    }
}
