package com.example.ziplinesduidemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ziplinesduidemo.data.AppRemoteConfig
import com.example.ziplinesduidemo.data.RemoteConfigService
import com.example.ziplinesduidemo.data.RemoteSduiService
import com.example.ziplinesduidemo.sdui.SduiRenderer
import com.example.ziplinesduidemo.sdui.SduiScreenSchema
import com.example.ziplinesduidemo.data.SduiCacheService

private const val REMOTE_CONFIG_URL = "http://192.168.1.x:3000/remoteConfig"

class MainActivity : ComponentActivity() {
    private val remoteConfigService = RemoteConfigService()
    private val remoteSduiService = RemoteSduiService()
    private lateinit var sduiCacheService: SduiCacheService

    private var remoteConfig by mutableStateOf<AppRemoteConfig?>(null)
    private var schema by mutableStateOf<SduiScreenSchema?>(null)
    private var isLoading by mutableStateOf(false)
    private var errorMessage by mutableStateOf<String?>(null)
    private var selectedAccountType by mutableStateOf<AccountType?>(null)
    private var isFromCache by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sduiCacheService = SduiCacheService(this)

        setContent {
            MaterialTheme {
                AppRoot(
                    selectedAccountType = selectedAccountType,
                    remoteConfig = remoteConfig,
                    schema = schema,
                    isLoading = isLoading,
                    errorMessage = errorMessage,
                    isFromCache = isFromCache,
                    onSelectAccount = { accountType ->
                        selectedAccountType = accountType
                    },
                    onLoadAccount = { accountType ->
                        loadRemoteConfigAndSdui(accountType)
                    },
                    onBack = {
                        selectedAccountType = null
                        remoteConfig = null
                        schema = null
                        errorMessage = null
                        isLoading = false
                        isFromCache = false
                    }
                )
            }
        }
    }

    private suspend fun loadRemoteConfigAndSdui(accountType: AccountType) {
        isLoading = true
        errorMessage = null
        schema = null
        isFromCache = false

        try {
            val config = remoteConfigService.fetchConfig(REMOTE_CONFIG_URL)
            remoteConfig = config
            sduiCacheService.saveRemoteConfig(config)

            if (config.campaignsEnabled) {
                val screenUrl = when (accountType) {
                    AccountType.Member -> config.memberCampaignScreenUrl
                    AccountType.Guest -> config.guestCampaignScreenUrl
                }

                val freshSchema = remoteSduiService.fetchScreen(screenUrl)
                schema = freshSchema

                when (accountType) {
                    AccountType.Member -> sduiCacheService.saveMemberSchema(freshSchema)
                    AccountType.Guest -> sduiCacheService.saveGuestSchema(freshSchema)
                }
            }
        } catch (error: Throwable) {
            val cachedConfig = sduiCacheService.getRemoteConfig()

            val cachedSchema = when (accountType) {
                AccountType.Member -> sduiCacheService.getMemberSchema()
                AccountType.Guest -> sduiCacheService.getGuestSchema()
            }

            if (cachedConfig != null && cachedSchema != null) {
                remoteConfig = cachedConfig
                schema = cachedSchema
                isFromCache = true
                errorMessage = null
            } else {
                errorMessage = error.stackTraceToString()
            }
        } finally {
            isLoading = false
        }
    }

    private enum class AccountType {
        Member,
        Guest
    }

    @Composable
    private fun AppRoot(
        selectedAccountType: AccountType?,
        remoteConfig: AppRemoteConfig?,
        schema: SduiScreenSchema?,
        isLoading: Boolean,
        errorMessage: String?,
        isFromCache: Boolean,
        onSelectAccount: (AccountType) -> Unit,
        onLoadAccount: suspend (AccountType) -> Unit,
        onBack: () -> Unit
    ) {
        when (selectedAccountType) {
            null -> AccountSelectionScreen(
                onMemberClick = {
                    onSelectAccount(AccountType.Member)
                },
                onGuestClick = {
                    onSelectAccount(AccountType.Guest)
                }
            )

            else -> AccountSduiScreen(
                accountType = selectedAccountType,
                remoteConfig = remoteConfig,
                schema = schema,
                isLoading = isLoading,
                errorMessage = errorMessage,
                isFromCache = isFromCache,
                onLoadAccount = onLoadAccount,
                onBack = onBack
            )
        }
    }

    @Composable
    private fun AccountSelectionScreen(
        onMemberClick: () -> Unit,
        onGuestClick: () -> Unit
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Hesap Tipi Seç",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Aynı native app, remote config üzerinden farklı SDUI ekranları yükler.",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onMemberClick
            ) {
                Text("Üye Hesabı")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onGuestClick
            ) {
                Text("Misafir Hesabı")
            }
        }
    }

    @Composable
    private fun AccountSduiScreen(
        accountType: AccountType,
        remoteConfig: AppRemoteConfig?,
        schema: SduiScreenSchema?,
        isLoading: Boolean,
        errorMessage: String?,
        isFromCache: Boolean,
        onLoadAccount: suspend (AccountType) -> Unit,
        onBack: () -> Unit
    ) {
        LaunchedEffect(accountType) {
            onLoadAccount(accountType)
        }

        Column(modifier = Modifier.fillMaxSize()) {
            AccountHeaderCard(
                accountType = accountType,
                isFromCache = isFromCache,
                onBack = onBack
            )

            when {
                isLoading -> LoadingScreen()

                errorMessage != null -> ErrorScreen(message = errorMessage)

                remoteConfig != null && !remoteConfig.campaignsEnabled -> DisabledScreen(
                    message = remoteConfig.maintenanceMessage
                )

                schema != null -> SduiRenderer(schema = schema)
            }
        }
    }

    @Composable
    private fun AccountHeaderCard(
        accountType: AccountType,
        isFromCache: Boolean,
        onBack: () -> Unit
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = when (accountType) {
                        AccountType.Member -> "Üye Hesabı"
                        AccountType.Guest -> "Misafir Hesabı"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (isFromCache) {
                        "Status: Cached data"
                    } else {
                        "Status: Fresh remote data"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(onClick = onBack) {
                    Text("Hesap Seçimine Dön")
                }
            }
        }
    }

    @Composable
    private fun LoadingScreen() {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator()

            Spacer(modifier = Modifier.height(16.dp))

            Text("Ekran yükleniyor...")
        }
    }

    @Composable
    private fun ErrorScreen(message: String) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Bağlantı hatası",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Server'a ulaşılamadı ve gösterilecek kayıtlı ekran bulunamadı.",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }

    @Composable
    private fun DisabledScreen(message: String) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Kampanyalar kapalı",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(text = message)
        }
    }
}