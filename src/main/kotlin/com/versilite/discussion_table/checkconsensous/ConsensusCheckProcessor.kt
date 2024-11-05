package com.versilite.discussion_table.checkconsensous

import com.versilite.discussion_table.common.Processor
import com.versilite.discussion_table.domain.commands.checkconsensous.CheckConsensusCommand
import com.versilite.discussion_table.events.ParticipantSatisfactionRecordedEvent
import mu.KotlinLogging
import org.axonframework.commandhandling.gateway.CommandGateway
import org.axonframework.eventhandling.DisallowReplay
import org.axonframework.eventhandling.EventHandler
import org.springframework.stereotype.Component

@Component
@DisallowReplay
class ConsensusCheckProcessor(
    private val commandGateway: CommandGateway
) : Processor {
    private val logger = KotlinLogging.logger {}

    @EventHandler
    fun on(event: ParticipantSatisfactionRecordedEvent) {
        commandGateway.sendAndWait<Unit>(
            CheckConsensusCommand(
                discussionId = event.discussionId
            )
        )
    }
} 