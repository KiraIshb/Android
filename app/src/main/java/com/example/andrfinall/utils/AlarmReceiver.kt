package com.example.andrfinall.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.andrfinall.data.datastore.ProfileDataStore
import com.example.andrfinall.utils.NotificationHelper
import kotlinx.coroutines.runBlocking

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        android.util.Log.d("AlarmReceiver", "onReceive ВЫЗВАН!")
        val userName = intent.getStringExtra("user_name") ?: "Студент"
        val time = intent.getStringExtra("time") ?: ""

        val notificationHelper = NotificationHelper(context)
        notificationHelper.showNotification(userName, time)
    }
}