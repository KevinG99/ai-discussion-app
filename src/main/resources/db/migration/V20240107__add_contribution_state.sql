CREATE TABLE contribution_state
(
    discussion_id           UUID    NOT NULL,
    is_first_round_complete BOOLEAN NOT NULL DEFAULT FALSE,
    current_contributor_id  UUID    NOT NULL,
    PRIMARY KEY (discussion_id)
); 