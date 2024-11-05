package com.versilite.discussion_table.discussionsummaryrequest

import com.versilite.discussion_table.discussioncontributions.DiscussionContributionsReadModel
import com.versilite.discussion_table.discussioncontributions.DiscussionContributionsReadModelQuery
import com.versilite.discussion_table.discussionsummarymapping.FindSummaryIdQuery
import org.axonframework.queryhandling.QueryGateway
import org.axonframework.queryhandling.QueryHandler
import org.springframework.stereotype.Component
import java.util.*

@Component
class DiscussionSummaryRequestQueryHandler(private val queryGateway: QueryGateway) {
    @QueryHandler
    fun handle(query: DiscussionSummaryRequestQuery): DiscussionSummaryRequestData {
        val summaryId =
            queryGateway.query(FindSummaryIdQuery(query.discussionId), UUID::class.java).join()
                ?: throw IllegalStateException(
                    "No summary mapping found for discussion ${query.discussionId}"
                )

        val contributions =
            queryGateway
                .query(
                    DiscussionContributionsReadModelQuery(query.discussionId),
                    DiscussionContributionsReadModel::class.java
                )
                .join()

        return DiscussionSummaryRequestData(
            summaryId = summaryId,
            firstRoundContributorIds = contributions.firstRoundContributions.map { it.participantId })
    }
}
