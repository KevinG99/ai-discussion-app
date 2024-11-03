package com.versilite.discussion_table.initiatediscussionsummary.integration

import com.versilite.discussion_table.common.IdGenerator
import com.versilite.discussion_table.common.support.BaseIntegrationTest
import com.versilite.discussion_table.common.support.StreamAssertions
import com.versilite.discussion_table.common.support.awaitUntilAssserted
import com.versilite.discussion_table.domain.commands.discussionsetup.SetupDiscussionCommand
import com.versilite.discussion_table.events.DiscussionSummaryInitiatedEvent
import org.axonframework.commandhandling.gateway.CommandGateway
import org.junit.jupiter.api.Test
import org.mockito.Mockito.`when`
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.MockBean
import java.util.*

class InitiateDiscussionSummaryProcessorTest : BaseIntegrationTest() {
    @Autowired
    private lateinit var commandGateway: CommandGateway

    @Autowired
    private lateinit var streamAssertions: StreamAssertions

    @MockBean
    private lateinit var idGenerator: IdGenerator

    @Test
    fun `should initiate discussion summary when discussion is setup`() {
        // Given
        val discussionId = UUID.randomUUID()
        val summaryId = UUID.randomUUID()
        val topic = "Test Discussion"

        `when`(idGenerator.generateId()).thenReturn(summaryId)

        // When
        commandGateway.sendAndWait<Unit>(
            SetupDiscussionCommand(discussionId = discussionId, topic = topic)
        )

        // Then verify DiscussionSummaryInitiatedEvent was emitted
        awaitUntilAssserted {
            streamAssertions.assertEvent(summaryId.toString()) { event ->
                event is DiscussionSummaryInitiatedEvent &&
                        event.discussionId == discussionId &&
                        event.summaryId == summaryId
            }
        }
    }
} 