package com.versilite.discussion_table.checkconsensous.integration

import com.versilite.discussion_table.common.support.BaseIntegrationTest
import com.versilite.discussion_table.common.support.StreamAssertions
import org.axonframework.commandhandling.gateway.CommandGateway
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.util.*

/**  */
@Disabled
class CheckConsensusProcessorTest : BaseIntegrationTest() {
    @Autowired
    private lateinit var commandGateway: CommandGateway

    @Autowired
    private lateinit var streamAssertions: StreamAssertions

    @Test
    fun `Check Consensus Processor Test`() {
        val discussionId = UUID.randomUUID()
        TODO("Not implemented yet")
    }
}
