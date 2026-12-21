package com.kettlemax.app

import android.app.Application
import com.kettlemax.app.data.KettleMaxRepository
import com.kettlemax.app.data.local.KettleMaxDatabase
import com.kettlemax.app.data.preferences.UserPreferencesRepository
import com.kettlemax.app.notifications.ReminderScheduler

class KettleMaxApplication : Application() {
    lateinit var repository: KettleMaxRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val db = KettleMaxDatabase.getInstance(this)
        val prefs = UserPreferencesRepository(this)
        repository = KettleMaxRepository(db.dao(), prefs)
        ReminderScheduler.ensureChannel(this)
    }
}
