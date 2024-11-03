package com.versilite.discussion_table.definemoderator

import com.versilite.discussion_table.domain.DiscussionAggregate
import com.versilite.discussion_table.domain.commands.definemoderator.DefineModeratorCommand
import com.versilite.discussion_table.events.AgentJoinedEvent
import com.versilite.discussion_table.events.DiscussionSetupEvent
import com.versilite.discussion_table.events.ModeratorDefinedEvent
import org.axonframework.test.aggregate.AggregateTestFixture
import org.axonframework.test.aggregate.FixtureConfiguration
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.*

class DefineModeratorAggregateTest {
    private lateinit var fixture: FixtureConfiguration<DiscussionAggregate>

    @BeforeEach
    fun setUp() {
        fixture = AggregateTestFixture(DiscussionAggregate::class.java)
    }

    @Test
    fun `should define moderator when participant is selected`() {
        // Given
        val discussionId = UUID.randomUUID()
        val participantId = UUID.randomUUID()

        val setupEvents = listOf(
            DiscussionSetupEvent(
                discussionId = discussionId,
                topic = "Test Topic"
            ),
            AgentJoinedEvent(
                discussionId = discussionId,
                participantId = participantId
            )
        )

        // When
        val command = DefineModeratorCommand(
            discussionId = discussionId,
            moderatorId = participantId
        )

        // Then
        fixture.given(setupEvents)
            .`when`(command)
            .expectSuccessfulHandlerExecution()
            .expectEvents(
                ModeratorDefinedEvent(
                    discussionId = discussionId,
                    moderatorId = participantId,
                    nextContributorId = participantId
                )
            )
    }

    @Test
    fun `should allow changing moderator`() {
        // Given
        val discussionId = UUID.randomUUID()
        val firstModeratorId = UUID.randomUUID()
        val newModeratorId = UUID.randomUUID()

        val previousEvents = listOf(
            DiscussionSetupEvent(
                discussionId = discussionId,
                topic = "Test Topic"
            ),
            AgentJoinedEvent(
                discussionId = discussionId,
                participantId = firstModeratorId
            ),
            AgentJoinedEvent(
                discussionId = discussionId,
                participantId = newModeratorId
            ),
            ModeratorDefinedEvent(
                discussionId = discussionId,
                moderatorId = firstModeratorId,
                nextContributorId = firstModeratorId
            )
        )

        // When
        val command = DefineModeratorCommand(
            discussionId = discussionId,
            moderatorId = newModeratorId
        )

        // Then
        fixture.given(previousEvents)
            .`when`(command)
            .expectSuccessfulHandlerExecution()
            .expectEvents(
                ModeratorDefinedEvent(
                    discussionId = discussionId,
                    moderatorId = newModeratorId,
                    nextContributorId = newModeratorId
                )
            )
    }
} 