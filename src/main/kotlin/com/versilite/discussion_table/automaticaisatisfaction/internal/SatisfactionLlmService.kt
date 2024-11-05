package com.versilite.discussion_table.automaticaisatisfaction.internal

import com.fasterxml.jackson.databind.ObjectMapper
import com.versilite.discussion_table.automaticaisatisfaction.SatisfactionAssessmentResult
import com.versilite.discussion_table.infrastructure.llm.api.*
import org.springframework.stereotype.Service

@Service
class SatisfactionLlmService(private val llmClientFactory: LlmClientFactory) {
    suspend fun assessSatisfaction(
        agentSystemPrompt: String,
        contribution: String,
        llmType: LlmType = LlmType.GPT_4_TURBO
    ): SatisfactionAssessmentResult {
        val client = llmClientFactory.getClient(llmType)

        val prompt =
            """
            Based on your role and perspective defined in this system prompt:
            $agentSystemPrompt
            
            Assess if you are satisfied with this contribution:
            $contribution
            
            Respond in JSON format:
            {
                "isSatisfied": boolean,
                "reason": "detailed explanation"
            }
        """
                .trimIndent()

        val response =
            client.generateText(
            LlmRequest(
                systemPrompt =
                "You are an AI participant assessing your satisfaction with a discussion contribution.",
                userPrompt = prompt,
                context = LlmContext(),
                model = llmType.modelName
            )
            )

        // Parse JSON response
        return try {
            val json = ObjectMapper().readTree(response)
            SatisfactionAssessmentResult(
                isSatisfied = json["isSatisfied"].asBoolean(), reason = json["reason"].asText()
            )
        } catch (e: Exception) {
            throw LlmException.ValidationError(
                "Failed to parse LLM satisfaction assessment response: ${e.message}"
            )
        }
    }
}
