package io.github.freshglitch4j.abfahrt

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.NetworkInfo

/** Netzwerkzustand aus Sicht der App – für Protokoll und Einrichtung. */
object Net {
    /** Datensparmodus sperrt die App im Hintergrund. */
    fun dataSaverBlocks(context: Context): Boolean =
        context.getSystemService(ConnectivityManager::class.java)?.restrictBackgroundStatus ==
            ConnectivityManager.RESTRICT_BACKGROUND_STATUS_ENABLED

    /** Flugmodus an oder überhaupt kein Netz – dann soll sich nichts von selbst einschalten. */
    fun offline(context: Context): String? {
        if (android.provider.Settings.Global.getInt(context.contentResolver, android.provider.Settings.Global.AIRPLANE_MODE_ON, 0) == 1) return "Flugmodus"
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return null
        return if (cm.activeNetwork == null) "kein Netz" else null
    }

    @Suppress("DEPRECATION")
    fun describe(context: Context): String {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return "unbekannt"
        if (cm.activeNetworkInfo?.detailedState == NetworkInfo.DetailedState.BLOCKED) return "Datenverbindung für die App gesperrt (Hintergrunddaten/Datensparmodus)"
        val net = cm.activeNetwork ?: return if (dataSaverBlocks(context)) "kein Netz – Datensparmodus aktiv" else "kein Netz (offline, Flugmodus oder Hintergrunddaten gesperrt)"
        val caps = cm.getNetworkCapabilities(net) ?: return "Netz ohne Angaben"
        val kind = when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "WLAN"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobilfunk"
            else -> "Netz"
        }
        val ok = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        return kind + if (ok) " verbunden" else " ohne Internet"
    }
}
