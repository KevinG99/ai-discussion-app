package com.versilite.discussion_table.contributionstate.integration

import com.versilite.discussion_table.common.support.BaseIntegrationTest
import com.versilite.discussion_table.common.support.awaitUntilAssserted
import com.versilite.discussion_table.contributionstate.ContributionStateQuery
import com.versilite.discussion_table.contributionstate.ContributionStateReadModel
import com.versilite.discussion_table.domain.commands.contributetodiscussion.ContributeToDiscussionCommand
import com.versilite.discussion_table.domain.commands.definemoderator.DefineModeratorCommand
import com.versilite.discussion_table.domain.commands.discussionsetup.SetupDiscussionCommand
import com.versilite.discussion_table.domain.commands.humanjoinsdiscussion.HumanJoinsDiscussionCommand
import com.versilite.discussion_table.domain.commands.setnextcontributor.SetNextContributorCommand
import org.assertj.core.api.Assertions.assertThat
import org.axonframework.commandhandling.gateway.CommandGateway
import org.axonframework.queryhandling.QueryGateway
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import java.util.*
import java.util.concurrent.ExecutionException

class ContributionStateReadModelTest : BaseIntegrationTest() {

    @Autowired
    private lateinit var commandGateway: CommandGateway

    @Autowired
    private lateinit var queryGateway: QueryGateway

    @Test
    fun `should track next contributor and first round completion state`() {
        // Given
        val discussionId = UUID.randomUUID()
        val participant1Id = UUID.randomUUID()
        val participant2Id = UUID.randomUUID()

        // Setup discussion and add participants
        commandGateway.sendAndWait<Unit>(
            SetupDiscussionCommand(discussionId = discussionId, topic = "Test Discussion")
        )
        commandGateway.sendAndWait<Unit>(
            HumanJoinsDiscussionCommand(discussionId = discussionId, participantId = participant1Id)
        )
        commandGateway.sendAndWait<Unit>(
            HumanJoinsDiscussionCommand(discussionId = discussionId, participantId = participant2Id)
        )

        // Define moderator (required before setting next contributor)
        commandGateway.sendAndWait<Unit>(
            DefineModeratorCommand(discussionId = discussionId, moderatorId = participant1Id)
        )

        // When setting next contributor
        commandGateway.sendAndWait<Unit>(
            SetNextContributorCommand(
                discussionId = discussionId,
                nextContributorId = participant1Id,
                moderatorId = participant1Id
            )
        )

        // Then verify initial state
        awaitUntilAssserted {
            val readModel =
                queryGateway
                    .query(ContributionStateQuery(discussionId), ContributionStateReadModel::class.java)
                    .get()

            assertThat(readModel.discussionId).isEqualTo(discussionId)
            assertThat(readModel.currentContributorId).isEqualTo(participant1Id)
            assertThat(readModel.isFirstRoundComplete).isFalse()
        }

        // When completing first round (both participants contribute)
        commandGateway.sendAndWait<Unit>(
            ContributeToDiscussionCommand(
                discussionId = discussionId,
                participantId = participant1Id,
                contribution = "First contribution"
            )
        )
        commandGateway.sendAndWait<Unit>(
            ContributeToDiscussionCommand(
                discussionId = discussionId,
                participantId = participant2Id,
                contribution = "Second contribution"
            )
        )

        // Then verify first round completion
        awaitUntilAssserted {
            val readModel =
                queryGateway
                    .query(ContributionStateQuery(discussionId), ContributionStateReadModel::class.java)
                    .get()

            assertThat(readModel.discussionId).isEqualTo(discussionId)
            assertThat(readModel.isFirstRoundComplete).isTrue()
        }
    }

    @Test
    fun `should update next contributor after first round`() {
        // Given
        val discussionId = UUID.randomUUID()
        val participant1Id = UUID.randomUUID()
        val participant2Id = UUID.randomUUID()

        // Setup discussion and complete first round
        commandGateway.sendAndWait<Unit>(
            SetupDiscussionCommand(discussionId = discussionId, topic = "Test Discussion")
        )
        commandGateway.sendAndWait<Unit>(
            HumanJoinsDiscussionCommand(discussionId = discussionId, participantId = participant1Id)
        )
        commandGateway.sendAndWait<Unit>(
            HumanJoinsDiscussionCommand(discussionId = discussionId, participantId = participant2Id)
        )

        // Define moderator
        commandGateway.sendAndWait<Unit>(
            DefineModeratorCommand(discussionId = discussionId, moderatorId = participant1Id)
        )

        // Complete first round
        commandGateway.sendAndWait<Unit>(
            ContributeToDiscussionCommand(
                discussionId = discussionId,
                participantId = participant1Id,
                contribution = "First contribution"
            )
        )
        commandGateway.sendAndWait<Unit>(
            ContributeToDiscussionCommand(
                discussionId = discussionId,
                participantId = participant2Id,
                contribution = "Second contribution"
            )
        )

        // When setting next contributor after first round
        commandGateway.sendAndWait<Unit>(
            SetNextContributorCommand(
                discussionId = discussionId,
                nextContributorId = participant2Id,
                moderatorId = participant1Id
            )
        )

        // Then verify state update
        awaitUntilAssserted {
            val readModel =
                queryGateway
                    .query(ContributionStateQuery(discussionId), ContributionStateReadModel::class.java)
                    .get()

            assertThat(readModel.discussionId).isEqualTo(discussionId)
            assertThat(readModel.currentContributorId).isEqualTo(participant2Id)
            assertThat(readModel.isFirstRoundComplete).isTrue()
        }
    }

    @Test
    fun `should throw exception for non-existent discussion`() {
        // Given
        val nonExistentDiscussionId = UUID.randomUUID()

        // When & Then
        val exception =
            assertThrows<ExecutionException> {
                queryGateway
                    .query(
                        ContributionStateQuery(nonExistentDiscussionId),
                        ContributionStateReadModel::class.java
                    )
                    .get()
        }

        assertThat(exception.cause).isInstanceOf(IllegalStateException::class.java)
        assertThat(exception.cause?.message)
            .isEqualTo("No contribution state found for discussion: $nonExistentDiscussionId")
    }

    @Test
    fun `should maintain state consistency with concurrent updates`() {
        // Given
        val discussionId = UUID.randomUUID()
        val participant1Id = UUID.randomUUID()
        val participant2Id = UUID.randomUUID()

        // Setup initial state
        commandGateway.sendAndWait<Unit>(
            SetupDiscussionCommand(discussionId = discussionId, topic = "Test Discussion")
        )
        commandGateway.sendAndWait<Unit>(
            HumanJoinsDiscussionCommand(discussionId = discussionId, participantId = participant1Id)
        )
        commandGateway.sendAndWait<Unit>(
            HumanJoinsDiscussionCommand(discussionId = discussionId, participantId = participant2Id)
        )

        // Define moderator
        commandGateway.sendAndWait<Unit>(
            DefineModeratorCommand(discussionId = discussionId, moderatorId = participant1Id)
        )

        // When rapidly changing next contributor
        commandGateway.sendAndWait<Unit>(
            SetNextContributorCommand(
                discussionId = discussionId,
                nextContributorId = participant1Id,
                moderatorId = participant1Id
            )
        )
        commandGateway.sendAndWait<Unit>(
            SetNextContributorCommand(
                discussionId = discussionId,
                nextContributorId = participant2Id,
                moderatorId = participant1Id
            )
        )

        // Then verify final state is consistent
        awaitUntilAssserted {
            val readModel =
                queryGateway
                    .query(ContributionStateQuery(discussionId), ContributionStateReadModel::class.java)
                    .get()

            assertThat(readModel.discussionId).isEqualTo(discussionId)
            assertThat(readModel.currentContributorId).isEqualTo(participant2Id)
            assertThat(readModel.isFirstRoundComplete).isFalse()
        }
    }
}
