package com.versilite.discussion_table.gatherLLMTypes.internal

import mu.KotlinLogging
import okhttp3.Interceptor
import okhttp3.Response
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.io.IOException
import kotlin.math.pow

@Component
class RetryInterceptor(
    @Value("\${llm.clients.retry.max-attempts:3}")
    private val maxRetries: Int
) : Interceptor {
    private val logger = KotlinLogging.logger {}

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        var response: Response? = null
        var retryCount = 0
        
        while (retryCount < maxRetries) {
            try {
                response = chain.proceed(request)
                
                // If response is successful or it's a client error (4xx), don't retry
                if (response.isSuccessful || response.code in 400..499) {
                    return response
                }
                
                // Close the response before retrying
                response.close()
                
            } catch (e: IOException) {
                logger.warn(e) { "Attempt ${retryCount + 1} failed" }
                if (retryCount == maxRetries - 1) throw e
            }
            
            retryCount++
            logger.info { "Retrying request (attempt ${retryCount + 1}/$maxRetries)" }
            
            // Add exponential backoff
            Thread.sleep((2.0.pow(retryCount.toDouble()) * 1000).toLong())
        }
        
        return response ?: throw IOException("Failed after $maxRetries retries")
    }
} 