package com.wiom.csp.feature.installation.config

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.wifi.WifiConfiguration
import android.net.wifi.WifiManager
import android.net.wifi.WifiNetworkSpecifier
import android.net.MacAddress
import android.os.Build
import androidx.annotation.RequiresPermission
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/**
 * Android-native WiFi operations for the router config orchestrator (Step 5b).
 *
 * Replaces the Flutter `wifi_iot` plugin ([WiFiForIoTPlugin]):
 *   [scanNetworks]       ← WiFiForIoTPlugin.loadWifiList()
 *   [getCurrentBssid]    ← WiFiForIoTPlugin.getBSSID()
 *   [connectToOpenNetwork] ← WiFiForIoTPlugin.connect(ssid, bssid, password, ...)
 *   [bindProcessToWifi]  ← WiFiForIoTPlugin.forceWifiUsage(true)
 *   [releaseWifiBinding] ← WiFiForIoTPlugin.forceWifiUsage(false)
 *   [isWifiEnabled]      ← WiFiForIoTPlugin.isEnabled()
 *
 * Threading: all blocking calls are dispatched to [Dispatchers.IO].
 *
 * Android 10+ note:
 *   [WifiNetworkSpecifier] creates a "peer-to-peer" network request that
 *   Android routes to the target BSSID without requiring internet validation.
 *   This is intentional — the router may not have internet yet when we connect
 *   (that's what the SSH ping verifies). The returned [Network] is stored so
 *   [bindProcessToWifi] can use it directly.
 */
@Singleton
class WifiHelper @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val wifiManager: WifiManager =
        context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
    private val connectivityManager: ConnectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    /** Network object from the latest [connectModern] call — null on Android 9-. */
    @Volatile private var specifierNetwork: Network? = null
    @Volatile private var specifierCallback: ConnectivityManager.NetworkCallback? = null

    // ── Public API ─────────────────────────────────────────────────────────────

    fun isWifiEnabled(): Boolean = wifiManager.isWifiEnabled

    /**
     * Returns the BSSID of the currently associated AP, or null if disconnected
     * / WiFi is off / BSSID is the sentinel "02:00:00:00:00:00" (Android privacy).
     *
     * Mirrors WiFiForIoTPlugin.getBSSID().
     */
    @Suppress("DEPRECATION")
    fun getCurrentBssid(): String? {
        val bssid = wifiManager.connectionInfo?.bssid
        return bssid?.takeIf { it.isNotEmpty() && it != "02:00:00:00:00:00" }
    }

    /**
     * Scans for visible WiFi APs.
     * Returns a list of {ssid, bssid} maps matching the Flutter wifi_iot model.
     *
     * Mirrors WiFiForIoTPlugin.loadWifiList().
     * The scan is started synchronously; results are read after a 3 s delay that
     * lets the kernel return fresh data (mirrors the Flutter 3 s poll interval).
     */
    @RequiresPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)
    suspend fun scanNetworks(): List<Map<String, String>> = withContext(Dispatchers.IO) {
        @Suppress("DEPRECATION")
        wifiManager.startScan()
        delay(3_000)
        @Suppress("DEPRECATION")
        wifiManager.scanResults.map { result ->
            mapOf(
                "ssid" to (result.SSID ?: ""),
                "bssid" to (result.BSSID ?: ""),
            )
        }
    }

    /**
     * Connects to an open WiFi network identified by [ssid] + [bssid].
     *
     * On Android 10+, uses [WifiNetworkSpecifier] which creates a temporary
     * network bound to this process. The resulting [Network] is stored and used
     * by [bindProcessToWifi]. Returns true when the BSSID is confirmed.
     *
     * On Android 9 and below, uses the legacy [WifiConfiguration] API.
     *
     * Mirrors WiFiForIoTPlugin.connect(ssid, bssid, password="", joinOnce=true,
     * withInternet=false, security=NONE).
     */
    @RequiresPermission(allOf = [
        android.Manifest.permission.ACCESS_FINE_LOCATION,
        android.Manifest.permission.CHANGE_NETWORK_STATE,
    ])
    suspend fun connectToOpenNetwork(ssid: String, bssid: String): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            connectModern(ssid, bssid)
        } else {
            @Suppress("DEPRECATION")
            connectLegacy(ssid, bssid)
        }
    }

    /**
     * Binds the entire process's network to the currently connected WiFi.
     * Must be called before opening SSH sockets so they are routed over WiFi
     * even when mobile data is available.
     *
     * Mirrors WiFiForIoTPlugin.forceWifiUsage(true).
     * Returns true if a WiFi network was found and bound.
     */
    fun bindProcessToWifi(): Boolean {
        // On Android 10+: prefer the specifier network from [connectModern] if available.
        val network = specifierNetwork
            ?: findWifiNetwork()
            ?: return false
        connectivityManager.bindProcessToNetwork(network)
        Timber.d("WifiHelper: bindProcessToWifi → network=$network")
        return true
    }

    /**
     * Releases the process-level network binding so subsequent calls (API calls)
     * use mobile data.
     *
     * Mirrors WiFiForIoTPlugin.forceWifiUsage(false).
     */
    fun releaseWifiBinding() {
        connectivityManager.bindProcessToNetwork(null)
        Timber.d("WifiHelper: releaseWifiBinding — process unbound from WiFi")
    }

    /**
     * Releases the [WifiNetworkSpecifier] callback (Android 10+) and clears
     * stored state. Call this when the orchestrator completes or is cancelled.
     */
    fun cleanup() {
        specifierCallback?.let { cb ->
            try { connectivityManager.unregisterNetworkCallback(cb) } catch (_: Exception) {}
        }
        specifierCallback = null
        specifierNetwork = null
        releaseWifiBinding()
    }

    // ── Private helpers ────────────────────────────────────────────────────────

    /**
     * Android 10+ path: [WifiNetworkSpecifier] + [ConnectivityManager.requestNetwork].
     * The callback fires [onAvailable] with the [Network] to bind to.
     * Times out after 30 s (returns false).
     */
    @RequiresPermission(allOf = [
        android.Manifest.permission.ACCESS_FINE_LOCATION,
        android.Manifest.permission.CHANGE_NETWORK_STATE,
    ])
    @androidx.annotation.RequiresApi(Build.VERSION_CODES.Q)
    private suspend fun connectModern(ssid: String, bssid: String): Boolean =
        suspendCancellableCoroutine { cont ->
            val specifier = WifiNetworkSpecifier.Builder()
                .setSsid(ssid)
                .setBssid(MacAddress.fromString(bssid))
                .build()

            val request = NetworkRequest.Builder()
                .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                .setNetworkSpecifier(specifier)
                .build()

            val callback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    specifierNetwork = network
                    Timber.d("WifiHelper: connectModern — onAvailable bssid=$bssid network=$network")
                    if (cont.isActive) cont.resume(true)
                }

                override fun onUnavailable() {
                    Timber.w("WifiHelper: connectModern — onUnavailable bssid=$bssid")
                    if (cont.isActive) cont.resume(false)
                }
            }

            specifierCallback?.let {
                try { connectivityManager.unregisterNetworkCallback(it) } catch (_: Exception) {}
            }
            specifierCallback = callback

            connectivityManager.requestNetwork(request, callback, 30_000)

            cont.invokeOnCancellation {
                try { connectivityManager.unregisterNetworkCallback(callback) } catch (_: Exception) {}
            }
        }

    /**
     * Android 9 and below: legacy [WifiConfiguration] path.
     * Deprecated in API 29 but still functional on older devices.
     */
    @Suppress("DEPRECATION")
    private suspend fun connectLegacy(ssid: String, bssid: String): Boolean {
        val config = WifiConfiguration().apply {
            SSID = "\"$ssid\""
            BSSID = bssid.lowercase()
            allowedKeyManagement.set(WifiConfiguration.KeyMgmt.NONE)
        }
        val networkId = wifiManager.addNetwork(config)
        if (networkId == -1) {
            Timber.w("WifiHelper: connectLegacy — addNetwork returned -1 for ssid=$ssid")
            return false
        }
        wifiManager.disconnect()
        wifiManager.enableNetwork(networkId, true)
        wifiManager.reconnect()
        Timber.d("WifiHelper: connectLegacy — connect issued for ssid=$ssid bssid=$bssid")
        return true
    }

    /** Iterates all active networks to find one with TRANSPORT_WIFI. */
    private fun findWifiNetwork(): Network? {
        for (network in connectivityManager.allNetworks) {
            val caps = connectivityManager.getNetworkCapabilities(network) ?: continue
            if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) return network
        }
        return null
    }
}
