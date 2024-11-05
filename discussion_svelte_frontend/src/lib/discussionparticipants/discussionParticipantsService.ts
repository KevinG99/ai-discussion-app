import type { DiscussionContext, JoinDiscussionPayload } from '$lib/discussionparticipants/types';
import { PRIVATE_DISCUSSION_API_BASE_URL } from '$env/static/private';

const API_BASE_URL = PRIVATE_DISCUSSION_API_BASE_URL ?? 'http://localhost:8080';

export class DiscussionParticipantsService {
    static async getDiscussionContext(discussionId: string, topic: string): Promise<DiscussionContext> {
        const response = await fetch(
            `${API_BASE_URL}/api/v1/discussions/${discussionId}/context?topic=${encodeURIComponent(topic)}`
        );
        
        if (!response.ok) {
            throw new Error('Failed to fetch discussion context');
        }
        
        return await response.json();
    }

    static async addAgentToDiscussion(payload: JoinDiscussionPayload): Promise<any> {
        const response = await fetch(
            `${API_BASE_URL}/api/v1/discussions/${payload.discussionId}/join-agent`,
            {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(payload)
            }
        );

        if (!response.ok) {
            throw new Error('Failed to add agent to discussion');
        }

        return await response.json();
    }

    static async addHumanToDiscussion(payload: JoinDiscussionPayload): Promise<any> {
        const response = await fetch(
            `${API_BASE_URL}/api/v1/discussions/${payload.discussionId}/join-human`,
            {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(payload)
            }
        );

        if (!response.ok) {
            throw new Error('Failed to add human to discussion');
        }

        return await response.json();
    }
} 