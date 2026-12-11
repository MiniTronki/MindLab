package com.mindlab.app.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mindlab.app.MindLabApp
import com.mindlab.app.data.HomeStats
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(app: Application) : AndroidViewModel(app) {
    private val container = (app as MindLabApp).container

    val stats: StateFlow<HomeStats?> = container.repository.homeStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
}
