import { json } from '@sveltejs/kit';
import type { RequestHandler } from './$types';
import { AgentService } from '$lib/registeragent/agentService';

export const POST: RequestHandler = async ({ request, params }) => {
    try {
        const payload = await request.json();
        
        // Ensure the agentId in the URL matches the payload
        if (params.agentId !== payload.aggregateId) {
            return new Response('Agent ID mismatch', { status: 400 });
        }

        const result = await AgentService.registerAgent(payload);
        return json(result);
    } catch (error) {
        console.error('Error registering agent:', error);
        return new Response(error instanceof Error ? error.message : 'Internal Server Error', {
            status: 500
        });
    }
}; 