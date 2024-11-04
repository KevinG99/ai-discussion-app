package com.versilite.discussion_table.domain.commands.setnextcontributor

import com.versilite.discussion_table.common.Command
import org.axonframework.modelling.command.TargetAggregateIdentifier
import java.util.*

data class SetNextContributorCommand(
    @TargetAggregateIdentifier val discussionId: UUID,
    val moderatorId: UUID,
    val nextContributorId: UUID
) : Command
