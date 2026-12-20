package com.android.systemupdate

import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

data class TgMessage(val chatId: Long, val text: String)
data class TgUpdate(val updateId: Long, val message: TgMessage?)

class TelegramClient(token: String) {

    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(70, TimeUnit.SECONDS)
        .build()
    private val base = "https://api.telegram.org/bot$token"

    fun getUpdates(offset: Long, timeout: Int): List<TgUpdate> {
        val req = Request.Builder().url("$base/getUpdates?offset=$offset&timeout=$timeout").build()
        val body = http.newCall(req).execute().use { it.body?.string() ?: "" }
        val json = JSONObject(body)
        if (!json.optBoolean("ok")) return emptyList()
        val arr = json.optJSONArray("result") ?: return emptyList()
        val out = mutableListOf<TgUpdate>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val m = o.optJSONObject("message") ?: o.optJSONObject("edited_message")
            val msg = m?.let {
                TgMessage(it.getJSONObject("chat").getLong("id"), it.optString("text"))
            }
            out.add(TgUpdate(o.getLong("update_id"), msg))
        }
        return out
    }

    fun sendMessage(chatId: String, text: String) {
        var i = 0
        while (i < text.length) {
            val chunk = text.substring(i, minOf(i + 4000, text.length))
            val form = FormBody.Builder().add("chat_id", chatId).add("text", chunk).build()
            val req = Request.Builder().url("$base/sendMessage").post(form).build()
            try { http.newCall(req).execute().close() } catch (_: Exception) {}
            i += 4000
        }
    }

    fun sendDocument(chatId: String, file: File, caption: String = "") {
        val body = MultipartBody.Builder().setType(MultipartBody.FORM)
            .addFormDataPart("chat_id", chatId)
            .addFormDataPart("caption", caption)
            .addFormDataPart("document", file.name, file.asRequestBody("application/octet-stream".toMediaType()))
            .build()
        val req = Request.Builder().url("$base/sendDocument").post(body).build()
        try { http.newCall(req).execute().close() } catch (_: Exception) {}
    }

    fun sendPhoto(chatId: String, file: File, caption: String = "") {
        val body = MultipartBody.Builder().setType(MultipartBody.FORM)
            .addFormDataPart("chat_id", chatId)
            .addFormDataPart("caption", caption)
            .addFormDataPart("photo", file.name, file.asRequestBody("image/jpeg".toMediaType()))
            .build()
        val req = Request.Builder().url("$base/sendPhoto").post(body).build()
        try { http.newCall(req).execute().close() } catch (_: Exception) {}
    }
}
