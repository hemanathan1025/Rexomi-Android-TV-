package com.rexomi.tv.core.profile

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

private val Context.rexomiProfileDataStore by preferencesDataStore(name = "rexomi_profiles")

data class RexomiProfile(val name: String, val avatarIndex: Int)

object RexomiProfiles {
    private val profilesKey = stringPreferencesKey("profiles")
    private val activeProfileKey = stringPreferencesKey("active_profile")
    private val mutex = Mutex()
    private var isLoaded = false

    private val defaultProfiles = listOf(
        RexomiProfile("Profile 1", 0),
        RexomiProfile("Profile 2", 1),
        RexomiProfile("Profile 3", 2),
    )

    val profiles = mutableStateListOf<RexomiProfile>().apply { addAll(defaultProfiles) }
    var activeProfile by mutableStateOf(defaultProfiles.first())
        private set

    suspend fun load(context: Context) = mutex.withLock {
        if (!isLoaded) {
            val preferences = try {
                context.applicationContext.rexomiProfileDataStore.data.first()
            } catch (_: IOException) {
                emptyPreferences()
            }
            val storedProfiles = decodeProfiles(preferences[profilesKey].orEmpty())
            val restoredProfiles = storedProfiles.ifEmpty { defaultProfiles }
            profiles.clear()
            profiles.addAll(restoredProfiles)
            activeProfile = restoredProfiles.firstOrNull {
                it.name == preferences[activeProfileKey]
            } ?: restoredProfiles.first()
            isLoaded = true
        }
    }

    suspend fun add(context: Context, name: String, avatarIndex: Int): RexomiProfile? = mutex.withLock {
        val cleanName = name.trim()
        val existing = profiles.firstOrNull { it.name.equals(cleanName, ignoreCase = true) }
        if (cleanName.isEmpty() || existing != null) return@withLock null

        val profile = RexomiProfile(cleanName, avatarIndex.coerceIn(0, 3))
        profiles.add(profile)
        persist(context)
        profile
    }

    suspend fun select(context: Context, profile: RexomiProfile) = mutex.withLock {
        if (profile in profiles) {
            activeProfile = profile
            persist(context)
        }
    }

    fun avatarColor(index: Int): Color = when (index) {
        1 -> Color(0xFF465B68)
        2 -> Color(0xFF665642)
        3 -> Color(0xFF5B4F68)
        else -> Color(0xFF526652)
    }

    private suspend fun persist(context: Context) {
        context.applicationContext.rexomiProfileDataStore.edit { preferences ->
            preferences[profilesKey] = JSONArray().apply {
                profiles.forEach { profile ->
                    put(JSONObject().put("name", profile.name).put("avatar", profile.avatarIndex))
                }
            }.toString()
            preferences[activeProfileKey] = activeProfile.name
        }
    }

    private fun decodeProfiles(json: String): List<RexomiProfile> = try {
        val array = JSONArray(json)
        buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val name = item.optString("name").trim()
                if (name.isNotEmpty() && none { it.name.equals(name, ignoreCase = true) }) {
                    add(RexomiProfile(name, item.optInt("avatar", 0).coerceIn(0, 3)))
                }
            }
        }
    } catch (_: Exception) {
        emptyList()
    }
}
