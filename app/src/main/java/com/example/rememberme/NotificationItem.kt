package com.example.rememberme

data class NotificationItem(
    val id: Int,
    val title: String,
    val time: String,
    val repeat: String,
    val tone: String,
    val iconRes: Int,
    val iconBgColor: Int,
    val isActive: Boolean,
    val intervalMinutes: Int = 0,
    val soundUri: String? = null
)