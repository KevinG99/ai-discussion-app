package com.versilite.discussion_table.decidediscussionformat

import com.versilite.discussion_table.common.Event
import com.versilite.discussion_table.common.support.RandomData
import com.versilite.discussion_table.domain.DiscussionAggregate
import com.versilite.discussion_table.domain.commands.decidediscussionformat.DecideDiscussionFormatCommand
import com.versilite.discussion_table.events.AgentJoinedEvent
import com.versilite.discussion_table.events.DiscussionFormatDecidedEvent
import com.versilite.discussion_table.events.DiscussionSetupEvent
import com.versilite.discussion_table.events.ModeratorDefinedEvent
import org.axonframework.modelling.command.AggregateNotFoundException
import org.axonframework.test.aggregate.AggregateTestFixture
import org.axonframework.test.aggregate.FixtureConfiguration
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.*

class DecideDiscussionFormatAggregateTest {

    private lateinit var fixture: FixtureConfiguration<DiscussionAggregate>

    @BeforeEach
    fun setUp() {
        fixture = AggregateTestFixture(DiscussionAggregate::class.java)
    }

    @Test
    fun `Should successfully decide discussion format with valid inputs`() {
        // GIVEN
        val discussionId = UUID.randomUUID()
        val moderatorId = UUID.randomUUID()

        val events = listOf(
            RandomData.newInstance<DiscussionSetupEvent> {
                this.discussionId = discussionId
                this.topic = "Test Topic"
            },
            RandomData.newInstance<AgentJoinedEvent> {
                this.discussionId = discussionId
                this.participantId = moderatorId
            },
            RandomData.newInstance<ModeratorDefinedEvent> {
                this.discussionId = discussionId
                this.moderatorId = moderatorId
                this.nextContributorId = moderatorId
            }
        )

        // WHEN
        val command = RandomData.newInstance<DecideDiscussionFormatCommand> {
            this.discussionId = discussionId
            this.discussionFormat = "Round Robin"
            this.turnOrderRules = listOf("Moderator decides next contributor")
        }

        // THEN
        val expectedEvents = listOf(
            RandomData.newInstance<DiscussionFormatDecidedEvent> {
                this.discussionId = discussionId
                this.discussionFormat = "Round Robin"
                this.turnOrderRules = listOf("Moderator decides next contributor")
            }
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
        val events = emptyList<Event>()
        val discussionId = UUID.randomUUID()

        // WHEN
        val command = RandomData.newInstance<DecideDiscussionFormatCommand> {
            this.discussionId = discussionId
            this.discussionFormat = "Round Robin"
            this.turnOrderRules = listOf("Moderator decides next contributor")
        }

        // THEN
        fixture
            .given(events)
            .`when`(command)
            .expectException(AggregateNotFoundException::class.java)
    }

    @Test
    fun `Should fail when moderator is not defined`() {
        // GIVEN
        val discussionId = UUID.randomUUID()

        val events = listOf(
            RandomData.newInstance<DiscussionSetupEvent> {
                this.discussionId = discussionId
                this.topic = "Test Topic"
            }
        )

        // WHEN
        val command = RandomData.newInstance<DecideDiscussionFormatCommand> {
            this.discussionId = discussionId
            this.discussionFormat = "Round Robin"
            this.turnOrderRules = listOf("Moderator decides next contributor")
        }

        // THEN
        fixture
            .given(events)
            .`when`(command)
            .expectException(IllegalStateException::class.java)
            .expectExceptionMessage("Moderator must be defined before deciding format")
    }

    @Test
    fun `Should fail when discussion format is invalid`() {
        // GIVEN
        val discussionId = UUID.randomUUID()
        val moderatorId = UUID.randomUUID()

        val events = listOf(
            RandomData.newInstance<DiscussionSetupEvent> {
                this.discussionId = discussionId
                this.topic = "Test Topic"
            },
            RandomData.newInstance<AgentJoinedEvent> {
                this.discussionId = discussionId
                this.participantId = moderatorId
            },
            RandomData.newInstance<ModeratorDefinedEvent> {
                this.discussionId = discussionId
                this.moderatorId = moderatorId
                this.nextContributorId = moderatorId
            }
        )

        // WHEN
        val command = RandomData.newInstance<DecideDiscussionFormatCommand> {
            this.discussionId = discussionId
            this.discussionFormat = "Invalid Format"
            this.turnOrderRules = listOf("Moderator decides next contributor")
        }

        // THEN
        fixture
            .given(events)
            .`when`(command)
            .expectException(IllegalArgumentException::class.java)
            .expectExceptionMessage("Discussion format must be one of: Round Robin, Free Form, Role Playing, Structured Debate")
    }

    @Test
    fun `Should fail when turn order rules are invalid`() {
        // GIVEN
        val discussionId = UUID.randomUUID()
        val moderatorId = UUID.randomUUID()

        val events = listOf(
            RandomData.newInstance<DiscussionSetupEvent> {
                this.discussionId = discussionId
                this.topic = "Test Topic"
            },
            RandomData.newInstance<AgentJoinedEvent> {
                this.discussionId = discussionId
                this.participantId = moderatorId
            },
            RandomData.newInstance<ModeratorDefinedEvent> {
                this.discussionId = discussionId
                this.moderatorId = moderatorId
                this.nextContributorId = moderatorId
            }
        )

        // WHEN
        val command = RandomData.newInstance<DecideDiscussionFormatCommand> {
            this.discussionId = discussionId
            this.discussionFormat = "Round Robin"
            this.turnOrderRules = listOf("Invalid Rule")
        }

        // THEN
        fixture
            .given(events)
            .`when`(command)
            .expectException(IllegalArgumentException::class.java)
            .expectExceptionMessage("Turn order rules must be one of: Moderator decides next contributor")
    }
}
