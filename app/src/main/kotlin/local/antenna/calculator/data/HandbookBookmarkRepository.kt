package local.antenna.calculator.data

import androidx.datastore.core.FileStorage
import androidx.datastore.core.Storage
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesFileSerializer
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.plus
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.File
import java.io.IOException

internal class HandbookBookmarkRepository(
    file: File,
    scope: CoroutineScope,
    storage: Storage<Preferences> = FileStorage(PreferencesFileSerializer) { file },
) {
    private val store = PreferenceDataStoreFactory.create(
        storage = storage,
        scope = scope + Dispatchers.IO,
    )

    val bookmarks = store.data.map { decode(it[antennaIds]) }.catch { error ->
        if (error is IOException) emit(emptyList()) else throw error
    }

    suspend fun setSaved(id: String, saved: Boolean): Boolean {
        var changed = false
        store.edit { preferences ->
            val ids = decode(preferences[antennaIds])
            changed = (id in ids) != saved
            if (changed) {
                val updated = if (saved) listOf(id) + ids else ids - id
                preferences[antennaIds] = updated.joinToString(",")
            }
        }
        return changed
    }

    private fun decode(value: String?): List<String> =
        value?.takeIf { it.isNotEmpty() }?.split(',').orEmpty()

    private companion object {
        val antennaIds = stringPreferencesKey("antenna_ids")
    }
}
