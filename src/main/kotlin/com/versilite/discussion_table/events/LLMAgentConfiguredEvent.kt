package com.versilite.discussion_table.events

import com.versilite.discussion_table.common.Event

import java.util.UUID;


data class LLMAgentConfiguredEvent(
    var aggregateId:UUID,
	var LLMType:String
) : Event
