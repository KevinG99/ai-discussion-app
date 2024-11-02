package com.versilite.discussion_table.events

import com.versilite.discussion_table.common.Event
import java.util.*


data class TopicProvidedEvent(
    var topic:String,
	var discussionId:UUID
) : Event
