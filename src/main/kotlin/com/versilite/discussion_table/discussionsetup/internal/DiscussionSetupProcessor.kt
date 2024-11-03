package com.versilite.discussion_table.discussionsetup.internal

import com.versilite.discussion_table.common.Processor
import com.versilite.discussion_table.domain.commands.discussionsetup.SetupDiscussionCommand
import com.versilite.discussion_table.events.TopicProvidedEvent
import com.versilite.discussion_table.existingopentopics.ExistingOpenTopicsReadModel
import com.versilite.discussion_table.existingopentopics.ExistingOpenTopicsReadModelQuery
import mu.KotlinLogging
import org.axonframework.commandhandling.gateway.CommandGateway
import org.axonframework.eventhandling.DisallowReplay
import org.axonframework.eventhandling.EventHandler
import org.axonframework.queryhandling.QueryGateway
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

@Component
@DisallowReplay
class DiscussionSetupProcessor : Processor {
    private val logger = KotlinLogging.logger {}

    @Autowired
    private lateinit var commandGateway: CommandGateway

    @Autowired
    private lateinit var queryGateway: QueryGateway

    @EventHandler
    fun on(event: TopicProvidedEvent) {
        logger.info { "Processing TopicProvidedEvent for discussion ${event.discussionId}" }
        queryGateway.query(
            ExistingOpenTopicsReadModelQuery(event.discussionId),
            ExistingOpenTopicsReadModel::class.java
        ).thenAccept { result ->
            result?.let {
                commandGateway.send<SetupDiscussionCommand>(
                    SetupDiscussionCommand(
                        topic = it.topic,
                        discussionId = it.discussionId
                    )
                )
            }
        }
    }
}