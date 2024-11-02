CREATE TABLE existing_open_topics
(
    discussion_id UUID         NOT NULL,
    topic         VARCHAR(500) NOT NULL,
    PRIMARY KEY (discussion_id)
); 