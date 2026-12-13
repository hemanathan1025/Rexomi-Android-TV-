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
import com.rexomi.tv.data.model.MediaItem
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

data class PlaybackProgress(
    val contentId: String,
    val title: String,
    val positionMs: Long,
    val durationMs: Long,
    val lastUpdated: Long = System.currentTimeMillis()
) {
    val progressFraction: Float
        get() = if (durationMs > 0) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f

    val isCompleted: Boolean
        get() = progressFraction >= 0.95f || (durationMs > 0 && durationMs - positionMs <= 4000L)

    val remainingMinutes: Int
        get() = ((durationMs - positionMs).coerceAtLeast(0L) / 60000L).toInt()
}

object RexomiProfiles {
    private val profilesKey = stringPreferencesKey("profiles")
    private val activeProfileKey = stringPreferencesKey("active_profile")
    private val savedListsKey = stringPreferencesKey("profile_saved_lists")
    private val savedTypesKey = stringPreferencesKey("profile_saved_types")
    private val savedMediaItemsKey = stringPreferencesKey("profile_saved_media_items")
    private val playbackProgressKey = stringPreferencesKey("profile_playback_progress")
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
    private var savedMediaItems by mutableStateOf<Map<String, Map<String, MediaItem>>>(emptyMap())
    private var playbackProgressMap by mutableStateOf<Map<String, Map<String, PlaybackProgress>>>(emptyMap())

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
            val legacyLists = decodeSavedLists(preferences[savedListsKey].orEmpty())
            val legacyTypes = decodeSavedTypes(preferences[savedTypesKey].orEmpty())
            val legacyItems = decodeSavedMediaItems(preferences[savedMediaItemsKey].orEmpty())
            savedLists = emptyMap()
            savedTypes = emptyMap()
            savedMediaItems = emptyMap()
            legacyLists.forEach { (profileName, entries) ->
                entries.forEach { storedKey ->
                    val type = legacyTypes[profileName]?.get(storedKey)
                        ?: storedKey.substringBefore(':').takeIf { it in listOf("Movies", "Shows") }
                        ?: "Movies"
                    val item = legacyItems[profileName]?.get(storedKey)
                    val key = when {
                        item != null -> mediaKey(item)
                        storedKey.startsWith("legacy:") || storedKey.startsWith("Movies:") || storedKey.startsWith("Shows:") -> storedKey
                        else -> legacyKey(type, storedKey)
                    }
                    savedLists = savedLists + (profileName to (savedLists[profileName].orEmpty() + key).distinct())
                    savedTypes = savedTypes + (profileName to (savedTypes[profileName].orEmpty() + (key to type)))
                    if (item != null) {
                        savedMediaItems = savedMediaItems + (profileName to (savedMediaItems[profileName].orEmpty() + (key to item)))
                    }
                }
            }
            playbackProgressMap = decodePlaybackProgress(preferences[playbackProgressKey].orEmpty())
            isLoaded = true
            if (legacyLists.isNotEmpty()) persist(context)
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
            playbackProgressMap = playbackProgressMap.toMutableMap().apply {
                remove(original.name)?.let { put(cleanName, it) }
            }
            savedMediaItems = savedMediaItems.toMutableMap().apply {
                remove(original.name)?.let { put(cleanName, it) }
            }
        }
        if (activeProfile == original) activeProfile = updated
        persist(context)
        updated
    }

    suspend fun select(context: Context, profile: RexomiProfile): Boolean = mutex.withLock {
        if (profile !in profiles) return@withLock false

        val previousProfile = activeProfile
        activeProfile = profile
        try {
            context.applicationContext.rexomiProfileDataStore.edit { preferences ->
                preferences[activeProfileKey] = profile.name
            }
            true
        } catch (_: IOException) {
            activeProfile = previousProfile
            false
        }
    }

    fun savedTitles(profileName: String = activeProfile.name): List<String> =
        savedKeys(profileName).map { key -> savedTitle(key, profileName) }

    fun savedTitle(key: String, profileName: String = activeProfile.name): String =
        savedMediaItem(key, profileName)?.title ?: legacyTitle(key)

    fun savedKeys(profileName: String = activeProfile.name): List<String> = savedLists[profileName].orEmpty()

    fun savedType(key: String, profileName: String = activeProfile.name): String =
        savedTypes[profileName]?.get(key) ?: key.substringBefore(':').takeIf { it in listOf("Movies", "Shows") } ?: "Movies"

    fun savedMediaItem(key: String, profileName: String = activeProfile.name): MediaItem? =
        savedMediaItems[profileName]?.get(key)

    fun savedItemsForDisplay(profileName: String = activeProfile.name): List<MediaItem> =
        savedKeys(profileName).mapNotNull { savedMediaItem(it, profileName) }

    fun isSaved(title: String, profileName: String = activeProfile.name): Boolean =
        title in savedTitles(profileName)

    fun isSaved(item: MediaItem, profileName: String = activeProfile.name): Boolean =
        mediaKey(item) in savedKeys(profileName)

    suspend fun toggleSavedTitle(
        context: Context,
        title: String,
        profileName: String = activeProfile.name,
        type: String = "Movies",
        mediaItem: MediaItem? = null,
    ): Boolean = mutex.withLock {
        val key = mediaItem?.let(::mediaKey) ?: legacyKey(type, title)
        val current = savedKeys(profileName)
        val updated = if (key in current) current - key else current + key
        val updatedTypes = savedTypes[profileName].orEmpty().toMutableMap()
        if (key in updated) updatedTypes[key] = type else updatedTypes.remove(key)
        val updatedMediaItems = savedMediaItems[profileName].orEmpty().toMutableMap()
        if (key in updated) {
            mediaItem?.let { updatedMediaItems[key] = it }
        } else {
            updatedMediaItems.remove(key)
        }
        savedLists = savedLists + (profileName to updated)
        savedTypes = savedTypes + (profileName to updatedTypes)
        savedMediaItems = savedMediaItems + (profileName to updatedMediaItems)
        persist(context)
        key in updated
    }

    suspend fun cacheSavedMediaItem(context: Context, profileName: String, key: String, item: MediaItem) = mutex.withLock {
        if (key !in savedKeys(profileName)) return@withLock
        val stableKey = mediaKey(item)
        savedLists = savedLists + (profileName to savedKeys(profileName).map { if (it == key) stableKey else it }.distinct())
        val updatedTypes = savedTypes[profileName].orEmpty().toMutableMap().apply { remove(key); put(stableKey, item.mediaType) }
        savedMediaItems = savedMediaItems + (
            profileName to savedMediaItems[profileName].orEmpty().toMutableMap().apply { remove(key); put(stableKey, item) }
        )
        savedTypes = savedTypes + (profileName to updatedTypes)
        persist(context)
    }

    private fun mediaKey(item: MediaItem) = "${item.mediaType}:${item.id}"
    private fun legacyKey(type: String, title: String) = "legacy:$type:$title"
    private fun legacyTitle(key: String) = if (key.startsWith("legacy:")) key.substringAfter("legacy:").substringAfter(':') else key.substringAfter(':', key)

    suspend fun savePlaybackProgress(
        context: Context,
        contentId: String,
        title: String,
        positionMs: Long,
        durationMs: Long,
        profileName: String = activeProfile.name
    ) = mutex.withLock {
        if (positionMs <= 0 || durationMs <= 0) return@withLock
        val currentProfileMap = playbackProgressMap[profileName].orEmpty().toMutableMap()
        val progress = PlaybackProgress(contentId, title, positionMs, durationMs, System.currentTimeMillis())
        currentProfileMap[contentId] = progress
        playbackProgressMap = playbackProgressMap + (profileName to currentProfileMap)
        persist(context)
    }

    fun getPlaybackProgress(contentId: String, profileName: String = activeProfile.name): PlaybackProgress? =
        playbackProgressMap[profileName]?.get(contentId)

    fun continueWatchingList(profileName: String = activeProfile.name): List<PlaybackProgress> =
        playbackProgressMap[profileName].orEmpty().values
            .filter { !it.isCompleted && it.positionMs > 2000L }
            .sortedByDescending { it.lastUpdated }

    fun avatarColor(index: Int): Color = when (index) {
        1 -> Color(0xFF465B68)
        2 -> Color(0xFF665642)
        3 -> Color(0xFF5B4F68)
        else -> Color(0xFF526652)
    }

    fun avatarName(index: Int): String = when (index.coerceIn(0, 3)) {
        1 -> "Cats"
        2 -> "Dogs"
        3 -> "Bears"
        else -> "Sprouts"
    }

    fun avatarStyle(index: Int): String = avatarName(index).lowercase()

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
            preferences[savedMediaItemsKey] = JSONObject().apply {
                savedMediaItems.forEach { (profileName, items) ->
                    put(profileName, JSONObject().apply {
                        items.forEach { (title, item) ->
                            put(title, JSONObject()
                                .put("id", item.id)
                                .put("title", item.title)
                                .put("overview", item.overview)
                                .put("posterUrl", item.posterUrl)
                                .put("backdropUrl", item.backdropUrl)
                                .put("rating", item.rating)
                                .put("releaseYear", item.releaseYear)
                                .put("mediaType", item.mediaType)
                                .put("durationOrMeta", item.durationOrMeta)
                                .put("genres", JSONArray(item.genres)))
                        }
                    })
                }
            }.toString()
            preferences[playbackProgressKey] = JSONObject().apply {
                playbackProgressMap.forEach { (profileName, map) ->
                    put(profileName, JSONObject().apply {
                        map.forEach { (contentId, item) ->
                            put(contentId, JSONObject().apply {
                                put("contentId", item.contentId)
                                put("title", item.title)
                                put("positionMs", item.positionMs)
                                put("durationMs", item.durationMs)
                                put("lastUpdated", item.lastUpdated)
                            })
                        }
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

    private fun decodeSavedMediaItems(json: String): Map<String, Map<String, MediaItem>> = try {
        val root = JSONObject(json)
        buildMap {
            val profileNames = root.keys()
            while (profileNames.hasNext()) {
                val profileName = profileNames.next()
                val items = root.optJSONObject(profileName) ?: continue
                put(profileName, buildMap {
                    val titles = items.keys()
                    while (titles.hasNext()) {
                        val title = titles.next()
                        val item = items.optJSONObject(title) ?: continue
                        put(title, MediaItem(
                            id = item.optString("id", title),
                            title = item.optString("title", title),
                            overview = item.optString("overview"),
                            posterUrl = item.optString("posterUrl").takeIf(String::isNotBlank),
                            backdropUrl = item.optString("backdropUrl").takeIf(String::isNotBlank),
                            rating = item.optDouble("rating", 0.0),
                            releaseYear = item.optString("releaseYear"),
                            mediaType = item.optString("mediaType", "Movies"),
                            durationOrMeta = item.optString("durationOrMeta"),
                            genres = item.optJSONArray("genres")?.let { array ->
                                buildList { for (index in 0 until array.length()) add(array.optString(index)) }
                            }.orEmpty(),
                        ))
                    }
                })
            }
        }
    } catch (_: Exception) {
        emptyMap()
    }

    private fun decodePlaybackProgress(json: String): Map<String, Map<String, PlaybackProgress>> = try {
        val root = JSONObject(json)
        buildMap {
            val profiles = root.keys()
            while (profiles.hasNext()) {
                val profileName = profiles.next()
                val mapObj = root.optJSONObject(profileName) ?: continue
                put(profileName, buildMap {
                    val contentIds = mapObj.keys()
                    while (contentIds.hasNext()) {
                        val contentId = contentIds.next()
                        val item = mapObj.optJSONObject(contentId) ?: continue
                        put(
                            contentId,
                            PlaybackProgress(
                                contentId = item.optString("contentId", contentId),
                                title = item.optString("title", "Title"),
                                positionMs = item.optLong("positionMs", 0L),
                                durationMs = item.optLong("durationMs", 0L),
                                lastUpdated = item.optLong("lastUpdated", 0L)
                            )
                        )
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
