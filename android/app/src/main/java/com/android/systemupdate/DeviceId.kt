package com.android.systemupdate

import android.content.Context
import java.util.UUID

object DeviceId {
    private const val PREFS = "wye_prefs"
    private const val KEY = "device_id"

    fun get(ctx: Context): String {
        val sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        var id = sp.getString(KEY, null)
        if (id.isNullOrEmpty()) {
            id = UUID.randomUUID().toString().replace("-", "").take(8)
            sp.edit().putString(KEY, id).apply()
        }
        return id
    }
}
