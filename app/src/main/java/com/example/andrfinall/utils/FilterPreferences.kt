package com.example.andrfinall.utils

import android.content.Context
import android.content.SharedPreferences

class FilterPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("filters", Context.MODE_PRIVATE)

    var minRating: Float
        get() = prefs.getFloat("min_rating", 0f)
        set(value) = prefs.edit().putFloat("min_rating", value).apply()

    var durationType: String
        get() = prefs.getString("duration_type", "all") ?: "all"
        set(value) = prefs.edit().putString("duration_type", value).apply()

    fun clear() {
        prefs.edit().clear().apply()
    }
}