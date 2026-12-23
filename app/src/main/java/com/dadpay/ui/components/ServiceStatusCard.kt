package com.dadpay.ui.components

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.dadpay.ui.theme.DadPaySuccess

@Composable
fun ServiceStatusCard(
    onCheckGtBank: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val connectivityManager = remember(context) {
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    }
    var internetAvailable by remember { mutableStateOf(false) }
    var networkLabel by remember { mutableStateOf("Checking connection…") }

    fun refresh(network: Network? = connectivityManager.activeNetwork) {
        val capabilities = network?.let(connectivityManager::getNetworkCapabilities)
        internetAvailable = capabilities?.hasCapability(
            NetworkCapabilities.NET_CAPABILITY_VALIDATED
        ) == true
        networkLabel = when {
            capabilities == null -> "No active network"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile network"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> "Connected network"
        }
    }

    DisposableEffect(connectivityManager) {
        refresh()
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                refresh(network)
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) {
                internetAvailable = networkCapabilities.hasCapability(
                    NetworkCapabilities.NET_CAPABILITY_VALIDATED
                )
                networkLabel = when {
                    networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
                    networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile network"
                    networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
                    else -> "Connected network"
                }
            }

            override fun onLost(network: Network) {
                refresh()
            }
        }
        connectivityManager.registerDefaultNetworkCallback(callback)
        onDispose {
            connectivityManager.unregisterNetworkCallback(callback)
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "SERVICE STATUS",
                style = MaterialTheme.typography.titleMedium
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Internet connection", style = MaterialTheme.typography.bodyLarge)
                    Text(networkLabel, style = MaterialTheme.typography.bodySmall)
                }
                Text(
                    text = if (internetAvailable) "CONNECTED" else "NO INTERNET",
                    color = if (internetAvailable) DadPaySuccess else MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Text(
                text = "GTBank 737",
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = "GTBank does not provide DadPay with a verified live USSD status. You can open the 737 menu to test it.",
                style = MaterialTheme.typography.bodySmall
            )
            Button(
                onClick = onCheckGtBank,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("CHECK GTBANK 737")
            }
            Text(
                text = "Internet status does not measure your remaining data balance.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
