package com.v2ray.ang.ui.main

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext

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
    val lastRestart = remember { longArrayOf(0L) }

    LaunchedEffect(status) {
        if (!isRunning) return@LaunchedEffect
        val failed = status is MainStatus.ConnectionTest && status.result.delayMillis < 0
        if (!failed) return@LaunchedEffect
        val now = SystemClock.elapsedRealtime()
        if (now - lastRestart[0] < 10_000L) return@LaunchedEffect
        if (!zasHasRealNetwork(context)) return@LaunchedEffect
        lastRestart[0] = now
        restart()
    }
}
