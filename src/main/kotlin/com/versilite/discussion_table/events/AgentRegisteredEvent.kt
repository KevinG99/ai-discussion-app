package com.versilite.discussion_table.events

import com.versilite.discussion_table.common.Event

import java.util.UUID;


data class AgentRegisteredEvent(
    var aggregateId:UUID,
	var agent_name:String,
	var system_prompt:String,
	var normal_prompt:String
) : Event
