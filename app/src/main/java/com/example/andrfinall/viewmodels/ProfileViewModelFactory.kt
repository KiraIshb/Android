package com.example.andrfinall.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.andrfinall.data.datastore.ProfileDataStore

class ProfileViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val dataStore = ProfileDataStore(context)
        return ProfileViewModel(dataStore) as T
    }
}