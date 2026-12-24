package id.otonota.nativeapp.store

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import id.otonota.nativeapp.domain.QrisNotificationDiagnostic
import id.otonota.nativeapp.domain.QrisNotificationDiagnosticResult
import id.otonota.nativeapp.domain.QrisNotificationIgnoreReason
import id.otonota.nativeapp.domain.QrisVoiceSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** Persisted key names must remain stable after users have saved data. */
internal val QRIS_VOICE_ENABLED_KEY = booleanPreferencesKey("qris_voice_enabled")
internal val QRIS_VOICE_AUTO_BOOST_KEY = booleanPreferencesKey("qris_voice_auto_boost")
internal val QRIS_VOICE_DIAGNOSTICS_KEY = stringPreferencesKey("qris_voice_diagnostics")

class DataStoreQrisVoiceStore(private val dataStore: DataStore<Preferences>) : QrisVoiceStore {
    constructor(context: Context) : this(context.otoNotaDataStore)

    private val json = Json { ignoreUnknownKeys = true }

    override val settings: Flow<QrisVoiceSettings> = dataStore.data.map { preferences ->
        QrisVoiceSettings(
            enabled = preferences[QRIS_VOICE_ENABLED_KEY] ?: false,
            autoBoostVolume = preferences[QRIS_VOICE_AUTO_BOOST_KEY] ?: false,
        )
    }

    override val diagnosticEntries: Flow<List<QrisNotificationDiagnostic>> = dataStore.data.map { preferences ->
        decodeDiagnostics(preferences[QRIS_VOICE_DIAGNOSTICS_KEY])
    }

    override suspend fun setEnabled(enabled: Boolean) {
        setFlag(QRIS_VOICE_ENABLED_KEY, enabled)
    }

    override suspend fun setAutoBoostVolume(enabled: Boolean) {
        setFlag(QRIS_VOICE_AUTO_BOOST_KEY, enabled)
    }

    override suspend fun recordDiagnostic(entry: QrisNotificationDiagnostic) {
        dataStore.edit { preferences ->
            val current = decodeDiagnostics(preferences[QRIS_VOICE_DIAGNOSTICS_KEY])
            val updated = (listOf(entry) + current).take(QrisVoiceStore.MAX_DIAGNOSTIC_ENTRIES)
            preferences[QRIS_VOICE_DIAGNOSTICS_KEY] =
                json.encodeToString(updated.map(QrisDiagnosticDto::fromDomain))
        }
    }

    override suspend fun clearDiagnostics() {
        dataStore.edit { preferences ->
            preferences.remove(QRIS_VOICE_DIAGNOSTICS_KEY)
        }
    }

    private fun decodeDiagnostics(raw: String?): List<QrisNotificationDiagnostic> {
        if (raw == null) return emptyList()
        return try {
            json.decodeFromString<List<QrisDiagnosticDto>>(raw)
                .mapNotNull(QrisDiagnosticDto::toDomain)
                .take(QrisVoiceStore.MAX_DIAGNOSTIC_ENTRIES)
        } catch (_: SerializationException) {
            emptyList()
        }
    }

    private suspend fun setFlag(key: Preferences.Key<Boolean>, enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[key] = enabled
        }
    }
}

@Serializable
private data class QrisDiagnosticDto(
    val receivedAtMillis: Long,
    val title: String,
    val text: String,
    val spokenAmount: Long? = null,
    val ignoreReason: String? = null,
) {
    fun toDomain(): QrisNotificationDiagnostic? {
        val result = when {
            spokenAmount != null -> QrisNotificationDiagnosticResult.Spoken(spokenAmount)
            ignoreReason != null -> {
                val reason = QrisNotificationIgnoreReason.entries.firstOrNull { it.name == ignoreReason }
                    ?: return null
                QrisNotificationDiagnosticResult.Ignored(reason)
            }
            else -> return null
        }
        return QrisNotificationDiagnostic(
            receivedAtMillis = receivedAtMillis,
            title = title,
            text = text,
            result = result,
        )
    }

    companion object {
        fun fromDomain(entry: QrisNotificationDiagnostic): QrisDiagnosticDto = when (val r = entry.result) {
            is QrisNotificationDiagnosticResult.Spoken -> QrisDiagnosticDto(
                receivedAtMillis = entry.receivedAtMillis,
                title = entry.title,
                text = entry.text,
                spokenAmount = r.amount,
            )

            is QrisNotificationDiagnosticResult.Ignored -> QrisDiagnosticDto(
                receivedAtMillis = entry.receivedAtMillis,
                title = entry.title,
                text = entry.text,
                ignoreReason = r.reason.name,
            )
        }
    }
}
