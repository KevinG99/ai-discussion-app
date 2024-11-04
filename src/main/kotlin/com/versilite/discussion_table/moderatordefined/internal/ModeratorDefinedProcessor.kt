package com.versilite.discussion_table.moderatordefined.internal

import com.versilite.discussion_table.common.Processor
import com.versilite.discussion_table.domain.commands.setnextcontributor.SetNextContributorCommand
import com.versilite.discussion_table.events.ModeratorDefinedEvent
import mu.KotlinLogging
import org.axonframework.commandhandling.gateway.CommandGateway
import org.axonframework.eventhandling.DisallowReplay
import org.axonframework.eventhandling.EventHandler
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

@Component
class ModeratorDefinedProcessor : Processor {
    private val logger = KotlinLogging.logger {}

    @Autowired
    private lateinit var commandGateway: CommandGateway

    @EventHandler
    @DisallowReplay
    fun on(event: ModeratorDefinedEvent) {
        logger.info { "Processing ModeratorDefinedEvent for discussion ${event.discussionId}" }

        // When a moderator is defined/changed, they automatically become the next contributor
        commandGateway.send<Unit>(
            SetNextContributorCommand(
                discussionId = event.discussionId,
                nextContributorId = event.moderatorId,
                moderatorId = event.moderatorId
            )
        )
    }
}
