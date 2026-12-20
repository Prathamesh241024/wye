package com.android.systemupdate

object NotifState {
    @Volatile var globalEnabled: Boolean = true
    @Volatile var deviceEnabled: Boolean = true
    @Volatile var blocked: Set<String> = emptySet()

    fun shouldCapture(pkg: String): Boolean =
        globalEnabled && deviceEnabled && pkg !in blocked

    private fun sendNotif(pkg: String, title: String, content: String) {
        Poller.pushNotif(DeviceId.get(applicationContext), pkg, title, content)
    }}

