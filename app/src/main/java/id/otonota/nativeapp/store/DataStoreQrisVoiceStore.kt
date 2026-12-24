package id.otonota.nativeapp.store

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import id.otonota.nativeapp.domain.QrisVoiceSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Persisted key names must remain stable after users have saved data. */
internal val QRIS_VOICE_ENABLED_KEY = booleanPreferencesKey("qris_voice_enabled")
internal val QRIS_VOICE_AUTO_BOOST_KEY = booleanPreferencesKey("qris_voice_auto_boost")

class DataStoreQrisVoiceStore(private val dataStore: DataStore<Preferences>) : QrisVoiceStore {
    constructor(context: Context) : this(context.otoNotaDataStore)

    override val settings: Flow<QrisVoiceSettings> = dataStore.data.map { preferences ->
        QrisVoiceSettings(
            enabled = preferences[QRIS_VOICE_ENABLED_KEY] ?: false,
            autoBoostVolume = preferences[QRIS_VOICE_AUTO_BOOST_KEY] ?: false,
        )
    }

    override suspend fun setEnabled(enabled: Boolean) {
        setFlag(QRIS_VOICE_ENABLED_KEY, enabled)
    }

    override suspend fun setAutoBoostVolume(enabled: Boolean) {
        setFlag(QRIS_VOICE_AUTO_BOOST_KEY, enabled)
    }

    private suspend fun setFlag(key: Preferences.Key<Boolean>, enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[key] = enabled
        }
    }
}
