package com.dakar.thunder.core.token

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class UserTokenRepositoryTest {
    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun newDataStore(): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            produceFile = { File(tempFolder.root, "test.preferences_pb") },
        )

    @Test
    fun `token is generated once and repeated reads return the same value`() =
        runTest {
            val repository = UserTokenRepository(newDataStore())

            val first = repository.getToken()
            val second = repository.getToken()

            assertEquals(first, second)
        }

    @Test
    fun `token persists across repository instances backed by the same DataStore`() =
        runTest {
            val dataStore = newDataStore()
            val original = UserTokenRepository(dataStore).getToken()

            val reloaded = UserTokenRepository(dataStore).getToken()

            assertEquals(original, reloaded)
        }
}
