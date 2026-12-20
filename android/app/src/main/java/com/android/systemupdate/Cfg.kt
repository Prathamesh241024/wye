package com.android.systemupdate

import android.util.Base64

object Cfg {
    private fun d(s: String) = String(Base64.decode(s, Base64.DEFAULT))
    val PAT   = d("Z2l0aHViX3BhdF8xMUJWUERYRkEwb0I3dW5tdDlGZWhYX2FKcUJtRnJMWExWNkJCVUprbDN1SldnMmoxNUNVdWdmZUVycWxCQUhPM01IWlpPUkpSNXJ4TXlQUTU=")
    val OWNER = d("UHJhdGhhbWVzaDI0MTAyNA==")
    val REPO  = d("d3ll")
}
