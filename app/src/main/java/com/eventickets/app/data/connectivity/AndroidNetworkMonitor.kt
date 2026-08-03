package com.eventickets.app.data.connectivity

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.eventickets.app.domain.connectivity.NetworkMonitor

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
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
}
