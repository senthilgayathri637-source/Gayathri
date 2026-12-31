package com.example.reachme.data

import com.squareup.moshi.JsonClass
import okhttp3.ConnectionSpec
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

/**
 * TLS-only Retrofit contract for ReachMe's backend SMS & Voice fallback service (Twilio / MSG91).
 * The Android app NEVER holds Twilio/MSG91 credentials and NEVER requests SEND_SMS, READ_SMS,
 * RECEIVE_SMS, or CALL_LOG permissions. All SMS/Voice fallback requests go through HTTPS backend.
 */
@JsonClass(generateAdapter = true)
data class FallbackDispatchRequest(
    val userId: String,
    val recipientPhone: String,
    val message: String,
    val channel: String, // "SMS" or "VOICE"
    val situationMode: String,
    val appName: String = "ReachMe"
)

@JsonClass(generateAdapter = true)
data class FallbackDispatchResponse(
    val requestId: String,
    val status: String, // "QUEUED" | "DISPATCHED"
    val provider: String // "Twilio" | "MSG91"
)

@JsonClass(generateAdapter = true)
data class AccountDeletionRequest(
    val userId: String,
    val appName: String = "ReachMe",
    val source: String = "android_in_app"
)

interface ReachMeBackendService {
    @POST("v1/fallback/dispatch")
    suspend fun dispatchFallback(
        @Header("Authorization") bearerToken: String,
        @Body body: FallbackDispatchRequest
    ): Response<FallbackDispatchResponse>

    @POST("v1/account/delete")
    suspend fun requestAccountDeletion(
        @Header("Authorization") bearerToken: String,
        @Body body: AccountDeletionRequest
    ): Response<Unit>

    companion object {
        /**
         * Creates a TLS 1.2+ restricted Retrofit client. Returns null when no backend URL
         * is configured so the app transparently queues requests instead of faking delivery.
         */
        fun createOrNull(baseUrl: String): ReachMeBackendService? {
            if (!baseUrl.startsWith("https://")) return null
            val normalizedUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
            val okHttp = OkHttpClient.Builder()
                .connectionSpecs(listOf(ConnectionSpec.MODERN_TLS))
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(normalizedUrl)
                .client(okHttp)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
                .create(ReachMeBackendService::class.java)
        }
    }
}
