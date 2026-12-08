package local.antenna.calculator

import android.Manifest
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import java.io.IOException
import java.net.URL
import java.time.LocalDate
import java.time.ZoneId
import javax.net.ssl.HttpsURLConnection

internal object DailyLaunchCount {
    private val endpoint = URL("https://antcalc.ssotnikov.pro/__visits/android")
    private val moscow = ZoneId.of("Europe/Moscow")
    private const val lastAttempt = "last_attempt"
    private const val timeoutMillis = 2_500

    fun record(context: Context) {
        try {
            if (context.checkSelfPermission(Manifest.permission.ACCESS_NETWORK_STATE) !=
                PackageManager.PERMISSION_GRANTED
            ) return
            val connectivity = context.getSystemService(ConnectivityManager::class.java) ?: return
            val network = connectivity.activeNetwork ?: return
            val capabilities = connectivity.getNetworkCapabilities(network) ?: return
            if (!capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) return

            val day = LocalDate.now(moscow).toEpochDay()
            val preferences = context.getSharedPreferences("daily_launch_count", Context.MODE_PRIVATE)
            if (claimDay(preferences, day)) send(network)
        } catch (_: IOException) {
            // A network failure has no effect on the app.
        } catch (_: RuntimeException) {
            // Device or storage failures also leave the app usable offline.
        }
    }

    @Synchronized
    internal fun claimDay(preferences: SharedPreferences, day: Long): Boolean {
        if (preferences.getLong(lastAttempt, Long.MIN_VALUE) >= day) return false
        return preferences.edit().putLong(lastAttempt, day).commit()
    }

    private fun send(network: Network) {
        val request = network.openConnection(endpoint) as HttpsURLConnection
        try {
            request.instanceFollowRedirects = false
            request.useCaches = false
            request.connectTimeout = timeoutMillis
            request.readTimeout = timeoutMillis
            request.requestMethod = "POST"
            request.setRequestProperty("User-Agent", "AntennaCalculator")
            request.doOutput = true
            request.setFixedLengthStreamingMode(0)
            request.outputStream.close()
            request.responseCode
        } finally {
            request.disconnect()
        }
    }
}
