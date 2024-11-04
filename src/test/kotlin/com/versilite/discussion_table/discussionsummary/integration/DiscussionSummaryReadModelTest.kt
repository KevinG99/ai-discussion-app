package com.versilite.discussion_table.discussionsummary.integration

import com.ninjasquad.springmockk.MockkBean
import com.versilite.discussion_table.common.IdGenerator
import com.versilite.discussion_table.common.support.BaseIntegrationTest
import com.versilite.discussion_table.common.support.awaitUntilAssserted
import com.versilite.discussion_table.discussionsummary.DiscussionSummaryQuery
import com.versilite.discussion_table.discussionsummary.DiscussionSummaryReadModel
import com.versilite.discussion_table.domain.commands.contributetodiscussion.ContributeToDiscussionCommand
import com.versilite.discussion_table.domain.commands.discussionsetup.SetupDiscussionCommand
import com.versilite.discussion_table.domain.commands.humanjoinsdiscussion.HumanJoinsDiscussionCommand
import com.versilite.discussion_table.summarization.internal.SummaryLlmService
import io.mockk.coEvery
import io.mockk.every
import kotlinx.coroutines.runBlocking
import org.assertj.core.api.Assertions.assertThat
import org.axonframework.commandhandling.gateway.CommandGateway
import org.axonframework.queryhandling.QueryGateway
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.util.*

class DiscussionSummaryReadModelTest : BaseIntegrationTest() {
    @Autowired
    private lateinit var commandGateway: CommandGateway

    @Autowired
    private lateinit var queryGateway: QueryGateway

    @MockkBean
    private lateinit var summaryLlmService: SummaryLlmService

    @MockkBean
    private lateinit var idGenerator: IdGenerator

    @Test
    fun `should return summary after first contribution`() = runBlocking {
        // Given
        val discussionId = UUID.randomUUID()
        val summaryId = UUID.randomUUID()
        val participant1Id = UUID.randomUUID()
        val expectedSummary = "Summary of the first contribution"

        // Mock idGenerator to always return our summaryId for any generateId() call
        every { idGenerator.generateId() } returns summaryId

        // Setup discussion - this will automatically trigger summary creation via InitiateDiscussionSummaryProcessor
        commandGateway.sendAndWait<Unit>(
            SetupDiscussionCommand(discussionId = discussionId, topic = "Test Discussion")
        )

        // Add single participant
        commandGateway.sendAndWait<Unit>(
            HumanJoinsDiscussionCommand(discussionId = discussionId, participantId = participant1Id)
        )

        // Make contribution
        commandGateway.sendAndWait<Unit>(
            ContributeToDiscussionCommand(
                discussionId = discussionId,
                participantId = participant1Id,
                contribution = "First contribution"
            )
        )

        // Mock LLM service
        coEvery {
            summaryLlmService.generateSummary(
                match { contributions ->
                    contributions.size == 1 &&
                            contributions.contains("First contribution")
                },
                any()
            )
        } returns expectedSummary


        // Verify summary
        awaitUntilAssserted {
            val summary = queryGateway.query(
                DiscussionSummaryQuery(summaryId),
                DiscussionSummaryReadModel::class.java
            ).get()

            assertThat(summary).isNotNull
            assertThat(summary?.content).isEqualTo(expectedSummary)
            assertThat(summary?.discussionId).isEqualTo(discussionId)
            assertThat(summary?.summaryId).isEqualTo(summaryId)
        }
    }
}