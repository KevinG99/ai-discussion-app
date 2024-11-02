package com.versilite.discussion_table.agentjoinsdiscussion

import com.versilite.discussion_table.common.Event
import com.versilite.discussion_table.common.support.RandomData
import com.versilite.discussion_table.domain.DiscussionAggregate
import com.versilite.discussion_table.domain.commands.agentjoinsdiscussion.AgentJoinsDiscussionCommand
import com.versilite.discussion_table.events.AgentJoinedEvent
import com.versilite.discussion_table.events.DiscussionSetupEvent
import org.axonframework.modelling.command.AggregateNotFoundException
import org.axonframework.test.aggregate.AggregateTestFixture
import org.axonframework.test.aggregate.FixtureConfiguration
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.*

/**
           comment
 */
class AgentJoinsDiscussionAggregateTest {

    private lateinit var fixture: FixtureConfiguration<DiscussionAggregate>

    @BeforeEach
    fun setUp() {
        fixture = AggregateTestFixture(DiscussionAggregate::class.java)
    }

    @Test
    fun `Should successfully join discussion when valid`() {
        // GIVEN
        val events = mutableListOf<Event>()
        val discussionId = UUID.fromString("3af2a009-6545-40c4-8ec2-bdeefe979a45")
        val participantId = UUID.randomUUID()

        // Setup required preconditions
        events.add(
            RandomData.newInstance<DiscussionSetupEvent> {
                this.discussionId = discussionId
                this.topic = "Test Topic"
            }
        )

        // WHEN
        val command = AgentJoinsDiscussionCommand(
            participantId = participantId,
            discussionId = discussionId
        )

        // THEN
        val expectedEvents = mutableListOf<Event>()
        expectedEvents.add(
            AgentJoinedEvent(
                participantId = command.participantId,
                discussionId = command.discussionId
            )
        )

        fixture
            .given(events)
            .`when`(command)
            .expectSuccessfulHandlerExecution()
            .expectEvents(*expectedEvents.toTypedArray())
    }

    @Test
    fun `Should fail when discussion is not setup`() {
        // GIVEN
        val events = mutableListOf<Event>()

        // WHEN
        val command = AgentJoinsDiscussionCommand(
            participantId = UUID.randomUUID(),
            discussionId = UUID.randomUUID()
        )

        // THEN
        fixture
            .given(events)
            .`when`(command)
            .expectException(AggregateNotFoundException::class.java)
    }

    @Test
    fun `Should fail when agent tries to join twice`() {
        // GIVEN
        val events = mutableListOf<Event>()
        val discussionId = UUID.randomUUID()
        val participantId = UUID.randomUUID()

        events.add(
            RandomData.newInstance<DiscussionSetupEvent> {
                this.discussionId = discussionId
                this.topic = "Test Topic"
            }
        )

        events.add(
            AgentJoinedEvent(
                participantId = participantId,
                discussionId = discussionId
            )
        )

        // WHEN
        val command = AgentJoinsDiscussionCommand(
            participantId = participantId,
            discussionId = discussionId
        )

        // THEN
        fixture
            .given(events)
            .`when`(command)
            .expectException(IllegalArgumentException::class.java)
            .expectExceptionMessage("Agent has already joined this discussion")
    }

}
