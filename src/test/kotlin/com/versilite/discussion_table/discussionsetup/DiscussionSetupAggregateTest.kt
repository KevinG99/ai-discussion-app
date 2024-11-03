package com.versilite.discussion_table.discussionsetup

import com.versilite.discussion_table.common.Event
import com.versilite.discussion_table.common.support.RandomData
import com.versilite.discussion_table.domain.DiscussionAggregate
import com.versilite.discussion_table.domain.commands.discussionsetup.SetupDiscussionCommand
import com.versilite.discussion_table.events.DiscussionSetupEvent
import com.versilite.discussion_table.events.TopicProvidedEvent
import org.axonframework.test.aggregate.AggregateTestFixture
import org.axonframework.test.aggregate.FixtureConfiguration
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.*

class DiscussionSetupAggregateTest {

    private lateinit var fixture: FixtureConfiguration<DiscussionAggregate>

    @BeforeEach
    fun setUp() {
        fixture = AggregateTestFixture(DiscussionAggregate::class.java)
    }

    @Test
    fun `Should successfully setup discussion with valid topic`() {
        // GIVEN
        val events = mutableListOf<Event>()
        val discussionId = UUID.randomUUID()
        val topic = "Valid discussion topic"

        events.add(
            RandomData.newInstance<TopicProvidedEvent> {
                this.discussionId = discussionId
                this.topic = topic
            })

        // WHEN
        val command =
            RandomData.newInstance<SetupDiscussionCommand> {
                this.discussionId = discussionId
                this.topic = topic
        }

        // THEN
        val expectedEvents = mutableListOf<Event>()
        expectedEvents.add(
            RandomData.newInstance<DiscussionSetupEvent> {
                this.discussionId = command.discussionId
                this.topic = command.topic
            })

        fixture
            .given(events)
            .`when`(command)
            .expectSuccessfulHandlerExecution()
            .expectEvents(*expectedEvents.toTypedArray())
    }

    @Test
    fun `Should fail when discussion is already setup`() {
        // GIVEN
        val events = mutableListOf<Event>()
        val discussionId = UUID.randomUUID()
        val topic = "Already setup topic"

        events.add(
            RandomData.newInstance<TopicProvidedEvent> {
                this.discussionId = discussionId
                this.topic = topic
            })
        events.add(
            RandomData.newInstance<DiscussionSetupEvent> {
                this.discussionId = discussionId
                this.topic = topic
            })

        // WHEN
        val command =
            RandomData.newInstance<SetupDiscussionCommand> {
                this.discussionId = discussionId
                this.topic = topic
        }

        // THEN
        fixture
            .given(events)
            .`when`(command)
            .expectException(IllegalArgumentException::class.java)
            .expectExceptionMessage("Discussion is already setup")
    }
}
