package com.versilite.discussion_table.discussioncontributions.integration

import com.versilite.discussion_table.common.support.BaseIntegrationTest
import com.versilite.discussion_table.common.support.awaitUntilAssserted
import com.versilite.discussion_table.discussioncontributions.DiscussionContributionsReadModel
import com.versilite.discussion_table.discussioncontributions.DiscussionContributionsReadModelQuery
import com.versilite.discussion_table.domain.commands.contributetodiscussion.ContributeToDiscussionCommand
import com.versilite.discussion_table.domain.commands.discussionsetup.SetupDiscussionCommand
import com.versilite.discussion_table.domain.commands.humanjoinsdiscussion.HumanJoinsDiscussionCommand
import org.assertj.core.api.Assertions.assertThat
import org.axonframework.commandhandling.gateway.CommandGateway
import org.axonframework.queryhandling.QueryGateway
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.util.*

class DiscussionContributionsReadModelTest : BaseIntegrationTest() {

    @Autowired
    private lateinit var commandGateway: CommandGateway

    @Autowired
    private lateinit var queryGateway: QueryGateway

    @Test
    fun `should track first round and subsequent contributions`() {
        // Given
        val discussionId = UUID.randomUUID()
        val participantId = UUID.randomUUID()
        val topic = "Test Discussion"

        // Setup discussion and join
        commandGateway.sendAndWait<Unit>(SetupDiscussionCommand(discussionId, topic))
        commandGateway.sendAndWait<Unit>(HumanJoinsDiscussionCommand(participantId, discussionId))

        // When making first contribution
        commandGateway.sendAndWait<Unit>(
            ContributeToDiscussionCommand(
                discussionId = discussionId,
                participantId = participantId,
                contribution = "First contribution"
            )
        )

        // Then
        awaitUntilAssserted {
            val readModel =
                queryGateway
                    .query(
                        DiscussionContributionsReadModelQuery(discussionId),
                        DiscussionContributionsReadModel::class.java
                    )
                    .get()

            assertThat(readModel.firstRoundContributions).hasSize(1).anySatisfy { contribution ->
                assertThat(contribution.participantId).isEqualTo(participantId)
                assertThat(contribution.content).isEqualTo("First contribution")
                assertThat(contribution.isFirstRound).isTrue()
            }
        }
    }
}
