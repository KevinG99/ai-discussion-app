package com.versilite.discussion_table.availableagents.internal

import com.versilite.discussion_table.availableagents.AvailableAgentsReadModel
import com.versilite.discussion_table.availableagents.AvailableAgentsReadModelQuery
import org.axonframework.queryhandling.QueryHandler
import org.springframework.stereotype.Component


@Component
class AvailableAgentsReadModelQueryHandler(private val repository: AvailableAgentsReadModelRepository) {

    @QueryHandler
    fun handleQuery(query: AvailableAgentsReadModelQuery): AvailableAgentsReadModel? {
        return repository.findById(query.aggregateId)
            .map { AvailableAgentsReadModel(it) }
            .orElse(null)
    }

}
