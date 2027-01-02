package com.ferhatozcelik.jetpackcomposetemplate.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Single instance for the whole app
val Context.watchedDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "watched_videos"
)

class WatchedVideosStore(private val context: Context) {

    private object Keys {
        val WATCHED_IDS = stringSetPreferencesKey("watched_ids")
    }

    // Emits the latest set of watched video IDs automatically
    val watchedIds: Flow<Set<String>> = context.watchedDataStore.data
        .map { prefs -> prefs[Keys.WATCHED_IDS] ?: emptySet() }

    suspend fun toggleWatched(videoId: String) {
        context.watchedDataStore.edit { prefs ->
            val current = prefs[Keys.WATCHED_IDS] ?: emptySet()
            prefs[Keys.WATCHED_IDS] = if (videoId in current) {
                current - videoId
            } else {
                current + videoId
            }
        }
    }

    suspend fun markWatched(videoId: String) {
        context.watchedDataStore.edit { prefs ->
            val current = prefs[Keys.WATCHED_IDS] ?: emptySet()
            prefs[Keys.WATCHED_IDS] = current + videoId
        }
    }
}
