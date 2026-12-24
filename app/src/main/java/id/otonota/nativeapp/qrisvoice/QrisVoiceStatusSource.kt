package id.otonota.nativeapp.qrisvoice

import id.otonota.nativeapp.domain.QrisVoiceEnvironment

/** Reads device Text-to-Speech Indonesian language readiness and media stream volume. */
interface QrisVoiceStatusSource {
    suspend fun checkEnvironment(): QrisVoiceEnvironment
}
