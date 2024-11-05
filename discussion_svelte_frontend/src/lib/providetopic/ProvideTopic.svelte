<script lang="ts">
    import type { ProvideTopicPayload } from '$lib/providetopic/types';

    export let discussionId: string;
    export let onSuccess: () => void = () => {};
    
    let topic: string = '';
    let loading: boolean = false;
    let error: string | null = null;
    let success: boolean = false;

    async function handleSubmit() {
        loading = true;
        error = null;
        success = false;

        const payload: ProvideTopicPayload = {
            topic,
            discussionId
        };

        try {
            const response = await fetch(`/api/providetopic/${discussionId}`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(payload)
            });

            if (!response.ok) {
                throw new Error('Failed to provide topic');
            }

            success = true;
            topic = '';
            onSuccess();
        } catch (e) {
            error = e instanceof Error ? e.message : 'An error occurred';
        } finally {
            loading = false;
        }
    }
</script>

<div class="card p-4">
    <h2 class="text-xl font-bold mb-4">Provide Topic</h2>

    <form on:submit|preventDefault={handleSubmit} class="space-y-4">
        <div>
            <label for="topic" class="label">Topic</label>
            <textarea
                id="topic"
                bind:value={topic}
                class="textarea"
                rows="4"
                required
                disabled={loading}
            ></textarea>
        </div>

        <button
            type="submit"
            class="btn variant-filled"
            disabled={loading}
        >
            {loading ? 'Submitting...' : 'Submit Topic'}
        </button>

        {#if error}
            <div class="alert variant-filled-error">
                {error}
            </div>
        {/if}

        {#if success}
            <div class="alert variant-filled-success">
                Topic submitted successfully!
            </div>
        {/if}
    </form>
</div>

<style>
    .textarea {
        @apply w-full border rounded-md p-2;
    }
    
    .label {
        @apply block text-sm font-medium mb-1;
    }
</style> 