package com.example.ziplinesduidemo.campaigns

import com.example.ziplinesduidemo.zipline.CampaignFeatureConfig
import com.example.ziplinesduidemo.zipline.CampaignFeatureService

class RealCampaignFeatureService : CampaignFeatureService {

    override suspend fun getCampaignConfig(): CampaignFeatureConfig {
        return CampaignFeatureConfig(
            enabled = true,
            title = "Campaigns Microfrontend from Zipline",
            sduiUrl = "http://10.0.2.2:3000/campaignScreen"
        )
    }

    override fun close() {
        // ZiplineService close.
    }
}