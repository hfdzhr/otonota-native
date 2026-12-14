package id.otonota.nativeapp.domain

/**
 * The Bluetooth thermal printer chosen by the cashier ("Printer Tersimpan").
 *
 * Holding a [SavedPrinter] means the printer has been selected, never that an
 * active RFCOMM socket is open (ADR-0001).
 */
data class SavedPrinter(
    val name: String,
    val address: String,
)
