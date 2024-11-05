import { PRIVATE_DISCUSSION_API_BASE_URL } from '$env/static/private';

const API_BASE_URL = PRIVATE_DISCUSSION_API_BASE_URL ?? 'http://localhost:8080';

export class LlmService {
    static async configureLlmType(aggregateId: string, llmType: string): Promise<any> {
        const response = await fetch(`${API_BASE_URL}/agents/${aggregateId}/configurellmtype/`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(llmType)
        });

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }

        return await response.json();
    }
}

export interface ConfigureLlmTypePayload {
    aggregateId: string;
    llmType: string;
}