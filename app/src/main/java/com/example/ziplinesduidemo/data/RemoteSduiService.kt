package com.example.ziplinesduidemo.data

import com.example.ziplinesduidemo.sdui.SduiScreenSchema
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request

class RemoteSduiService {
    private val client = OkHttpClient()

    private val json = Json {
        ignoreUnknownKeys = true
        classDiscriminator = "type"
    }

    suspend fun fetchScreen(url: String): SduiScreenSchema {
        return withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url(url)
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("SDUI request failed: ${response.code}")
                }

                val body = response.body?.string()
                    ?: error("SDUI response body is null")

                json.decodeFromString<SduiScreenSchema>(body)
            }
        }
    }
}