package com.dakar.thunder.core.theme

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ThemePreferenceRepositoryTest {
    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun newDataStore(): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            produceFile = { File(tempFolder.root, "test.preferences_pb") },
        )

    @Test
    fun `defaults to System when nothing has been set`() =
        runTest {
            val repository = ThemePreferenceRepository(newDataStore())

            assertEquals(ThemeMode.SYSTEM, repository.observeThemeMode().first())
        }

    @Test
    fun `setThemeMode persists and is reflected by subsequent reads`() =
        runTest {
            val repository = ThemePreferenceRepository(newDataStore())

            repository.setThemeMode(ThemeMode.DARK)

            assertEquals(ThemeMode.DARK, repository.observeThemeMode().first())
        }

    @Test
    fun `theme mode persists across repository instances backed by the same DataStore`() =
        runTest {
            val dataStore = newDataStore()
            ThemePreferenceRepository(dataStore).setThemeMode(ThemeMode.LIGHT)

            val reloaded = ThemePreferenceRepository(dataStore).observeThemeMode().first()

            assertEquals(ThemeMode.LIGHT, reloaded)
        }
}
