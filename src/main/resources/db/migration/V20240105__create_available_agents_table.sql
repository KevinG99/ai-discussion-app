CREATE TABLE available_agents_read_model_entity
(
    agent_id      UUID NOT NULL,
    agent_name    VARCHAR(255),
    system_prompt TEXT,
    max_tokens    INTEGER,
    model_name    VARCHAR(255),
    provider      VARCHAR(255),
    PRIMARY KEY (agent_id)
); 