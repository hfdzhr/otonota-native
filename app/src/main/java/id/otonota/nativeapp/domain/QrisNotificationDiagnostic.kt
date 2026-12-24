package id.otonota.nativeapp.domain

/** Reason a balé merchant notification was ignored rather than spoken. */
enum class QrisNotificationIgnoreReason {
    ONGOING,
    GROUP_SUMMARY,
    EMPTY_TEXT,
    EXCLUDED_KEYWORD,
    NOT_INCOMING_PAYMENT,
    AMOUNT_NOT_FOUND,
    DUPLICATE,
}

/** Evaluation outcome of a balé merchant notification. */
sealed interface QrisNotificationDiagnosticResult {
    data class Spoken(val amount: Long) : QrisNotificationDiagnosticResult
    data class Ignored(val reason: QrisNotificationIgnoreReason) : QrisNotificationDiagnosticResult
}

/** Local diagnostic record of a received balé merchant notification. */
data class QrisNotificationDiagnostic(
    val receivedAtMillis: Long,
    val title: String,
    val text: String,
    val result: QrisNotificationDiagnosticResult,
)
