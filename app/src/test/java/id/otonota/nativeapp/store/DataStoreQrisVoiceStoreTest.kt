package id.otonota.nativeapp.store

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import id.otonota.nativeapp.domain.QrisNotificationDiagnostic
import id.otonota.nativeapp.domain.QrisNotificationDiagnosticResult
import id.otonota.nativeapp.domain.QrisNotificationIgnoreReason
import id.otonota.nativeapp.domain.QrisVoiceSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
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

    @Test
    fun `missing diagnostic preference defaults to empty list`() = runTest {
        val store = DataStoreQrisVoiceStore(newDataStore())

        assertEquals(emptyList<QrisNotificationDiagnostic>(), store.diagnosticEntries.first())
    }

    @Test
    fun `recordDiagnostic keeps newest 5 entries and clearDiagnostics removes them`() = runTest {
        val store = DataStoreQrisVoiceStore(InMemoryPreferencesDataStore())

        val entries = (1..7).map { index ->
            QrisNotificationDiagnostic(
                receivedAtMillis = index * 1_000L,
                title = "Notif $index",
                text = "Pembayaran QRIS masuk Rp ${index * 1000}",
                result = if (index % 2 == 0) {
                    QrisNotificationDiagnosticResult.Spoken(index * 1000L)
                } else {
                    QrisNotificationDiagnosticResult.Ignored(QrisNotificationIgnoreReason.NOT_INCOMING_PAYMENT)
                },
            )
        }
        entries.forEach { store.recordDiagnostic(it) }

        assertEquals(entries.takeLast(5).reversed(), store.diagnosticEntries.first())

        store.clearDiagnostics()
        assertEquals(emptyList<QrisNotificationDiagnostic>(), store.diagnosticEntries.first())
    }

    @Test
    fun `recordDiagnostic persists across new store instances`() = runTest {
        val file = temporaryFolder.root.resolve("otonota_qris_diagnostics_persist.preferences_pb")
        val firstJob = Job()
        val firstScope = CoroutineScope(Dispatchers.IO + firstJob)
        val firstStore = DataStoreQrisVoiceStore(
            PreferenceDataStoreFactory.create(scope = firstScope, produceFile = { file }),
        )
        val entry = QrisNotificationDiagnostic(
            receivedAtMillis = 5_000L,
            title = "Pembayaran QRIS Masuk",
            text = "Rp 1.000",
            result = QrisNotificationDiagnosticResult.Spoken(1_000L),
        )

        firstStore.recordDiagnostic(entry)
        assertEquals(listOf(entry), firstStore.diagnosticEntries.first())
        firstJob.cancelAndJoin()

        val reopenedStore = DataStoreQrisVoiceStore(
            PreferenceDataStoreFactory.create(scope = backgroundScope, produceFile = { file }),
        )
        assertEquals(listOf(entry), reopenedStore.diagnosticEntries.first())
    }

    @Test
    fun `corrupt diagnostic json falls back to empty list`() = runTest {
        val dataStore = newDataStore()
        dataStore.edit { it[QRIS_VOICE_DIAGNOSTICS_KEY] = "{not-valid-json" }
        val store = DataStoreQrisVoiceStore(dataStore)

        assertEquals(emptyList<QrisNotificationDiagnostic>(), store.diagnosticEntries.first())
    }

    private fun TestScope.newDataStore() = PreferenceDataStoreFactory.create(
        scope = backgroundScope,
        produceFile = { temporaryFolder.root.resolve("otonota_qris_voice.preferences_pb") },
    )

    private class InMemoryPreferencesDataStore : DataStore<Preferences> {
        private val mutex = Mutex()
        private val state = MutableStateFlow(emptyPreferences())

        override val data: Flow<Preferences> = state

        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
            mutex.withLock {
                val updated = transform(state.value)
                state.value = updated
                updated
            }
    }
}
