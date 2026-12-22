package com.kettlemax.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.kettlemax.app.domain.model.FitnessLevel
import com.kettlemax.app.domain.model.PlateInventory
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
        val DEFAULT_WEIGHT_EXACT = doublePreferencesKey("default_weight_exact")
        val ADJUSTABLE_KB_MODE = booleanPreferencesKey("adjustable_kb_mode")
        val PLATES_2KG = intPreferencesKey("plates_2kg")
        val PLATES_1KG = intPreferencesKey("plates_1kg")
        val PLATES_05KG = intPreferencesKey("plates_05kg")
        val TWO_BLOCK_MODE = booleanPreferencesKey("two_block_mode")
        val LEVEL = stringPreferencesKey("level")
        val PREFERRED_DURATION = intPreferencesKey("preferred_duration")
        val ACTIVE_PROGRAM_ID = stringPreferencesKey("active_program_id")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val VOICE_COACH = booleanPreferencesKey("voice_coach")
        val BEEPS = booleanPreferencesKey("beeps")
        val PREFERRED_VOICE = stringPreferencesKey("preferred_voice_name")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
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
        val exactWeight = prefs[Keys.DEFAULT_WEIGHT_EXACT] ?: (prefs[Keys.DEFAULT_WEIGHT_KG] ?: 12).toDouble()

        UserProfile(
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            defaultWeightKg = exactWeight,
            adjustableKbMode = prefs[Keys.ADJUSTABLE_KB_MODE] ?: true,
            plateInventory = PlateInventory(
                plates2kg = prefs[Keys.PLATES_2KG] ?: 0,
                plates1kg = prefs[Keys.PLATES_1KG] ?: 0,
                plates05kg = prefs[Keys.PLATES_05KG] ?: 0
            ),
            twoBlockModeEnabled = prefs[Keys.TWO_BLOCK_MODE] ?: true,
            level = parsedLevel,
            preferredDurationMin = prefs[Keys.PREFERRED_DURATION] ?: 20,
            activeProgramId = prefs[Keys.ACTIVE_PROGRAM_ID] ?: "prog_beginner_foundations",
            darkTheme = prefs[Keys.DARK_THEME] ?: true,
            voiceCoachEnabled = prefs[Keys.VOICE_COACH] ?: true,
            beepsEnabled = prefs[Keys.BEEPS] ?: true,
            preferredVoiceName = prefs[Keys.PREFERRED_VOICE]?.takeIf { it.isNotBlank() },
            speechRate = prefs[Keys.SPEECH_RATE] ?: 0.98f,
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
            prefs[Keys.DEFAULT_WEIGHT_KG] = profile.defaultWeightKg.toInt()
            prefs[Keys.DEFAULT_WEIGHT_EXACT] = profile.defaultWeightKg
            prefs[Keys.ADJUSTABLE_KB_MODE] = profile.adjustableKbMode
            prefs[Keys.PLATES_2KG] = profile.plateInventory.plates2kg
            prefs[Keys.PLATES_1KG] = profile.plateInventory.plates1kg
            prefs[Keys.PLATES_05KG] = profile.plateInventory.plates05kg
            prefs[Keys.TWO_BLOCK_MODE] = profile.twoBlockModeEnabled
            prefs[Keys.LEVEL] = profile.level.name
            prefs[Keys.PREFERRED_DURATION] = profile.preferredDurationMin
            prefs[Keys.ACTIVE_PROGRAM_ID] = profile.activeProgramId
            prefs[Keys.DARK_THEME] = profile.darkTheme
            prefs[Keys.VOICE_COACH] = profile.voiceCoachEnabled
            prefs[Keys.BEEPS] = profile.beepsEnabled
            prefs[Keys.PREFERRED_VOICE] = profile.preferredVoiceName.orEmpty()
            prefs[Keys.SPEECH_RATE] = profile.speechRate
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
