package com.eventickets.app.data.connectivity

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import com.eventickets.app.domain.connectivity.NetworkMonitor
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Considera "conectado" apenas uma rede com capacidade de internet E validada (passou pelo
 * teste de conectividade do sistema, não só "conectado a um Wi-Fi sem internet de verdade").
 */
class AndroidNetworkMonitor(
    context: Context,
) : NetworkMonitor {

    private val connectivityManager =
        context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    override fun isConnected(): Boolean {
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.isUsable()
    }

    /**
     * Um `NetworkCallback` cobre tanto perder a rede (`onLost`) quanto ficar numa rede que
     * deixou de ser utilizável sem trocar de rede (`onCapabilitiesChanged` — ex.: Wi-Fi sem
     * internet de verdade). `callbackFlow` mantém o registro vivo só enquanto houver coletor.
     */
    override fun observe(): Flow<Boolean> = callbackFlow {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(isConnected())
            }

            override fun onLost(network: Network) {
                trySend(isConnected())
            }

            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                trySend(capabilities.isUsable())
            }
        }

        connectivityManager.registerDefaultNetworkCallback(callback)
        trySend(isConnected())

        awaitClose { connectivityManager.unregisterNetworkCallback(callback) }
    }.distinctUntilChanged()

    private fun NetworkCapabilities.isUsable(): Boolean =
        hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}
