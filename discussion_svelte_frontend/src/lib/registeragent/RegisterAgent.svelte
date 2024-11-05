<script lang="ts">
    import { v4 as uuidv4 } from 'uuid';

    let agentName: string = '';
    let systemPrompt: string = '';
    let loading: boolean = false;
    let error: string | null = null;
    let success: boolean = false;

    async function handleSubmit() {
        loading = true;
        error = null;
        success = false;

        const aggregateId = uuidv4();
        const payload = {
            aggregateId,
            agent_name: agentName,
            system_prompt: systemPrompt
        };

        try {
            const response = await fetch(`/api/registeragent/${aggregateId}`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(payload)
            });

            if (!response.ok) {
                throw new Error('Failed to register agent');
            }

            success = true;
            agentName = '';
            systemPrompt = '';
        } catch (e) {
            error = e instanceof Error ? e.message : 'An error occurred';
        } finally {
            loading = false;
        }
    }
</script>

<div class="card p-4 w-full max-w-lg mx-auto">
    <h2 class="text-2xl font-bold mb-4">Register New Agent</h2>

    <form on:submit|preventDefault={handleSubmit} class="space-y-4">
        <div>
            <label for="agentName" class="block text-sm font-medium">Agent Name</label>
            <input
                    id="agentName"
                    type="text"
                    bind:value={agentName}
                    class="input"
                    required
                    disabled={loading}
            />
        </div>

        <div>
            <label for="systemPrompt" class="block text-sm font-medium">System Prompt</label>
            <textarea
                    id="systemPrompt"
                    bind:value={systemPrompt}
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
            {loading ? 'Registering...' : 'Register Agent'}
        </button>

        {#if error}
            <div class="alert variant-filled-error">
                {error}
            </div>
        {/if}

        {#if success}
            <div class="alert variant-filled-success">
                Agent registered successfully!
            </div>
        {/if}
    </form>
</div>

<style>
    .input, .textarea {
        @apply w-full border rounded-md p-2;
    }
</style>