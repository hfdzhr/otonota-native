package id.otonota.nativeapp.domain

/** Enqueues spoken Rupiah announcements for QRIS payments. */
interface QrisVoiceAnnouncer {
    fun enqueueAmount(amount: Long)
}
