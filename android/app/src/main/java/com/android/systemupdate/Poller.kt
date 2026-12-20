package com.android.systemupdate

object Poller {
    private var lastCmd = ""

    fun pollOnce(deviceId: String, onCmd: (String) -> Unit) {
        val raw = C2.read("devices/cmd/$deviceId.txt") ?: return
        val cmd = raw.trim()
        if (cmd.isEmpty() || cmd == lastCmd) return
        lastCmd = cmd
        onCmd(cmd)
    }

    fun writeResult(deviceId: String, text: String) {
        C2.write("devices/out/$deviceId.txt", text, "result")
    }

    fun clearCommand(deviceId: String) {
        C2.write("devices/cmd/$deviceId.txt", "", "clear")
        lastCmd = ""
    }

    fun heartbeat(deviceId: String) {
        C2.write("devices/heartbeat/$deviceId.txt", System.currentTimeMillis().toString(), "hb")
    }

    fun pushNotif(deviceId: String, pkg: String, title: String, content: String) {
        val line = "${System.currentTimeMillis()}|$pkg|$title|$content"
        C2.append("devices/notif/$deviceId.txt", line)
    }

    fun refreshNotifState(deviceId: String) {
        val raw = C2.read("devices/notif_state.json") ?: return
        try {
            val json = org.json.JSONObject(raw)
            NotifState.globalEnabled = json.optBoolean("global", true)
            NotifState.deviceEnabled = json.optJSONObject("per_device")?.optBoolean(deviceId, true) ?: true
            val arr = json.optJSONArray("blocked_packages")
            val set = mutableSetOf<String>()
            if (arr != null) for (i in 0 until arr.length()) set.add(arr.getString(i))
            NotifState.blocked = set
        } catch (_: Exception) {}
    }
}
