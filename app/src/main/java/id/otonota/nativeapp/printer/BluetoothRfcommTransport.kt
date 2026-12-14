package id.otonota.nativeapp.printer

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.UUID

/**
 * RFCOMM implementation of [ReceiptTransport] for the Xantri BT-58D.
 *
 * The socket is a local value opened inside [write] and closed in `finally`; it is
 * never a field and never reused (ADR-0001). Reusing it is what left the Flutter
 * app stuck until the process was killed, so this rule is the point of the class.
 *
 * The blocking Bluetooth calls run on [Dispatchers.IO] because `connect()` parks
 * the thread, and [RfcommReceiptPrinter.print] is normally called from a
 * ViewModel coroutine on the main dispatcher.
 */
class BluetoothRfcommTransport(private val context: Context) : ReceiptTransport {

    @SuppressLint("MissingPermission")
    override suspend fun write(address: String, bytes: ByteArray): Unit = withContext(Dispatchers.IO) {
        requireBluetoothPermissions()

        val adapter = context.getSystemService(BluetoothManager::class.java)?.adapter
            ?: throw IOException("Bluetooth adapter is not available on this device")

        // A running discovery slows the connect down and cancels itself, so stop it
        // first. This is why the manifest still declares BLUETOOTH_SCAN (ADR-0002).
        adapter.cancelDiscovery()

        val device = adapter.getRemoteDevice(address)

        var socket: BluetoothSocket? = null
        try {
            socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
            socket.connect()
            socket.outputStream.let { stream ->
                stream.write(bytes)
                stream.flush()
            }
        } finally {
            closeQuietly(socket)
        }
    }

    /**
     * Fails with a [SecurityException] before touching the socket when the runtime
     * grant is gone, instead of letting the platform throw from somewhere less
     * predictable. [RfcommReceiptPrinter] turns this into `PERMISSION_DENIED` and
     * stops retrying.
     *
     * API 30 and below return early: `BLUETOOTH` and `BLUETOOTH_ADMIN` are normal
     * permissions granted at install (ADR-0002).
     */
    private fun requireBluetoothPermissions() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        val missing = BLUETOOTH_PERMISSIONS.filter {
            context.checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            throw SecurityException("Missing Bluetooth permissions: ${missing.joinToString()}")
        }
    }

    /** A failed close must not hide the real reason the print failed. */
    private fun closeQuietly(socket: BluetoothSocket?) {
        try {
            socket?.close()
        } catch (e: IOException) {
            // Intentionally ignored: the caller already has the failure that matters.
        }
    }

    companion object {
        /** Standard Bluetooth Serial Port Profile, which the BT-58D speaks. */
        val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

        private val BLUETOOTH_PERMISSIONS = listOf(
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.BLUETOOTH_SCAN,
        )
    }
}
