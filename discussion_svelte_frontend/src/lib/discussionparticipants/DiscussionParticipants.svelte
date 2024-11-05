<script lang="ts">
    import { onMount } from 'svelte';
    import { DiscussionParticipantsService } from '$lib/discussionparticipants/discussionParticipantsService';
    import type { DiscussionContext } from '$lib/providetopic/types';

    export let discussionId: string;
    export let topic: string;

    let loading = false;
    let error: string | null = null;
    let context: DiscussionContext | null = null;
    let selectedAgentId: string | null = null;
    let humanName: string = '';

    onMount(async () => {
        await loadDiscussionContext();
    });

    async function loadDiscussionContext() {
        loading = true;
        error = null;
        try {
            context = await DiscussionParticipantsService.getDiscussionContext(discussionId, topic);
        } catch (e) {
            error = e instanceof Error ? e.message : 'Failed to load discussion context';
        } finally {
            loading = false;
        }
    }

    async function handleAddAgent() {
        if (!selectedAgentId) return;
        
        loading = true;
        error = null;
        try {
            await DiscussionParticipantsService.addAgentToDiscussion({
                participantId: selectedAgentId,
                discussionId
            });
            // Optionally refresh the context or emit an event
        } catch (e) {
            error = e instanceof Error ? e.message : 'Failed to add agent';
        } finally {
            loading = false;
        }
    }

    async function handleAddHuman() {
        if (!humanName) return;
        
        loading = true;
        error = null;
        try {
            const humanId = crypto.randomUUID(); // Generate UUID for human
            await DiscussionParticipantsService.addHumanToDiscussion({
                participantId: humanId,
                discussionId
            });
            humanName = '';
            // Optionally refresh the context or emit an event
        } catch (e) {
            error = e instanceof Error ? e.message : 'Failed to add human';
        } finally {
            loading = false;
        }
    }
</script>

<div class="card p-4">
    <h2 class="text-xl font-bold mb-4">Discussion Participants</h2>
    
    {#if loading}
        <div class="p-4 text-center">Loading...</div>
    {:else if error}
        <div class="alert variant-filled-error mb-4">
            {error}
        </div>
    {:else if context}
        <div class="space-y-6">
            <!-- Add Agent Section -->
            <div class="border-b pb-4">
                <h3 class="text-lg font-semibold mb-2">Add AI Agent</h3>
                <div class="space-y-2">
                    <select
                        bind:value={selectedAgentId}
                        class="select w-full"
                        disabled={loading}
                    >
                        <option value={null}>Select an agent...</option>
                        {#each context.availableAgents as agent}
                            <option value={agent.id}>{agent.name}</option>
                        {/each}
                    </select>
                    
                    <button
                        on:click={handleAddAgent}
                        disabled={!selectedAgentId || loading}
                        class="btn variant-filled-primary w-full"
                    >
                        Add Agent to Discussion
                    </button>
                </div>
            </div>

            <!-- Add Human Section -->
            <div>
                <h3 class="text-lg font-semibold mb-2">Add Human Participant</h3>
                <div class="space-y-2">
                    <input
                        type="text"
                        bind:value={humanName}
                        placeholder="Enter participant name"
                        class="input w-full"
                        disabled={loading}
                    />
                    
                    <button
                        on:click={handleAddHuman}
                        disabled={!humanName || loading}
                        class="btn variant-filled-primary w-full"
                    >
                        Add Human to Discussion
                    </button>
                </div>
            </div>
        </div>
    {/if}
</div>

<style>
    .input, .select {
        @apply w-full border rounded-md p-2;
    }
</style> 