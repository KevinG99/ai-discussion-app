package com.versilite.discussion_table.humancontributor.integration

import com.versilite.discussion_table.common.support.BaseIntegrationTest
import com.versilite.discussion_table.common.support.awaitUntilAssserted
import com.versilite.discussion_table.domain.commands.discussionsetup.SetupDiscussionCommand
import com.versilite.discussion_table.domain.commands.humanjoinsdiscussion.HumanJoinsDiscussionCommand
import com.versilite.discussion_table.humancontributor.HumanContributorReadModel
import com.versilite.discussion_table.humancontributor.HumanContributorReadModelQuery
import org.assertj.core.api.Assertions.assertThat
import org.axonframework.commandhandling.gateway.CommandGateway
import org.axonframework.queryhandling.QueryGateway
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.util.*

class HumanContributorReadModelTest : BaseIntegrationTest() {

    @Autowired
    private lateinit var commandGateway: CommandGateway

    @Autowired
    private lateinit var queryGateway: QueryGateway

    @Test
    fun `should track human contributor details when discussion is setup and human joins`() {
        // Given
        val discussionId = UUID.randomUUID()
        val humanId = UUID.randomUUID()
        val topic = "Test Discussion"

        val setupCommand = SetupDiscussionCommand(discussionId = discussionId, topic = topic)
        commandGateway.sendAndWait<Unit>(setupCommand)

        // When a human joins
        val humanJoinsCommand =
            HumanJoinsDiscussionCommand(participantId = humanId, discussionId = discussionId)
        commandGateway.sendAndWait<Unit>(humanJoinsCommand)

        // Then
        awaitUntilAssserted {
            val readModel =
                queryGateway
                    .query(
                        HumanContributorReadModelQuery(discussionId),
                        HumanContributorReadModel::class.java
                    )
                    .get()

            assertThat(readModel).isNotNull
            assertThat(readModel.discussionId).isEqualTo(discussionId)
            assertThat(readModel.topic).isEqualTo(topic)
            assertThat(readModel.humanParticipants.contains(humanId)).isTrue()
        }
    }
}
