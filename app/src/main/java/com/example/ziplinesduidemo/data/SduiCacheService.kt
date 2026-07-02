package com.example.ziplinesduidemo.data

import android.content.Context
import com.example.ziplinesduidemo.sdui.SduiScreenSchema
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class SduiCacheService(context: Context) {

    private val preferences = context.getSharedPreferences(
        "sdui_cache",
        Context.MODE_PRIVATE
    )

    private val json = Json {
        ignoreUnknownKeys = true
        classDiscriminator = "type"
    }

    fun saveRemoteConfig(config: AppRemoteConfig) {
        preferences.edit()
            .putString(KEY_REMOTE_CONFIG, json.encodeToString(config))
            .apply()
    }

    fun getRemoteConfig(): AppRemoteConfig? {
        val rawJson = preferences.getString(KEY_REMOTE_CONFIG, null) ?: return null

        return runCatching {
            json.decodeFromString<AppRemoteConfig>(rawJson)
        }.getOrNull()
    }

    fun saveMemberSchema(schema: SduiScreenSchema) {
        preferences.edit()
            .putString(KEY_MEMBER_SCHEMA, json.encodeToString(schema))
            .apply()
    }

    fun getMemberSchema(): SduiScreenSchema? {
        val rawJson = preferences.getString(KEY_MEMBER_SCHEMA, null) ?: return null

        return runCatching {
            json.decodeFromString<SduiScreenSchema>(rawJson)
        }.getOrNull()
    }

    fun saveGuestSchema(schema: SduiScreenSchema) {
        preferences.edit()
            .putString(KEY_GUEST_SCHEMA, json.encodeToString(schema))
            .apply()
    }

    fun getGuestSchema(): SduiScreenSchema? {
        val rawJson = preferences.getString(KEY_GUEST_SCHEMA, null) ?: return null

        return runCatching {
            json.decodeFromString<SduiScreenSchema>(rawJson)
        }.getOrNull()
    }

    companion object {
        private const val KEY_REMOTE_CONFIG = "last_remote_config"
        private const val KEY_MEMBER_SCHEMA = "last_member_schema"
        private const val KEY_GUEST_SCHEMA = "last_guest_schema"
    }
}