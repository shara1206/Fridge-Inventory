package com.sharawang.fridge.data.names

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.sharawang.fridge.data.local.Store
import kotlinx.coroutines.flow.first

private val Context.nameStore: DataStore<Preferences> by preferencesDataStore(name = "item_names")

/**
 * Where [NameMemory] lives on the phone: one DataStore entry per remembered line, keyed by
 * `STORE|RECEIPT NAME`. Kept out of Room because it is a lookup table, not inventory, and a
 * schema migration for it would buy nothing.
 */
class NameMemoryRepository(private val context: Context) {

    suspend fun all(): Map<String, String> = context.nameStore.data.first().toNameMap()

    suspend fun learn(store: Store, lines: List<Pair<String, String>>) {
        context.nameStore.edit { prefs ->
            prefs.replaceWith(NameMemory.learn(prefs.toNameMap(), store, lines))
        }
    }

    /** Backup import. [replace] drops what is here first; a merge keeps this phone's names. */
    suspend fun import(names: List<RememberedName>, replace: Boolean) {
        val incoming = NameMemory.fromList(names)
        context.nameStore.edit { prefs ->
            prefs.replaceWith(if (replace) incoming else incoming + prefs.toNameMap())
        }
    }

    private fun Preferences.toNameMap(): Map<String, String> =
        asMap().entries.mapNotNull { (key, value) -> (value as? String)?.let { key.name to it } }
            .toMap()

    private fun MutablePreferences.replaceWith(map: Map<String, String>) {
        clear()
        map.forEach { (key, value) -> this[stringPreferencesKey(key)] = value }
    }
}
