package com.kettlemax.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.kettlemax.app.domain.model.FitnessLevel
import com.kettlemax.app.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.kettleMaxDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "kettle_max_prefs"
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val DEFAULT_WEIGHT_KG = intPreferencesKey("default_weight_kg")
        val LEVEL = stringPreferencesKey("level")
        val PREFERRED_DURATION = intPreferencesKey("preferred_duration")
        val ACTIVE_PROGRAM_ID = stringPreferencesKey("active_program_id")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val VOICE_COACH = booleanPreferencesKey("voice_coach")
        val BEEPS = booleanPreferencesKey("beeps")
        val SHOKZ_AUDIO = booleanPreferencesKey("shokz_audio")
        val SHOKZ_VOLUME_CTRL = booleanPreferencesKey("shokz_volume_ctrl")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val REMINDER_DAYS = stringPreferencesKey("reminder_days")
    }

    val userProfileFlow: Flow<UserProfile> = context.kettleMaxDataStore.data.map { prefs ->
        val levelName = prefs[Keys.LEVEL] ?: FitnessLevel.BEGINNER.name
        val parsedLevel = runCatching { FitnessLevel.valueOf(levelName) }.getOrDefault(FitnessLevel.BEGINNER)
        val daysCsv = prefs[Keys.REMINDER_DAYS] ?: "1,3,5"
        val parsedDays = daysCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.ifEmpty { listOf(1, 3, 5) }

        UserProfile(
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            defaultWeightKg = prefs[Keys.DEFAULT_WEIGHT_KG] ?: 12,
            level = parsedLevel,
            preferredDurationMin = prefs[Keys.PREFERRED_DURATION] ?: 20,
            activeProgramId = prefs[Keys.ACTIVE_PROGRAM_ID] ?: "prog_beginner_foundations",
            darkTheme = prefs[Keys.DARK_THEME] ?: true,
            voiceCoachEnabled = prefs[Keys.VOICE_COACH] ?: true,
            beepsEnabled = prefs[Keys.BEEPS] ?: true,
            shokzAudioMode = prefs[Keys.SHOKZ_AUDIO] ?: true,
            shokzVolumeButtonControl = prefs[Keys.SHOKZ_VOLUME_CTRL] ?: true,
            remindersEnabled = prefs[Keys.REMINDERS_ENABLED] ?: false,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 18,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 30,
            reminderDays = parsedDays
        )
    }

    suspend fun getProfile(): UserProfile = userProfileFlow.first()

    suspend fun saveProfile(profile: UserProfile) {
        context.kettleMaxDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_DONE] = profile.onboardingCompleted
            prefs[Keys.DEFAULT_WEIGHT_KG] = profile.defaultWeightKg
            prefs[Keys.LEVEL] = profile.level.name
            prefs[Keys.PREFERRED_DURATION] = profile.preferredDurationMin
            prefs[Keys.ACTIVE_PROGRAM_ID] = profile.activeProgramId
            prefs[Keys.DARK_THEME] = profile.darkTheme
            prefs[Keys.VOICE_COACH] = profile.voiceCoachEnabled
            prefs[Keys.BEEPS] = profile.beepsEnabled
            prefs[Keys.SHOKZ_AUDIO] = profile.shokzAudioMode
            prefs[Keys.SHOKZ_VOLUME_CTRL] = profile.shokzVolumeButtonControl
            prefs[Keys.REMINDERS_ENABLED] = profile.remindersEnabled
            prefs[Keys.REMINDER_HOUR] = profile.reminderHour
            prefs[Keys.REMINDER_MINUTE] = profile.reminderMinute
            prefs[Keys.REMINDER_DAYS] = profile.reminderDays.distinct().sorted().joinToString(",")
        }
    }

    suspend fun updateProfile(transform: (UserProfile) -> UserProfile) {
        val current = getProfile()
        saveProfile(transform(current))
    }
}
