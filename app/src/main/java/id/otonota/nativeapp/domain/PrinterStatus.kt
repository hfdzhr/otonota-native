package id.otonota.nativeapp.domain

/**
 * Whether a printer has been chosen ("Printer Tersimpan").
 *
 * Two states only, on purpose: the app never keeps a socket open between
 * prints, so it cannot honestly report "currently connected" (ADR-0001).
 */
enum class PrinterStatus {
    SELECTED,
    NOT_SELECTED,
}
