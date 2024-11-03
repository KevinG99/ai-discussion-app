package com.versilite.discussion_table.providetopic

import com.versilite.discussion_table.common.Event
import com.versilite.discussion_table.common.support.RandomData
import com.versilite.discussion_table.domain.DiscussionAggregate
import com.versilite.discussion_table.domain.commands.providetopic.ProvideTopicCommand
import com.versilite.discussion_table.events.TopicProvidedEvent
import org.axonframework.test.aggregate.AggregateTestFixture
import org.axonframework.test.aggregate.FixtureConfiguration
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.*

class ProvideTopicAggregateTest {

    private lateinit var fixture: FixtureConfiguration<DiscussionAggregate>

    @BeforeEach
    fun setUp() {
        fixture = AggregateTestFixture(DiscussionAggregate::class.java)
    }

    @Test
    fun `Should successfully create discussion with valid topic`() {
        // GIVEN
        val events = mutableListOf<Event>()

        // WHEN
        val command =
            RandomData.newInstance<ProvideTopicCommand> {
                this.discussionId = UUID.randomUUID()
                this.topic = "Valid discussion topic"
        }

        // THEN
        val expectedEvents = mutableListOf<Event>()
        expectedEvents.add(
            RandomData.newInstance<TopicProvidedEvent> {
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
    fun `Should sanitize topic with extra whitespace`() {
        // GIVEN
        val events = mutableListOf<Event>()

        // WHEN
        val command =
            RandomData.newInstance<ProvideTopicCommand> {
                this.discussionId = UUID.randomUUID()
                this.topic = "  Topic   with   extra   spaces  "
        }

        // THEN
        val expectedEvents = mutableListOf<Event>()
        expectedEvents.add(
            RandomData.newInstance<TopicProvidedEvent> {
                this.discussionId = command.discussionId
                this.topic = "Topic with extra spaces"
            })

        fixture
            .given(events)
            .`when`(command)
            .expectSuccessfulHandlerExecution()
            .expectEvents(*expectedEvents.toTypedArray())
    }

    @Test
    fun `Should fail when topic is blank`() {
        // GIVEN
        val events = mutableListOf<Event>()

        // WHEN
        val command =
            RandomData.newInstance<ProvideTopicCommand> {
                this.discussionId = UUID.randomUUID()
                this.topic = "   "
        }

        // THEN
        fixture
            .given(events)
            .`when`(command)
            .expectException(IllegalArgumentException::class.java)
            .expectExceptionMessage("Topic cannot be empty")
    }

    @Test
    fun `Should fail when topic is too short`() {
        // GIVEN
        val events = mutableListOf<Event>()

        // WHEN
        val command =
            RandomData.newInstance<ProvideTopicCommand> {
                this.discussionId = UUID.randomUUID()
                this.topic = "ab"
        }

        // THEN
        fixture
            .given(events)
            .`when`(command)
            .expectException(IllegalArgumentException::class.java)
            .expectExceptionMessage("Topic must be between 3 and 500 characters")
    }

    @Test
    fun `Should fail when topic is too long`() {
        // GIVEN
        val events = mutableListOf<Event>()

        // WHEN
        val command =
            RandomData.newInstance<ProvideTopicCommand> {
                this.discussionId = UUID.randomUUID()
                this.topic = "a".repeat(501)
        }

        // THEN
        fixture
            .given(events)
            .`when`(command)
            .expectException(IllegalArgumentException::class.java)
            .expectExceptionMessage("Topic must be between 3 and 500 characters")
    }

    @Test
    fun `Should handle topic with maximum allowed length`() {
        // GIVEN
        val events = mutableListOf<Event>()

        // WHEN
        val command =
            RandomData.newInstance<ProvideTopicCommand> {
                this.discussionId = UUID.randomUUID()
                this.topic = "a".repeat(500)
        }

        // THEN
        val expectedEvents = mutableListOf<Event>()
        expectedEvents.add(
            RandomData.newInstance<TopicProvidedEvent> {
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
    fun `Should handle topic with minimum allowed length`() {
        // GIVEN
        val events = mutableListOf<Event>()

        // WHEN
        val command =
            RandomData.newInstance<ProvideTopicCommand> {
                this.discussionId = UUID.randomUUID()
                this.topic = "abc"
        }

        // THEN
        val expectedEvents = mutableListOf<Event>()
        expectedEvents.add(
            RandomData.newInstance<TopicProvidedEvent> {
                this.discussionId = command.discussionId
                this.topic = command.topic
            })

        fixture
            .given(events)
            .`when`(command)
            .expectSuccessfulHandlerExecution()
            .expectEvents(*expectedEvents.toTypedArray())
    }
}
