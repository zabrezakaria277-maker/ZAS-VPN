package com.v2ray.ang.ui.main

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay

private fun zasHasRealNetwork(context: Context): Boolean {
    return try {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        @Suppress("DEPRECATION")
        cm.allNetworks.any { n ->
            val c = cm.getNetworkCapabilities(n)
            c != null &&
                c.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                !c.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
        }
    } catch (e: Exception) {
        true
    }
}

@Composable
fun ZasReconnect(isRunning: Boolean, status: MainStatus, onRestart: () -> Unit) {
    val context = LocalContext.current
    val restart by rememberUpdatedState(onRestart)
    val statusNow by rememberUpdatedState(status)

    LaunchedEffect(isRunning) {
        if (!isRunning) return@LaunchedEffect
        val prefs = context.getSharedPreferences("zas_prefs", Context.MODE_PRIVATE)
        val waits = longArrayOf(0L, 30_000L, 60_000L, 120_000L)
        var fails = 0
        var lastOk = SystemClock.elapsedRealtime()
        var nextAllowed = 0L
        while (true) {
            delay(1000)
            val now = SystemClock.elapsedRealtime()
            val s = statusNow

            if (s is MainStatus.ConnectionTest && s.result.delayMillis >= 0) {
                lastOk = now
                fails = 0
                continue
            }
            if (!prefs.getBoolean("auto_ping", false)) {
                lastOk = now
                continue
            }
            if (now - lastOk > 30_000L && now >= nextAllowed && zasHasRealNetwork(context)) {
                nextAllowed = now + waits[minOf(fails, waits.size - 1)]
                fails++
                lastOk = now
                restart()
            }
        }
    }
}
