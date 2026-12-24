package id.otonota.nativeapp.store

import id.otonota.nativeapp.domain.QrisNotificationDiagnostic
import id.otonota.nativeapp.domain.QrisVoiceSettings
import kotlinx.coroutines.flow.Flow

interface QrisVoiceStore {
    val settings: Flow<QrisVoiceSettings>
    val diagnosticEntries: Flow<List<QrisNotificationDiagnostic>>
    suspend fun setEnabled(enabled: Boolean)
    suspend fun setAutoBoostVolume(enabled: Boolean)
    suspend fun recordDiagnostic(entry: QrisNotificationDiagnostic)
    suspend fun clearDiagnostics()

    companion object {
        const val MAX_DIAGNOSTIC_ENTRIES = 5
    }
}
