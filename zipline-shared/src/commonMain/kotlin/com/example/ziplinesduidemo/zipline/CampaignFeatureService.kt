package com.example.ziplinesduidemo.zipline

import app.cash.zipline.ZiplineService
import kotlinx.serialization.Serializable

interface CampaignFeatureService : ZiplineService {
    suspend fun getCampaignConfig(): CampaignFeatureConfig
}

@Serializable
data class CampaignFeatureConfig(
    val enabled: Boolean,
    val title: String,
    val sduiUrl: String
)