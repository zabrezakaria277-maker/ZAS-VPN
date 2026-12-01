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
        var testingSince = 0L
        var lastRestart = 0L
        var ignored: MainStatus? = null
        while (true) {
            delay(1000)
            val s = statusNow
            val now = SystemClock.elapsedRealtime()

            if (s is MainStatus.Testing) {
                if (testingSince == 0L) testingSince = now
            } else {
                testingSince = 0L
            }

            val stuck = testingSince != 0L && now - testingSince > 10_000L
            val failed = s is MainStatus.ConnectionTest &&
                s.result.delayMillis < 0 && s !== ignored

            if ((stuck || failed) &&
                now - lastRestart > 10_000L &&
                zasHasRealNetwork(context)
            ) {
                lastRestart = now
                testingSince = 0L
                ignored = s
                restart()
            }
        }
    }
}
