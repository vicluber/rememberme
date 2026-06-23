package com.example.rememberme

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class NotificationRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("notifications_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveNotification(item: NotificationItem) {
        val items = getNotifications().toMutableList()
        val index = items.indexOfFirst { it.id == item.id }
        if (index != -1) {
            items[index] = item
        } else {
            items.add(item)
        }
        saveAll(items)
    }

    fun getNotifications(): List<NotificationItem> {
        val json = prefs.getString("notifications_list", null) ?: return emptyList()
        val type = object : TypeToken<List<NotificationItem>>() {}.type
        return gson.fromJson(json, type)
    }
    
    fun getNotification(id: Int): NotificationItem? {
        return getNotifications().find { it.id == id }
    }
    
    fun deleteNotification(id: Int) {
        val items = getNotifications().filter { it.id != id }
        saveAll(items)
    }

    private fun saveAll(items: List<NotificationItem>) {
        val json = gson.toJson(items)
        prefs.edit().putString("notifications_list", json).apply()
    }
}