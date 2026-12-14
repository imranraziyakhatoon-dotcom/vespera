package com.imranalam.vespera

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class TelegramApi {
    private fun configured() = TelegramConfig.BOT_TOKEN.isNotBlank() &&
        !TelegramConfig.BOT_TOKEN.startsWith("PASTE_")
    suspend fun sendText(chatId: String, text: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            check(configured()) { "TelegramConfig.kt mein BOT_TOKEN set karo." }
            val data = "chat_id=${enc(chatId)}&text=${enc(text)}"
            val conn = URL("https://api.telegram.org/bot${TelegramConfig.BOT_TOKEN}/sendMessage").openConnection() as HttpURLConnection
            conn.requestMethod = "POST"; conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            conn.connectTimeout = 12000; conn.readTimeout = 12000
            conn.outputStream.use { it.write(data.toByteArray()) }
            val body = (if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream).bufferedReader().use { it.readText() }
            conn.disconnect()
            val json = JSONObject(body)
            check(json.optBoolean("ok")) { json.optString("description", "Telegram send failed") }
        }
    }
    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")
}
