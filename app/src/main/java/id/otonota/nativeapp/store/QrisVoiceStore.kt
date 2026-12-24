package id.otonota.nativeapp.store

import id.otonota.nativeapp.domain.QrisVoiceSettings
import kotlinx.coroutines.flow.Flow

interface QrisVoiceStore {
    val settings: Flow<QrisVoiceSettings>
    suspend fun setEnabled(enabled: Boolean)
    suspend fun setAutoBoostVolume(enabled: Boolean)
}
