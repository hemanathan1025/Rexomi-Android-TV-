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

data class RexomiProfile(
    val name: String,
    val avatarStyle: String,
    val avatarSeed: String,
)

object RexomiProfiles {
    private val profilesKey = stringPreferencesKey("profiles")
    private val activeProfileKey = stringPreferencesKey("active_profile")
    private val savedListsKey = stringPreferencesKey("profile_saved_lists")
    private val savedTypesKey = stringPreferencesKey("profile_saved_types")
    private val mutex = Mutex()
    private var isLoaded = false

    private val defaultProfiles = listOf(
        RexomiProfile("Profile 1", "cats", "profile-1"),
        RexomiProfile("Profile 2", "dogs", "profile-2"),
        RexomiProfile("Profile 3", "bears", "profile-3"),
    )

    val profiles = mutableStateListOf<RexomiProfile>().apply { addAll(defaultProfiles) }
    var activeProfile by mutableStateOf(defaultProfiles.first())
        private set
    private var savedLists by mutableStateOf<Map<String, List<String>>>(emptyMap())
    private var savedTypes by mutableStateOf<Map<String, Map<String, String>>>(emptyMap())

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
            savedLists = decodeSavedLists(preferences[savedListsKey].orEmpty())
            savedTypes = decodeSavedTypes(preferences[savedTypesKey].orEmpty())
            isLoaded = true
        }
    }

    suspend fun add(context: Context, name: String, avatarStyle: String, avatarSeed: String): RexomiProfile? = mutex.withLock {
        val cleanName = name.trim()
        val existing = profiles.firstOrNull { it.name.equals(cleanName, ignoreCase = true) }
        if (cleanName.isEmpty() || existing != null) return@withLock null

        val style = avatarStyle.takeIf { it in avatarStyles } ?: "cats"
        val profile = RexomiProfile(cleanName, style, avatarSeed.ifBlank { "$style-1" })
        profiles.add(profile)
        persist(context)
        profile
    }

    suspend fun update(
        context: Context,
        original: RexomiProfile,
        name: String,
        avatarStyle: String,
        avatarSeed: String,
    ): RexomiProfile? = mutex.withLock {
        val cleanName = name.trim()
        val existing = profiles.firstOrNull {
            it != original && it.name.equals(cleanName, ignoreCase = true)
        }
        if (cleanName.isEmpty() || existing != null) return@withLock null
        val index = profiles.indexOf(original)
        if (index < 0) return@withLock null

        val style = avatarStyle.takeIf { it in avatarStyles } ?: "cats"
        val updated = RexomiProfile(cleanName, style, avatarSeed.ifBlank { "$style-1" })
        profiles[index] = updated
        if (original.name != cleanName) {
            savedLists = savedLists.toMutableMap().apply {
                remove(original.name)?.let { put(cleanName, it) }
            }
            savedTypes = savedTypes.toMutableMap().apply {
                remove(original.name)?.let { put(cleanName, it) }
            }
        }
        if (activeProfile == original) activeProfile = updated
        persist(context)
        updated
    }

    suspend fun select(context: Context, profile: RexomiProfile) = mutex.withLock {
        if (profile in profiles) {
            activeProfile = profile
            persist(context)
        }
    }

    fun savedTitles(profileName: String = activeProfile.name): List<String> =
        savedLists[profileName].orEmpty()

    fun savedType(title: String, profileName: String = activeProfile.name): String =
        savedTypes[profileName]?.get(title) ?: if (title == "TV Show Title") "Shows" else "Movies"

    fun isSaved(title: String, profileName: String = activeProfile.name): Boolean =
        title in savedTitles(profileName)

    suspend fun toggleSavedTitle(context: Context, title: String, profileName: String = activeProfile.name, type: String = "Movies"): Boolean = mutex.withLock {
        val current = savedTitles(profileName)
        val updated = if (title in current) current - title else current + title
        val updatedTypes = savedTypes[profileName].orEmpty().toMutableMap()
        if (title in updated) updatedTypes[title] = type else updatedTypes.remove(title)
        savedLists = savedLists + (profileName to updated)
        savedTypes = savedTypes + (profileName to updatedTypes)
        persist(context)
        title in updated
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
                    put(
                        JSONObject()
                            .put("name", profile.name)
                            .put("avatarStyle", profile.avatarStyle)
                            .put("avatarSeed", profile.avatarSeed),
                    )
                }
            }.toString()
            preferences[activeProfileKey] = activeProfile.name
            preferences[savedListsKey] = JSONObject().apply {
                savedLists.forEach { (profileName, titles) ->
                    put(profileName, JSONArray(titles))
                }
            }.toString()
            preferences[savedTypesKey] = JSONObject().apply {
                savedTypes.forEach { (profileName, types) ->
                    put(profileName, JSONObject().apply {
                        types.forEach { (title, type) -> put(title, type) }
                    })
                }
            }.toString()
        }
    }

    private fun decodeSavedLists(json: String): Map<String, List<String>> = try {
        val objectValue = JSONObject(json)
        buildMap {
            val names = objectValue.keys()
            while (names.hasNext()) {
                val name = names.next()
                val titles = objectValue.optJSONArray(name) ?: continue
                put(name, buildList {
                    for (index in 0 until titles.length()) {
                        val title = titles.optString(index).trim()
                        if (title.isNotEmpty() && title !in this) add(title)
                    }
                })
            }
        }
    } catch (_: Exception) {
        emptyMap()
    }

    private fun decodeSavedTypes(json: String): Map<String, Map<String, String>> = try {
        val objectValue = JSONObject(json)
        buildMap {
            val profiles = objectValue.keys()
            while (profiles.hasNext()) {
                val profileName = profiles.next()
                val types = objectValue.optJSONObject(profileName) ?: continue
                put(profileName, buildMap {
                    val titles = types.keys()
                    while (titles.hasNext()) {
                        val title = titles.next().trim()
                        val type = types.optString(title)
                        if (title.isNotEmpty() && type in listOf("Movies", "Shows")) put(title, type)
                    }
                })
            }
        }
    } catch (_: Exception) {
        emptyMap()
    }

    private fun decodeProfiles(json: String): List<RexomiProfile> = try {
        val array = JSONArray(json)
        buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val name = item.optString("name").trim()
                if (name.isNotEmpty() && none { it.name.equals(name, ignoreCase = true) }) {
                    val legacyAvatar = item.optInt("avatar", index).coerceIn(0, 3)
                    val style = item.optString("avatarStyle")
                        .takeIf { it in avatarStyles }
                        ?: avatarStyles[legacyAvatar.coerceAtMost(avatarStyles.lastIndex)]
                    val seed = item.optString("avatarSeed").ifBlank { "profile-${legacyAvatar + 1}" }
                    add(RexomiProfile(name, style, seed))
                }
            }
        }
    } catch (_: Exception) {
        emptyList()
    }

    private val avatarStyles = listOf("cats", "dogs", "bears")
}
