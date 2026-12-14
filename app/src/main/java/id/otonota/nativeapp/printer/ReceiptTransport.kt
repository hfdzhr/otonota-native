package id.otonota.nativeapp.printer

/**
 * One complete "open a connection, push the bytes, close it" cycle.
 *
 * Deliberately free of Android types: the real implementation talks to an RFCOMM
 * socket, while tests inject a fake. Everything that is worth testing — the retry
 * loop, the per attempt timeout, the error translation — lives in
 * [RfcommReceiptPrinter], never here.
 */
interface ReceiptTransport {
    /**
     * Opens a fresh connection to [address], writes [bytes], and always closes the
     * connection again, including when writing throws.
     *
     * Implementations must not cache the connection between calls: a socket is a
     * single use object (ADR-0001).
     *
     * @throws SecurityException when Bluetooth permission is missing.
     * @throws java.io.IOException when connecting or writing fails.
     */
    suspend fun write(address: String, bytes: ByteArray)
}
