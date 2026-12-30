package com.wateri.core.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * One structured value stored as a JSON string under [key]. A missing or unreadable value yields [default]
 * (so a corrupt entry can never crash the app); [update] is atomic thanks to `DataStore.edit`.
 */
class JsonPreference<T>(
    private val dataStore: DataStore<Preferences>,
    key: String,
    private val default: () -> T,
    private val encode: (T) -> String,
    private val decode: (String) -> T,
) {
    private val prefKey = stringPreferencesKey(key)

    val flow: Flow<T> = dataStore.data.map { read(it) }.distinctUntilChanged()

    suspend fun get(): T = flow.first()

    suspend fun update(transform: (T) -> T) {
        dataStore.edit { prefs -> prefs[prefKey] = encode(transform(read(prefs))) }
    }

    private fun read(prefs: Preferences): T =
        prefs[prefKey]?.let { runCatching { decode(it) }.getOrNull() } ?: default()
}
