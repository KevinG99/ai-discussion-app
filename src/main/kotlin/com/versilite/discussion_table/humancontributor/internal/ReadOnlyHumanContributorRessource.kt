package com.versilite.discussion_table.humancontributor.internal

import com.versilite.discussion_table.humancontributor.HumanContributorReadModel
import com.versilite.discussion_table.humancontributor.HumanContributorReadModelQuery
import mu.KotlinLogging
import org.axonframework.queryhandling.QueryGateway
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import java.util.*
import java.util.concurrent.CompletableFuture

@RestController
class HumancontributorRessource(private var queryGateway: QueryGateway) {

    var logger = KotlinLogging.logger {}

    @CrossOrigin
    @GetMapping("/humancontributor/{discussionId}")
    fun findReadModel(
        @PathVariable("discussionId") discussionId: UUID
    ): CompletableFuture<HumanContributorReadModel> {
        return queryGateway.query(
            HumanContributorReadModelQuery(discussionId), HumanContributorReadModel::class.java
        )
    }
}
