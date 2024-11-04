package com.versilite.discussion_table.infrastructure.llm.clients

import com.versilite.discussion_table.infrastructure.llm.api.LlmRequest
import com.versilite.discussion_table.infrastructure.llm.api.LlmService
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

@Component
class GeminiConfig(
    @Value("\${llm.gemini.api.key}") val apiKey: String,
    @Value("\${llm.gemini.timeout.seconds:30}") val timeoutSeconds: Long,
    @Value("\${llm.gemini.api.url}") val apiUrl: String
)

@Component
class GeminiClient(
) : LlmService {
    override suspend fun generateText(request: LlmRequest): String {
        TODO("Not yet implemented")
    }
}
