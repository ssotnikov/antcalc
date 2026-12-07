package local.antenna.calculator.data

import androidx.datastore.core.okio.OkioSerializer
import androidx.datastore.core.okio.OkioStorage
import okio.BufferedSink
import okio.BufferedSource
import okio.FileSystem
import okio.Path.Companion.toPath
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesFileSerializer
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class HandbookBookmarkRepositoryTest {
    @get:Rule val folder = TemporaryFolder()

    @Test fun savesNewestFirstAndPersistsRemovalAcrossReopens() = runBlocking {
        withTimeout(10_000) {
            val file = folder.root.resolve("handbook-bookmarks.preferences_pb")
            val firstSession = SupervisorJob()
            try {
                val repository = repository(file, CoroutineScope(firstSession + Dispatchers.IO))
                assertEquals(emptyList<String>(), repository.bookmarks.first())
                assertTrue(repository.setSaved("dipole", true))
                assertTrue(repository.setSaved("ground-plane", true))
                assertFalse(repository.setSaved("dipole", true))
            } finally {
                firstSession.cancelAndJoin()
            }

            val secondSession = SupervisorJob()
            try {
                val repository = repository(file, CoroutineScope(secondSession + Dispatchers.IO))
                assertEquals(listOf("ground-plane", "dipole"), repository.bookmarks.first())
                assertTrue(repository.setSaved("dipole", false))
                assertFalse(repository.setSaved("dipole", false))
            } finally {
                secondSession.cancelAndJoin()
            }

            val thirdSession = SupervisorJob()
            try {
                val repository = repository(file, CoroutineScope(thirdSession + Dispatchers.IO))
                assertEquals(listOf("ground-plane"), repository.bookmarks.first())
            } finally {
                thirdSession.cancelAndJoin()
            }
        }
    }
    @Test fun groupedBookmarksPreserveVariantAndUndoLegacyDuplicatesInOrder() = runBlocking {
        withTimeout(10_000) {
            val session = SupervisorJob()
            try {
                val repository = repository(folder.root.resolve("grouped.preferences_pb"), CoroutineScope(session + Dispatchers.IO))
                val group = setOf("t2fd", "vertical-t2fd")
                assertTrue(repository.saveVariant("t2fd", group))
                assertFalse(repository.saveVariant("vertical-t2fd", group))
                assertTrue(repository.setSaved("dipole", true))
                assertTrue(repository.setSaved("vertical-t2fd", true))
                val legacyOrder = listOf("vertical-t2fd", "dipole", "t2fd")
                assertEquals(legacyOrder, repository.bookmarks.first())

                val removed = repository.removeSaved(group)
                assertEquals(listOf("dipole"), repository.bookmarks.first())
                assertTrue(repository.removeSaved(group).isEmpty())
                assertTrue(repository.restoreSaved(removed))
                assertFalse(repository.restoreSaved(removed))
                assertEquals(legacyOrder, repository.bookmarks.first())
            } finally {
                session.cancelAndJoin()
            }
        }
    }

    private fun repository(file: File, scope: CoroutineScope) =
        HandbookBookmarkRepository(file, scope, atomicPreferencesTestStorage(file))
}

// Windows File.renameTo cannot replace an existing target. Use DataStore's Okio backend
// for repeated writes on the JVM while retaining the Android Preferences serializer.
internal fun atomicPreferencesTestStorage(file: File) =
    OkioStorage(FileSystem.SYSTEM, object : OkioSerializer<Preferences> {
        override val defaultValue: Preferences = emptyPreferences()
        override suspend fun readFrom(source: BufferedSource) = PreferencesFileSerializer.readFrom(source.inputStream())
        override suspend fun writeTo(t: Preferences, sink: BufferedSink) =
            PreferencesFileSerializer.writeTo(t, sink.outputStream())
    }) { file.absolutePath.toPath() }
