package com.mindlab.app

import android.app.Application
import android.content.Context
import com.mindlab.app.data.FeedbackManager
import com.mindlab.app.data.MindLabDatabase
import com.mindlab.app.data.ProgressRepository
import com.mindlab.app.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class MindLabApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

/** Punto único donde se crean las dependencias. Las fases siguientes añaden aquí sus repositorios. */
class AppContainer(context: Context) {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val database = MindLabDatabase.build(context)

    val repository = ProgressRepository(database.resultDao())
    val settings = SettingsRepository(context)
    val feedback = FeedbackManager(context, settings, appScope)
}
