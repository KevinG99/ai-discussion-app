package com.versilite.discussion_table.discussionsetup.integration

import com.versilite.discussion_table.common.support.BaseIntegrationTest
import com.versilite.discussion_table.common.support.RandomData
import com.versilite.discussion_table.common.support.StreamAssertions
import com.versilite.discussion_table.common.support.awaitUntilAssserted
import com.versilite.discussion_table.domain.commands.providetopic.ProvideTopicCommand
import com.versilite.discussion_table.events.DiscussionSetupEvent
import org.axonframework.commandhandling.gateway.CommandGateway
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.util.*

/**  */
class DiscussionSetupProcessorTest : BaseIntegrationTest() {
    @Autowired
    private lateinit var commandGateway: CommandGateway

    @Autowired
    private lateinit var streamAssertions: StreamAssertions

    @Test
    fun `Discussion Setup Processor Test`() {
        val discussionId = UUID.randomUUID()

        var provideTopicCommand = RandomData.newInstance<ProvideTopicCommand> {
            this.discussionId = discussionId
            this.topic = "Test Topic"
        }

        var provideTopicCommandResult = commandGateway.sendAndWait<Any>(provideTopicCommand)

        awaitUntilAssserted {
            streamAssertions.assertEvent(discussionId.toString()) {
                it is DiscussionSetupEvent
            }
        }
    }
}
