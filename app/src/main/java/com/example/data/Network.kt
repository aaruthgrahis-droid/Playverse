package com.example.data

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class LyzrChatRequest(
    @Json(name = "user_id") val userId: String,
    @Json(name = "agent_id") val agentId: String,
    @Json(name = "session_id") val sessionId: String,
    val message: String
)

@JsonClass(generateAdapter = true)
data class LyzrChatResponse(
    val response: String? = null,
    val message: String? = null // Some Lyzr endpoints use message or response
)

interface LyzrApiService {
    @POST("v3/inference/chat/")
    suspend fun getChatResponse(
        @Header("x-api-key") apiKey: String,
        @Body request: LyzrChatRequest
    ): LyzrChatResponse
}

object LyzrNetworkClient {
    private const val BASE_URL = "https://agent-prod.studio.lyzr.ai/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    val service: LyzrApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
        retrofit.create(LyzrApiService::class.java)
    }
}
