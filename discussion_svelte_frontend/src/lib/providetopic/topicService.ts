import type { ProvideTopicPayload } from '$lib/providetopic/types';
import { PRIVATE_DISCUSSION_API_BASE_URL } from '$env/static/private';

const API_BASE_URL = PRIVATE_DISCUSSION_API_BASE_URL ?? 'http://localhost:8080';

export class TopicService {
    static async provideTopic(payload: ProvideTopicPayload): Promise<any> {
        const response = await fetch(`${API_BASE_URL}/providetopic/${payload.discussionId}`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(payload)
        });

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }

        return await response.json();
    }
} 