package com.example.calculator

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class HistoryManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("calc_history", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveHistory(history: List<HistoryItem>) {
        val json = gson.toJson(history)
        prefs.edit().putString("history_list", json).apply()
    }

    fun loadHistory(): MutableList<HistoryItem> {
        val json = prefs.getString("history_list", null)
        return if (json == null) {
            mutableListOf()
        } else {
            val type = object : TypeToken<MutableList<HistoryItem>>() {}.type
            gson.fromJson(json, type)
        }
    }

    fun addItem(item: HistoryItem) {
        val list = loadHistory().toMutableList()
        list.add(0, item) // newest first
        if (list.size > 50) list.removeAt(list.size - 1) // keep last 50
        saveHistory(list)
    }

    fun clearHistory() {
        saveHistory(emptyList())
    }
}