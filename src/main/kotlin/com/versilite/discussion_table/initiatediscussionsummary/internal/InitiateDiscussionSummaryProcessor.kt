package com.versilite.discussion_table.initiatediscussionsummary.internal

import com.versilite.discussion_table.common.IdGenerator
import com.versilite.discussion_table.common.Processor
import com.versilite.discussion_table.domain.commands.initiatediscussionsummary.InitiateDiscussionSummaryCommand
import com.versilite.discussion_table.events.DiscussionSetupEvent
import mu.KotlinLogging
import org.axonframework.commandhandling.gateway.CommandGateway
import org.axonframework.eventhandling.DisallowReplay
import org.axonframework.eventhandling.EventHandler
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

@Component
@DisallowReplay
class InitiateDiscussionSummaryProcessor : Processor {
    private val logger = KotlinLogging.logger {}

    @Autowired
    private lateinit var commandGateway: CommandGateway

    @Autowired
    private lateinit var idGenerator: IdGenerator

    @EventHandler
    fun on(event: DiscussionSetupEvent) {
        logger.info { "Initiating summary for discussion ${event.discussionId}" }

        val summaryId = idGenerator.generateId()

        commandGateway.sendAndWait<Unit>(
            InitiateDiscussionSummaryCommand(
                summaryId = summaryId,
                discussionId = event.discussionId
            )
        )
    }
}

