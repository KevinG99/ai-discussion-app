package com.versilite.discussion_table.checkconsensous

import com.versilite.discussion_table.common.Event
import com.versilite.discussion_table.common.support.RandomData
import com.versilite.discussion_table.domain.DiscussionAggregate
import com.versilite.discussion_table.domain.commands.checkconsensous.CheckConsensusCommand
import com.versilite.discussion_table.events.ConsensusReachedEvent
import com.versilite.discussion_table.events.DiscussionSetupEvent
import com.versilite.discussion_table.events.HumanJoinedEvent
import com.versilite.discussion_table.events.ParticipantSatisfactionRecordedEvent
import org.axonframework.test.aggregate.AggregateTestFixture
import org.axonframework.test.aggregate.FixtureConfiguration
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.*

class CheckConsensusAggregateTest {

    private lateinit var fixture: FixtureConfiguration<DiscussionAggregate>

    @BeforeEach
    fun setUp() {
        fixture = AggregateTestFixture(DiscussionAggregate::class.java)
    }

    @Test
    fun `Should reach consensus when all participants are satisfied`() {
        // GIVEN
        val events = mutableListOf<Event>()
        val discussionId = UUID.randomUUID()
        val participantId1 = UUID.randomUUID()
        val participantId2 = UUID.randomUUID()
        val topic = "Valid discussion topic"

        events.add(
            RandomData.newInstance<DiscussionSetupEvent> {
                this.discussionId = discussionId
                this.topic = topic
            }
        )
        events.add(
            RandomData.newInstance<HumanJoinedEvent> {
                this.participantId = participantId1
                this.discussionId = discussionId
            }
        )
        events.add(
            RandomData.newInstance<HumanJoinedEvent> {
                this.participantId = participantId2
                this.discussionId = discussionId
            }
        )
        events.add(
            RandomData.newInstance<ParticipantSatisfactionRecordedEvent> {
                this.participantId = participantId1
                this.discussionId = discussionId
                this.isSatisfied = true
                this.reason = "Happy"
            }
        )
        events.add(
            RandomData.newInstance<ParticipantSatisfactionRecordedEvent> {
                this.participantId = participantId2
                this.discussionId = discussionId
                this.isSatisfied = true
                this.reason = "Happy"
            }
        )

        // WHEN
        val command = RandomData.newInstance<CheckConsensusCommand> {
            this.discussionId = discussionId
        }

        // THEN
        fixture
            .given(events)
            .`when`(command)
            .expectSuccessfulHandlerExecution()
            .expectEvents(ConsensusReachedEvent(discussionId))
    }

    @Test
    fun `Should fail when not all participants have recorded satisfaction`() {
        // GIVEN
        val events = mutableListOf<Event>()
        val discussionId = UUID.randomUUID()
        val participantId1 = UUID.randomUUID()
        val participantId2 = UUID.randomUUID()
        val topic = "Valid discussion topic"

        events.add(
            RandomData.newInstance<DiscussionSetupEvent> {
                this.discussionId = discussionId
                this.topic = topic
            }
        )
        events.add(
            RandomData.newInstance<HumanJoinedEvent> {
                this.participantId = participantId1
                this.discussionId = discussionId
            }
        )
        events.add(
            RandomData.newInstance<HumanJoinedEvent> {
                this.participantId = participantId2
                this.discussionId = discussionId
            }
        )
        events.add(
            RandomData.newInstance<ParticipantSatisfactionRecordedEvent> {
                this.participantId = participantId1
                this.discussionId = discussionId
                this.isSatisfied = true
                this.reason = "Happy"
            }
        )
        // participantId2 has not recorded satisfaction

        // WHEN
        val command = RandomData.newInstance<CheckConsensusCommand> {
            this.discussionId = discussionId
        }

        // THEN
        fixture
            .given(events)
            .`when`(command)
            .expectException(IllegalStateException::class.java)
            .expectExceptionMessage("Not all participants have recorded their satisfaction")
    }
}