export interface RegisterAgentPayload {
    aggregateId: string;
    agent_name: string;
    system_prompt: string;
}

export interface ProvideTopicPayload {
    topic: string;
    discussionId: string;
}

export interface ConfigureLlmTypePayload {
    aggregateId: string;
    llmType: string;
}

export interface AvailableAgent {
    id: string;
    name: string;
    systemPrompt: string;
}

export interface DiscussionContext {
    discussionId: string;
    topic: string;
    availableAgents: AvailableAgent[];
}

export interface JoinDiscussionPayload {
    participantId: string;
    discussionId: string;
}