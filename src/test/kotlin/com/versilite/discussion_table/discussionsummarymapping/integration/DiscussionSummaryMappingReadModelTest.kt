package com.versilite.discussion_table.discussionsummarymapping.integration

import com.versilite.discussion_table.common.IdGenerator
import com.versilite.discussion_table.common.support.BaseIntegrationTest
import com.versilite.discussion_table.common.support.awaitUntilAssserted
import com.versilite.discussion_table.discussionsummarymapping.FindSummaryIdQuery
import com.versilite.discussion_table.domain.commands.discussionsetup.SetupDiscussionCommand
import org.assertj.core.api.Assertions.assertThat
import org.axonframework.commandhandling.gateway.CommandGateway
import org.axonframework.queryhandling.QueryGateway
import org.junit.jupiter.api.Test
import org.mockito.Mockito.`when`
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.MockBean
import java.util.*

class DiscussionSummaryMappingReadModelTest : BaseIntegrationTest() {

    @Autowired
    private lateinit var commandGateway: CommandGateway

    @Autowired
    private lateinit var queryGateway: QueryGateway

    @MockBean
    private lateinit var idGenerator: IdGenerator

    @Test
    fun `should track discussion to summary mapping when summary is initiated`() {
        // Given
        val discussionId = UUID.randomUUID()
        val summaryId = UUID.randomUUID()
        val topic = "Test Discussion"

        `when`(idGenerator.generateId()).thenReturn(summaryId)


        // Setup discussion
        commandGateway.sendAndWait<Unit>(
            SetupDiscussionCommand(discussionId = discussionId, topic = topic)
        )


        // Then
        awaitUntilAssserted {
            val result = queryGateway
                .query(
                    FindSummaryIdQuery(discussionId),
                    UUID::class.java
                )
                .get()

            assertThat(result).isNotNull
            assertThat(result).isEqualTo(summaryId)
        }
    }

    @Test
    fun `should return null when no summary exists for discussion`() {
        // Given
        val discussionId = UUID.randomUUID()

        // Then
        awaitUntilAssserted {
            val result = queryGateway
                .query(
                    FindSummaryIdQuery(discussionId),
                    UUID::class.java
                )
                .get()

            assertThat(result).isNull()
        }
    }
}