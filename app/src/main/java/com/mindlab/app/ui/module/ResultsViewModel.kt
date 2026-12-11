package com.mindlab.app.ui.module

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mindlab.app.MindLabApp
import com.mindlab.app.data.ExerciseResult
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class ResultsViewModel(app: Application) : AndroidViewModel(app) {
    private val container = (app as MindLabApp).container

    val results: StateFlow<List<ExerciseResult>> = container.repository.results
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
