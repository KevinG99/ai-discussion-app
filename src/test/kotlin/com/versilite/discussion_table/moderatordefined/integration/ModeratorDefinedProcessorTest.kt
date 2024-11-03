package com.versilite.discussion_table.moderatordefined.integration

import com.versilite.discussion_table.common.support.BaseIntegrationTest
import com.versilite.discussion_table.common.support.StreamAssertions
import com.versilite.discussion_table.common.support.awaitUntilAssserted
import com.versilite.discussion_table.domain.commands.definemoderator.DefineModeratorCommand
import com.versilite.discussion_table.domain.commands.discussionsetup.SetupDiscussionCommand
import com.versilite.discussion_table.domain.commands.humanjoinsdiscussion.HumanJoinsDiscussionCommand
import com.versilite.discussion_table.events.NextContributorSetEvent
import org.axonframework.commandhandling.gateway.CommandGateway
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.util.*

class ModeratorDefinedProcessorTest : BaseIntegrationTest() {
    @Autowired
    private lateinit var commandGateway: CommandGateway

    @Autowired
    private lateinit var streamAssertions: StreamAssertions

    @Test
    fun `should set moderator as next contributor when moderator is defined`() {
        // Given
        val discussionId = UUID.randomUUID()
        val moderatorId = UUID.randomUUID()

        // Setup discussion
        commandGateway.sendAndWait<Unit>(
            SetupDiscussionCommand(
                discussionId = discussionId,
                topic = "Test Discussion"
            )
        )

        // Add participant who will be moderator
        commandGateway.sendAndWait<Unit>(
            HumanJoinsDiscussionCommand(
                discussionId = discussionId,
                participantId = moderatorId
            )
        )

        // When defining moderator
        commandGateway.sendAndWait<Unit>(
            DefineModeratorCommand(
                discussionId = discussionId,
                moderatorId = moderatorId
            )
        )

        // Then verify NextContributorSetEvent was emitted
        awaitUntilAssserted {
            streamAssertions.assertEvent(discussionId.toString()) {
                it is NextContributorSetEvent &&
                        it.discussionId == discussionId &&
                        it.nextContributorId == moderatorId
            }
        }
    }
} 