package com.imranalam.vespera

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class LocalStore(context: Context) {
    private val prefs = context.getSharedPreferences("vespera_local", Context.MODE_PRIVATE)
    fun username() = prefs.getString("username", "") ?: ""
    fun setUser(username: String, passwordHash: String) {
        prefs.edit().putString("username", username).putString("password_hash", passwordHash).apply()
    }
    fun signOut() { prefs.edit().remove("username").remove("password_hash").apply() }
    fun saveChat(peer: String, text: String) {
        val key = "chat_" + peer.lowercase()
        val arr = try { JSONArray(prefs.getString(key, "[]")) } catch (_: Exception) { JSONArray() }
        arr.put(JSONObject().put("text", text).put("time", System.currentTimeMillis()).put("from", username()))
        prefs.edit().putString(key, arr.toString()).apply()
    }
    fun chat(peer: String): JSONArray = try {
        JSONArray(prefs.getString("chat_" + peer.lowercase(), "[]"))
    } catch (_: Exception) { JSONArray() }
    fun clearChats() {
        prefs.all.keys.filter { it.startsWith("chat_") }.forEach { prefs.edit().remove(it).apply() }
    }
    fun savePeer(username: String, chatId: String) {
        val peers = try { JSONObject(prefs.getString("peers", "{}")) } catch (_: Exception) { JSONObject() }
        peers.put(username.lowercase(), chatId)
        prefs.edit().putString("peers", peers.toString()).apply()
    }
    fun peerChatId(username: String): String? =
        try { JSONObject(prefs.getString("peers", "{}")).optString(username.lowercase()).takeIf { it.isNotBlank() } } catch (_: Exception) { null }
    fun peers(): List<String> = try {
        val o = JSONObject(prefs.getString("peers", "{}"))
        (0 until o.length()).map { o.names()?.optString(it) ?: "" }.filter { it.isNotBlank() }
    } catch (_: Exception) { emptyList() }
}
