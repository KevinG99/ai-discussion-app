CREATE TABLE discussion_summary_mapping
(
    discussion_id UUID NOT NULL,
    summary_id    UUID NOT NULL,
    PRIMARY KEY (discussion_id)
);