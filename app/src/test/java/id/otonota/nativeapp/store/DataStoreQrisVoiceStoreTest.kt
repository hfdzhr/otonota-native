package id.otonota.nativeapp.store

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import id.otonota.nativeapp.domain.QrisVoiceSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStoreQrisVoiceStoreTest {
    @get:Rule val temporaryFolder = TemporaryFolder()

    @Test
    fun `missing preference defaults to disabled`() = runTest {
        val store = DataStoreQrisVoiceStore(newDataStore())

        assertEquals(QrisVoiceSettings(enabled = false, autoBoostVolume = false), store.settings.first())
        assertFalse(store.settings.first().enabled)
        assertFalse(store.settings.first().autoBoostVolume)
    }

    @Test
    fun `setAutoBoostVolume persists across new store instances`() = runTest {
        val file = temporaryFolder.root.resolve("otonota_qris_voice_boost_persist.preferences_pb")
        val firstJob = Job()
        val firstScope = CoroutineScope(Dispatchers.IO + firstJob)
        val firstStore = DataStoreQrisVoiceStore(
            PreferenceDataStoreFactory.create(scope = firstScope, produceFile = { file }),
        )

        firstStore.setAutoBoostVolume(true)
        assertTrue(firstStore.settings.first().autoBoostVolume)
        assertFalse(firstStore.settings.first().enabled)
        firstJob.cancelAndJoin()

        val reopenedStore = DataStoreQrisVoiceStore(
            PreferenceDataStoreFactory.create(scope = backgroundScope, produceFile = { file }),
        )
        assertTrue(reopenedStore.settings.first().autoBoostVolume)
        assertFalse(reopenedStore.settings.first().enabled)
    }

    @Test
    fun `setEnabled persists across new store instances`() = runTest {
        val file = temporaryFolder.root.resolve("otonota_qris_voice_persist.preferences_pb")
        val firstJob = Job()
        val firstScope = CoroutineScope(Dispatchers.IO + firstJob)
        val firstStore = DataStoreQrisVoiceStore(
            PreferenceDataStoreFactory.create(scope = firstScope, produceFile = { file }),
        )

        firstStore.setEnabled(true)
        assertTrue(firstStore.settings.first().enabled)
        firstJob.cancelAndJoin()

        val reopenedStore = DataStoreQrisVoiceStore(
            PreferenceDataStoreFactory.create(scope = backgroundScope, produceFile = { file }),
        )
        assertTrue(reopenedStore.settings.first().enabled)
    }

    @Test
    fun `persistent key name stays qris_voice_enabled`() {
        assertEquals("qris_voice_enabled", QRIS_VOICE_ENABLED_KEY.name)
    }

    private fun TestScope.newDataStore() = PreferenceDataStoreFactory.create(
        scope = backgroundScope,
        produceFile = { temporaryFolder.root.resolve("otonota_qris_voice.preferences_pb") },
    )
}
