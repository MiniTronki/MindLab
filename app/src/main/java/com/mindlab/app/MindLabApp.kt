package com.mindlab.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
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
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            REMINDER_CHANNEL,
            "Recordatorio diario",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        channel.description = "Aviso diario para mantener tu racha de entrenamiento"
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    companion object {
        const val REMINDER_CHANNEL = "daily_reminder"
    }
}

/** Punto único donde se crean las dependencias. Las fases siguientes añaden aquí sus repositorios. */
class AppContainer(context: Context) {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val database = MindLabDatabase.build(context)

    val repository = ProgressRepository(database.resultDao())
    val settings = SettingsRepository(context)
    val feedback = FeedbackManager(context, settings, appScope)
}
