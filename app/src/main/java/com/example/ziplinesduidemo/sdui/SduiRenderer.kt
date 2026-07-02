package com.example.ziplinesduidemo.sdui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun SduiRenderer(schema: SduiScreenSchema) {
    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        schema.nodes.forEach { node ->
            item {
                when (node) {
                    is SduiNode.Hero -> HeroNode(node)
                    is SduiNode.CampaignList -> CampaignListNode(node)
                    is SduiNode.Footer -> FooterNode(node)
                }
            }
        }
    }
}


@Composable
private fun HeroNode(node: SduiNode.Hero) {
    Column {
        Text(
            text = node.eyebrow,
            color = Color(0xFF2563EB),
            fontWeight = FontWeight.ExtraBold,
            style = MaterialTheme.typography.labelLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = node.title,
            color = Color(0xFF0F172A),
            fontWeight = FontWeight.ExtraBold,
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = node.description,
            color = Color(0xFF475569),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
private fun CampaignListNode(node: SduiNode.CampaignList) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = node.title,
            color = Color(0xFF111827),
            fontWeight = FontWeight.ExtraBold,
            style = MaterialTheme.typography.titleLarge
        )

        node.campaigns.forEach { campaign ->
            CampaignCard(campaign = campaign)
        }
    }
}

@Composable
private fun CampaignCard(campaign: Campaign) {
    val context = LocalContext.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            if (campaign.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = campaign.imageUrl,
                    contentDescription = campaign.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .background(Color(0xFFDBEAFE)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Image placeholder",
                        color = Color(0xFF2563EB),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(modifier = Modifier.padding(18.dp)) {
                Surface(color = Color(0xFFDCFCE7), shape = RoundedCornerShape(999.dp)) {
                    Text(
                        text = campaign.badge,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        color = Color(0xFF166534),
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = campaign.title,
                    color = Color(0xFF111827),
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = campaign.description,
                    color = Color(0xFF4B5563),
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        Toast.makeText(
                            context,
                            "${campaign.title} aksiyonu SDUI üzerinden geldi.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                ) {
                    Text(text = campaign.ctaText)
                }
            }
        }
    }
}

@Composable
private fun FooterNode(node: SduiNode.Footer) {
    Text(
        modifier = Modifier.fillMaxWidth(),
        text = node.text,
        color = Color(0xFF64748B),
        style = MaterialTheme.typography.bodySmall
    )
}