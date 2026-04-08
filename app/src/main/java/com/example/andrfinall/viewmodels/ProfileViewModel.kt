package com.example.andrfinall.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.andrfinall.data.datastore.Profile
import com.example.andrfinall.data.datastore.ProfileDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val profileDataStore: ProfileDataStore
) : ViewModel() {

    private val _profile = MutableStateFlow(Profile())
    val profile: StateFlow<Profile> = _profile.asStateFlow()

    init {
        viewModelScope.launch {
            profileDataStore.profileFlow.collect { profile ->
                _profile.value = profile
            }
        }
    }

    fun updateProfile(profile: Profile) {
        viewModelScope.launch {
            profileDataStore.updateProfile(profile)
        }
    }
}