package com.android.systemupdate

object NotifState {
    @Volatile var globalEnabled: Boolean = true
    @Volatile var deviceEnabled: Boolean = true
    @Volatile var blocked: Set<String> = emptySet()

    fun shouldCapture(pkg: String): Boolean =
        globalEnabled && deviceEnabled && pkg !in blocked
}
