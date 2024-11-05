import { json } from '@sveltejs/kit';
import type { RequestHandler } from './$types';
import { LlmService } from '$lib/configurellmtype/llmService';

export const POST: RequestHandler = async ({ request, params }) => {
    try {
        const llmType = await request.json();
        const result = await LlmService.configureLlmType(params.agentId, llmType);
        return json(result);
    } catch (error) {
        console.error('Error configuring LLM type:', error);
        return new Response(error instanceof Error ? error.message : 'Internal Server Error', {
            status: 500
        });
    }
}; 