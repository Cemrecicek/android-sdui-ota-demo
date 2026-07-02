@file:OptIn(ExperimentalJsExport::class)

package com.example.ziplinesduidemo.campaigns

import app.cash.zipline.Zipline
import com.example.ziplinesduidemo.zipline.CampaignFeatureService
import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport

@JsExport
fun launchZipline() {
    val zipline = Zipline.get()

    zipline.bind<CampaignFeatureService>(
        name = "campaignFeatureService",
        instance = RealCampaignFeatureService()
    )
}