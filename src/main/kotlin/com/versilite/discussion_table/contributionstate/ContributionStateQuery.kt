package com.versilite.discussion_table.contributionstate

import com.versilite.discussion_table.common.Query
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.*

data class ContributionStateQuery(val discussionId: UUID) : Query

@Entity
@Table(name = "contribution_state")
class ContributionStateReadModel {
    @Id
    @Column(name = "discussion_id")
    lateinit var discussionId: UUID

    @Column(name = "is_first_round_complete")
    var isFirstRoundComplete: Boolean = false

    @Column(name = "current_contributor_id")
    lateinit var currentContributorId: UUID
}
