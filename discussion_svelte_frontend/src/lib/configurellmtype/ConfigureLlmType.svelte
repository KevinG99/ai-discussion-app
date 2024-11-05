<script lang="ts">
    export let agentId: string;
    export let onSuccess: () => void = () => {};
    
    const availableLlmTypes = [
        'GPT-3.5',
        'GPT-4',
        'CLAUDE',
        // Add more LLM types as needed
    ];
    
    let selectedLlmType: string = availableLlmTypes[0];
    let loading: boolean = false;
    let error: string | null = null;
    let success: boolean = false;

    async function handleSubmit() {
        loading = true;
        error = null;
        success = false;

        try {
            const response = await fetch(`/api/agents/${agentId}/configurellmtype/`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(selectedLlmType)
            });

            if (!response.ok) {
                throw new Error('Failed to configure LLM type');
            }

            success = true;
            onSuccess();
        } catch (e) {
            error = e instanceof Error ? e.message : 'An error occurred';
        } finally {
            loading = false;
        }
    }
</script>

<div class="card p-4">
    <h2 class="text-xl font-bold mb-4">Configure LLM Type</h2>

    <form on:submit|preventDefault={handleSubmit} class="space-y-4">
        <div>
            <label for="llmType" class="label">LLM Type</label>
            <select
                id="llmType"
                bind:value={selectedLlmType}
                class="select"
                required
                disabled={loading}
            >
                {#each availableLlmTypes as llmType}
                    <option value={llmType}>{llmType}</option>
                {/each}
            </select>
        </div>

        <button
            type="submit"
            class="btn variant-filled-primary w-full"
            disabled={loading}
        >
            {loading ? 'Configuring...' : 'Configure LLM Type'}
        </button>

        {#if error}
            <div class="alert variant-filled-error">
                {error}
            </div>
        {/if}
    </form>
</div>

<style>
    .select {
        @apply w-full border rounded-md p-2;
    }
    
    .label {
        @apply block text-sm font-medium mb-1;
    }
</style> 