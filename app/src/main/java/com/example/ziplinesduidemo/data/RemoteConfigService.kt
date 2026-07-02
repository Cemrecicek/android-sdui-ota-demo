package com.example.ziplinesduidemo.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request

@Serializable
data class AppRemoteConfig(
    val campaignsEnabled: Boolean,
    val memberCampaignScreenUrl: String,
    val guestCampaignScreenUrl: String,
    val campaignVersion: Int,
    val maintenanceMessage: String
)

class RemoteConfigService {
    private val client = OkHttpClient()

    private val json = Json {
        ignoreUnknownKeys = true
    }

    suspend fun fetchConfig(url: String): AppRemoteConfig {
        return withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url(url)
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("Remote config request failed: ${response.code}")
                }

                val body = response.body?.string()
                    ?: error("Remote config response body is null")

                json.decodeFromString<AppRemoteConfig>(body)
            }
        }
    }
}