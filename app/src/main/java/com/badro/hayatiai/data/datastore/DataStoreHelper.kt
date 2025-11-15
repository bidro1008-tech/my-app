package com.badro.hayatiai.data.datastore

import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import com.badro.hayatiai.data.model.Routine

// تهيئة DataStore باسم "routine_prefs"
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "routine_prefs")

object DataStoreHelper {

    private val USER_NAME_KEY = stringPreferencesKey("user_name")
    private val LOCALE_KEY = stringPreferencesKey("app_locale")
    private val ROUTINE_JSON_KEY = stringPreferencesKey("routine_json")

    private val START_TIME_KEY = stringPreferencesKey("start_time")
    private val END_TIME_KEY = stringPreferencesKey("end_time")

    // المفتاح الخاص بمعرفة ما إذا تم عرض شاشة Onboarding
    private val ONBOARDING_SEEN_KEY = stringPreferencesKey("onboarding_seen")

    // تخزين اسم المستخدم
    suspend fun setUserName(context: Context, name: String) {
        context.dataStore.edit { preferences: MutablePreferences ->
            preferences[USER_NAME_KEY] = name
        }
    }

    // استرجاع اسم المستخدم
    suspend fun getUserName(context: Context): String? {
        return context.dataStore.data
            .map { preferences -> preferences[USER_NAME_KEY] }
            .first()
    }

    // تخزين اللغة
    suspend fun setAppLocale(context: Context, langTag: String) {
        context.dataStore.edit { preferences: MutablePreferences ->
            preferences[LOCALE_KEY] = langTag
        }
    }

    // استرجاع اللغة
    suspend fun getAppLocale(context: Context): String? {
        return context.dataStore.data
            .map { preferences -> preferences[LOCALE_KEY] }
            .first()
    }

    // تخزين كائن روتين (Routine) بصيغة JSON
    suspend fun saveRoutineObject(context: Context, routine: Routine) {
        val jsonString = Json.encodeToString(routine)
        context.dataStore.edit { preferences: MutablePreferences ->
            preferences[ROUTINE_JSON_KEY] = jsonString
        }
    }

    // استرجاع كائن روتين (Routine)
    suspend fun getRoutineObject(context: Context): Routine? {
        val jsonString = context.dataStore.data
            .map { preferences -> preferences[ROUTINE_JSON_KEY] }
            .first()

        return jsonString?.let {
            try {
                Json.decodeFromString<Routine>(it)
            } catch (_: Exception) {
                null
            }
        }
    }

    // تخزين وقت الروتين
    suspend fun saveRoutineTime(context: Context, key: String, time: String) {
        val dataStoreKey = stringPreferencesKey(key)
        context.dataStore.edit { preferences: MutablePreferences ->
            preferences[dataStoreKey] = time
        }
    }

    // استرجاع وقت الروتين
    suspend fun getRoutineTime(context: Context, key: String): String? {
        val dataStoreKey = stringPreferencesKey(key)
        return context.dataStore.data
            .map { preferences -> preferences[dataStoreKey] }
            .first()
    }

    // تخزين حالة عرض شاشة Onboarding
    suspend fun setOnboardingSeen(context: Context, seen: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[ONBOARDING_SEEN_KEY] = seen.toString()
        }
    }

    // التحقق من حالة عرض شاشة Onboarding
    suspend fun isOnboardingSeen(context: Context): Boolean {
        val value = context.dataStore.data
            .map { preferences -> preferences[ONBOARDING_SEEN_KEY] }
            .first()

        return value?.toBooleanStrictOrNull() ?: false
    }
}
