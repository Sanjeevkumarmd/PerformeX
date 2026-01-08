package com.performex.app.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.performex.app.data.Task

class LocalTaskRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("ai_task_data", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val key = "local_tasks"

    fun saveTask(task: Task) {
        val currentTasks = getTasks().toMutableList()
        currentTasks.add(task)
        val json = gson.toJson(currentTasks)
        prefs.edit().putString(key, json).apply()
    }

    fun getTasks(): List<Task> {
        val json = prefs.getString(key, null) ?: return emptyList()
        val type = object : TypeToken<List<Task>>() {}.type
        return gson.fromJson(json, type)
    }

    fun clearTasks() {
        prefs.edit().remove(key).apply()
    }
}
