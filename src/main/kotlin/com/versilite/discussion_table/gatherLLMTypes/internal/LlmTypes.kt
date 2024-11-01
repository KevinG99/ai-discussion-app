package com.versilite.discussion_table.gatherLLMTypes.internal

enum class LlmTypes(
    val provider: LlmProvider,
    val modelName: String,
    val maxTokens: Int
) {
    GPT_4_TURBO(LlmProvider.OPENAI, "gpt-4-turbo-preview", 128000),
    CLAUDE_3_SONNET(LlmProvider.ANTHROPIC, "claude-3-sonnet", 200000),
    CLAUDE_3_OPUS(LlmProvider.ANTHROPIC, "claude-3-opus", 200000),
    GEMINI_PRO(LlmProvider.GOOGLE, "gemini-pro", 32000);
}

enum class LlmProvider {
    OPENAI,
    ANTHROPIC,
    GOOGLE
}




