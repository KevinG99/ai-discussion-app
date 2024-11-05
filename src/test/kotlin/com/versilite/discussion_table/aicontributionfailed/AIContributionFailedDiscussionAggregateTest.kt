package com.versilite.discussion_table.aicontributionfailed

import com.versilite.discussion_table.domain.DiscussionAggregate
import com.versilite.discussion_table.domain.commands.aicontributionfailed.AiContributionFailedCommand
import com.versilite.discussion_table.events.AgentJoinedEvent
import com.versilite.discussion_table.events.AiContributionFailedEvent
import com.versilite.discussion_table.events.DiscussionSetupEvent
import org.axonframework.modelling.command.AggregateNotFoundException
import org.axonframework.test.aggregate.AggregateTestFixture
import org.axonframework.test.aggregate.FixtureConfiguration
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.*

/** comment */
class AIContributionFailedDiscussionAggregateTest {

    private lateinit var fixture: FixtureConfiguration<DiscussionAggregate>

    @BeforeEach
    fun setUp() {
        fixture = AggregateTestFixture(DiscussionAggregate::class.java)
    }

    @Test
    fun `Should successfully record AI contribution failure for valid participant`() {
        // Given
        val discussionId = UUID.randomUUID()
        val participantId = UUID.randomUUID()
        val errorMessage = "Failed to generate response from LLM"

        val events =
            listOf(
            DiscussionSetupEvent(discussionId = discussionId, topic = "Test Topic"),
                AgentJoinedEvent(discussionId = discussionId, participantId = participantId)
            )

        // When
        val command =
            AiContributionFailedCommand(
            discussionId = discussionId,
            participantId = participantId,
            errorMessage = errorMessage,
                isFirstRound = true
            )

        // Then
        fixture
            .given(events)
            .`when`(command)
            .expectSuccessfulHandlerExecution()
            .expectEvents(
                AiContributionFailedEvent(
                    discussionId = discussionId,
                    participantId = participantId,
                    errorMessage = errorMessage,
                    isFirstRound = true
                )
            )
    }

    @Test
    fun `Should fail when discussion does not exist`() {
        // Given
        val command =
            AiContributionFailedCommand(
            discussionId = UUID.randomUUID(),
            participantId = UUID.randomUUID(),
            errorMessage = "Test error",
                isFirstRound = true
            )

        // Then
        fixture.given().`when`(command).expectException(AggregateNotFoundException::class.java)
    }

    @Test
    fun `Should fail when participant is not in discussion`() {
        // Given
        val discussionId = UUID.randomUUID()
        val events = listOf(DiscussionSetupEvent(discussionId = discussionId, topic = "Test Topic"))

        // When
        val command =
            AiContributionFailedCommand(
            discussionId = discussionId,
            participantId = UUID.randomUUID(), // Unknown participant
            errorMessage = "Test error",
                isFirstRound = true
            )

        // Then
        fixture
            .given(events)
            .`when`(command)
            .expectException(IllegalArgumentException::class.java)
            .expectExceptionMessage("Participant not found in discussion")
    }

    @Test
    fun `Should record failure for both first round and subsequent rounds`() {
        // Given
        val discussionId = UUID.randomUUID()
        val participantId = UUID.randomUUID()
        val errorMessage = "LLM service unavailable"

        val events =
            listOf(
            DiscussionSetupEvent(discussionId = discussionId, topic = "Test Topic"),
                AgentJoinedEvent(discussionId = discussionId, participantId = participantId)
            )

        // Test first round failure
        val firstRoundCommand =
            AiContributionFailedCommand(
            discussionId = discussionId,
            participantId = participantId,
            errorMessage = errorMessage,
                isFirstRound = true
            )

        fixture
            .given(events)
            .`when`(firstRoundCommand)
            .expectSuccessfulHandlerExecution()
            .expectEvents(
                AiContributionFailedEvent(
                    discussionId = discussionId,
                    participantId = participantId,
                    errorMessage = errorMessage,
                    isFirstRound = true
                )
            )

        // Test subsequent round failure
        val subsequentRoundCommand =
            AiContributionFailedCommand(
            discussionId = discussionId,
            participantId = participantId,
            errorMessage = errorMessage,
                isFirstRound = false
            )

        fixture
            .given(events)
            .`when`(subsequentRoundCommand)
            .expectSuccessfulHandlerExecution()
            .expectEvents(
                AiContributionFailedEvent(
                    discussionId = discussionId,
                    participantId = participantId,
                    errorMessage = errorMessage,
                    isFirstRound = false
                )
            )
    }

    @Test
    fun `Should preserve error message in event`() {
        // Given
        val discussionId = UUID.randomUUID()
        val participantId = UUID.randomUUID()
        val detailedError =
            """
            Multiple errors occurred:
            1. Rate limit exceeded
            2. Token limit reached
            3. Invalid response format
        """
                .trimIndent()

        val events =
            listOf(
            DiscussionSetupEvent(discussionId = discussionId, topic = "Test Topic"),
                AgentJoinedEvent(discussionId = discussionId, participantId = participantId)
            )

        // When
        val command =
            AiContributionFailedCommand(
            discussionId = discussionId,
            participantId = participantId,
            errorMessage = detailedError,
                isFirstRound = true
            )

        // Then
        fixture
            .given(events)
            .`when`(command)
            .expectSuccessfulHandlerExecution()
            .expectEvents(
                AiContributionFailedEvent(
                    discussionId = discussionId,
                    participantId = participantId,
                    errorMessage = detailedError,
                    isFirstRound = true
                )
            )
    }
}
