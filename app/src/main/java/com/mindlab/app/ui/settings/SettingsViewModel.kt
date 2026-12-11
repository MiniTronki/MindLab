package com.mindlab.app.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mindlab.app.MindLabApp
import com.mindlab.app.data.AppSettings
import com.mindlab.app.data.Difficulty
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(app: Application) : AndroidViewModel(app) {
    private val container = (app as MindLabApp).container

    val settings: StateFlow<AppSettings> = container.settings.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    fun setSound(enabled: Boolean) {
        viewModelScope.launch { container.settings.setSound(enabled) }
        if (enabled) container.feedback.previewSound()
    }

    fun setVibration(enabled: Boolean) {
        viewModelScope.launch { container.settings.setVibration(enabled) }
        if (enabled) container.feedback.previewVibration()
    }

    fun setDifficulty(value: Difficulty) {
        viewModelScope.launch { container.settings.setDifficulty(value) }
    }

    fun resetProgress(onDone: () -> Unit) {
        viewModelScope.launch {
            container.repository.resetAll()
            onDone()
        }
    }
}
