package com.performex.app.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.performex.app.data.ChatMessage

class LocalChatRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("ai_chat_history", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val key = "chat_messages"

    fun saveMessages(messages: List<ChatMessage>) {
        val json = gson.toJson(messages)
        prefs.edit().putString(key, json).apply()
    }

    fun getMessages(): List<ChatMessage> {
        val json = prefs.getString(key, null) ?: return emptyList()
        val type = object : TypeToken<List<ChatMessage>>() {}.type
        return gson.fromJson(json, type)
    }

    fun clearHistory() {
        prefs.edit().remove(key).apply()
    }
}
