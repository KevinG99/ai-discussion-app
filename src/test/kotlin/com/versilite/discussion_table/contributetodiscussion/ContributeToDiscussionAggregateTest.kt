package com.versilite.discussion_table.contributetodiscussion

import com.versilite.discussion_table.domain.DiscussionAggregate
import com.versilite.discussion_table.domain.commands.contributetodiscussion.ContributeToDiscussionCommand
import com.versilite.discussion_table.events.ContributionMadeEvent
import com.versilite.discussion_table.events.DiscussionSetupEvent
import com.versilite.discussion_table.events.HumanJoinedEvent
import org.axonframework.modelling.command.AggregateNotFoundException
import org.axonframework.test.aggregate.AggregateTestFixture
import org.axonframework.test.aggregate.FixtureConfiguration
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.*

class ContributeToDiscussionAggregateTest {
    private lateinit var fixture: FixtureConfiguration<DiscussionAggregate>

    @BeforeEach
    fun setUp() {
        fixture = AggregateTestFixture(DiscussionAggregate::class.java)
    }

    @Test
    fun `should allow first contribution from participant`() {
        // Given
        val discussionId = UUID.randomUUID()
        val participantId = UUID.randomUUID()

        fixture.given(
            DiscussionSetupEvent(discussionId = discussionId, topic = "Test Topic"),
            HumanJoinedEvent(discussionId = discussionId, participantId = participantId)
        )
            .`when`(
                ContributeToDiscussionCommand(
                    discussionId = discussionId,
                    participantId = participantId,
                    contribution = "First contribution"
                )
            )
            .expectSuccessfulHandlerExecution()
            .expectEvents(
                ContributionMadeEvent(
                    discussionId = discussionId,
                    participantId = participantId,
                    contribution = "First contribution",
                    isFirstRound = true
                )
            )
    }

    @Test
    fun `should fail when discussion is not setup`() {
        val command = ContributeToDiscussionCommand(
            discussionId = UUID.randomUUID(),
            participantId = UUID.randomUUID(),
            contribution = "Test contribution"
        )

        fixture.givenNoPriorActivity()
            .`when`(command)
            .expectException(AggregateNotFoundException::class.java)
    }

    @Test
    fun `should fail when participant is not in discussion`() {
        val discussionId = UUID.randomUUID()

        fixture.given(
            DiscussionSetupEvent(discussionId = discussionId, topic = "Test Topic")
        )
            .`when`(
                ContributeToDiscussionCommand(
                    discussionId = discussionId,
                    participantId = UUID.randomUUID(),
                    contribution = "Test contribution"
                )
            )
            .expectException(IllegalArgumentException::class.java)
            .expectExceptionMessage("Only participants can contribute")
    }

    @Test
    fun `should fail subsequent contribution before first round complete`() {
        val discussionId = UUID.randomUUID()
        val participantId = UUID.randomUUID()

        fixture.given(
            DiscussionSetupEvent(discussionId = discussionId, topic = "Test Topic"),
            HumanJoinedEvent(discussionId = discussionId, participantId = participantId),
            ContributionMadeEvent(
                discussionId = discussionId,
                participantId = participantId,
                contribution = "First contribution",
                isFirstRound = true
            )
        )
            .`when`(
                ContributeToDiscussionCommand(
                    discussionId = discussionId,
                    participantId = participantId,
                    contribution = "Second contribution"
                )
            )
            .expectException(IllegalStateException::class.java)
            .expectExceptionMessage("Cannot make subsequent contributions until first round is complete")
    }
} 