package com.v2ray.ang.ui.main

import android.os.SystemClock

object ZasQuiet {
    @Volatile
    private var until = 0L

    fun mark(ms: Long = 20_000L) {
        until = SystemClock.elapsedRealtime() + ms
    }

    fun active(): Boolean = SystemClock.elapsedRealtime() < until
}
