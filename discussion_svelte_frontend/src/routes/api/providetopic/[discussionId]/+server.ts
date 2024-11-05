import { json } from '@sveltejs/kit';
import type { RequestHandler } from './$types';
import { TopicService } from '$lib/providetopic/topicService';

export const POST: RequestHandler = async ({ request, params }) => {
    try {
        const payload = await request.json();
        
        // Ensure the discussionId in the URL matches the payload
        if (params.discussionId !== payload.discussionId) {
            return new Response('Discussion ID mismatch', { status: 400 });
        }

        const result = await TopicService.provideTopic(payload);
        return json(result);
    } catch (error) {
        console.error('Error providing topic:', error);
        return new Response(error instanceof Error ? error.message : 'Internal Server Error', {
            status: 500
        });
    }
}; 