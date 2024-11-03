package com.versilite.discussion_table.events

import com.versilite.discussion_table.common.Event
import java.util.*

data class LlmTypeConfiguredEvent(
    val aggregateId: UUID,
    val provider: String,
    val llmType: String,
    val modelName: String,
    val maxTokens: Int
) : Event
