package com.example

import android.app.Application
import com.example.audio.AmbientMusicPlayer
import com.example.data.ShayariDatabase
import com.example.data.ShayariRepository
import com.example.data.UserPreferencesRepository
import com.example.notifications.DailyShayariNotificationManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ShayariApp : Application() {

    lateinit var repository: ShayariRepository
        private set

    lateinit var preferences: UserPreferencesRepository
        private set

    lateinit var musicPlayer: AmbientMusicPlayer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        val database = ShayariDatabase.getInstance(this)
        repository = ShayariRepository(database.shayariDao(), applicationContext)
        preferences = UserPreferencesRepository(this)
        musicPlayer = AmbientMusicPlayer()

        DailyShayariNotificationManager.createNotificationChannel(this)

        appScope.launch {
            repository.ensureSeeded()
        }
    }
}
