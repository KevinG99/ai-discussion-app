import { json } from '@sveltejs/kit';
import { DiscussionParticipantsService } from '$lib/discussionparticipants/discussionParticipantsService';

export const GET: ({ params, url }: { params: any; url: any }) => Promise<Response> = async ({ params, url }) => {
    try {
        const context = await DiscussionParticipantsService.getDiscussionContext(
            params.discussionId
        );
        return json(context);
    } catch (error) {
        console.error('Error fetching discussion context:', error);
        return new Response(error instanceof Error ? error.message : 'Internal Server Error', {
            status: 500
        });
    }
}; 