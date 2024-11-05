package com.versilite.discussion_table.infrastructure.llm.clients

import com.versilite.discussion_table.infrastructure.llm.api.LlmException
import mu.KotlinLogging
import okhttp3.Interceptor
import okhttp3.Response
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.io.IOException
import java.net.SocketTimeoutException
import kotlin.math.pow

@Component
class RetryInterceptor(@Value("\${llm.clients.retry.max-attempts:3}") private val maxRetries: Int) :
    Interceptor {
  private val logger = KotlinLogging.logger {}

  override fun intercept(chain: Interceptor.Chain): Response {
    val request = chain.request()
    var lastException: Exception? = null

    repeat(maxRetries) { attempt ->
      try {
        val response = chain.proceed(request)

        when (response.code) {
          in 200..299 -> return response
          429 -> throw LlmException.ApiError("Rate limit exceeded", 429)
          in 400..499 -> throw LlmException.ApiError("Client error", response.code)
          in 500..599 -> {
            // Only retry on server errors
            lastException = LlmException.ApiError("Server error", response.code)
            response.close()
          }
        }
      } catch (e: IOException) {
          lastException =
              when (e) {
                  is SocketTimeoutException -> LlmException.TimeoutError("Request timed out")
                  else -> LlmException.ApiError("Network error: ${e.message}")
              }
      }

      if (attempt < maxRetries - 1) {
        val backoffMs = (2.0.pow(attempt.toDouble()) * 1000).toLong()
        logger.warn { "Attempt ${attempt + 1} failed, retrying in ${backoffMs}ms" }
        Thread.sleep(backoffMs)
      }
    }

    throw lastException ?: LlmException.ApiError("Max retries exceeded")
  }
}
