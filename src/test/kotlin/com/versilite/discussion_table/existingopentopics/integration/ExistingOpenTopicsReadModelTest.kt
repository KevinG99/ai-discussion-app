package com.versilite.discussion_table.existingopentopics.integration

import com.versilite.discussion_table.common.support.BaseIntegrationTest
import com.versilite.discussion_table.common.support.awaitUntilAssserted
import com.versilite.discussion_table.domain.commands.providetopic.ProvideTopicCommand
import com.versilite.discussion_table.existingopentopics.ExistingOpenTopicsReadModel
import com.versilite.discussion_table.existingopentopics.ExistingOpenTopicsReadModelQuery
import org.assertj.core.api.Assertions.assertThat
import org.axonframework.commandhandling.gateway.CommandGateway
import org.axonframework.queryhandling.QueryGateway
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.util.*

class ExistingOpenTopicsReadModelTest : BaseIntegrationTest() {

    @Autowired
    private lateinit var commandGateway: CommandGateway

    @Autowired
    private lateinit var queryGateway: QueryGateway

    @Test
    fun `should return existing topic for discussion`() {
        // Given
        val discussionId = UUID.randomUUID()
        val topic = "Test Topic"

        val provideTopicCommand = ProvideTopicCommand(discussionId = discussionId, topic = topic)

        // When
        commandGateway.sendAndWait<Unit>(provideTopicCommand)

        // Then
        awaitUntilAssserted {
            val readModel =
                queryGateway
                    .query(
                        ExistingOpenTopicsReadModelQuery(discussionId),
                        ExistingOpenTopicsReadModel::class.java
                    )
                    .get()

            assertThat(readModel).isNotNull
            assertThat(readModel?.discussionId).isEqualTo(discussionId)
            assertThat(readModel?.topic).isEqualTo(topic)
        }
    }
}
