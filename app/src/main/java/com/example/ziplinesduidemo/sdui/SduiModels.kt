package com.example.ziplinesduidemo.sdui

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SduiScreenSchema(
    val screenId: String,
    val version: Int,
    val nodes: List<SduiNode>
)

@Serializable
sealed class SduiNode {

    @Serializable
    @SerialName("hero")
    data class Hero(
        val eyebrow: String,
        val title: String,
        val description: String
    ) : SduiNode()

    @Serializable
    @SerialName("campaignList")
    data class CampaignList(
        val title: String,
        val campaigns: List<Campaign>
    ) : SduiNode()

    @Serializable
    @SerialName("footer")
    data class Footer(
        val text: String
    ) : SduiNode()
}

@Serializable
data class Campaign(
    val id: String,
    val title: String,
    val description: String,
    val imageUrl: String,
    val badge: String,
    val ctaText: String
)