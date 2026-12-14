package id.otonota.nativeapp.printer

import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import id.otonota.nativeapp.domain.SavedPrinter
import id.otonota.nativeapp.permission.BluetoothPermissionPolicy

/**
 * Reads paired Bluetooth devices from the platform [BluetoothManager].
 *
 * Only inspects `bondedDevices` — never scans and never opens an RFCOMM socket,
 * keeping discovery and socket lifecycles separate per ADR-0001 and ADR-0002.
 */
class AndroidPairedPrinterSource(private val context: Context) : PairedPrinterSource {

    @SuppressLint("MissingPermission")
    override fun readPairedPrinters(): PairedDevicesResult {
        val missingPermission = BluetoothPermissionPolicy.requiredPermissions(Build.VERSION.SDK_INT)
            .any { context.checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }
        if (missingPermission) {
            return PairedDevicesResult.PermissionDenied
        }

        val adapter = context.getSystemService(BluetoothManager::class.java)?.adapter
            ?: return PairedDevicesResult.BluetoothUnavailable
        if (!adapter.isEnabled) {
            return PairedDevicesResult.BluetoothDisabled
        }

        return try {
            val devices = adapter.bondedDevices
                .orEmpty()
                .map { device ->
                    val name = device.name?.takeIf { it.isNotBlank() } ?: device.address
                    SavedPrinter(name = name, address = device.address)
                }
                .sortedWith(compareBy({ it.name.lowercase() }, { it.address }))
            PairedDevicesResult.Success(devices)
        } catch (_: SecurityException) {
            PairedDevicesResult.PermissionDenied
        }
    }
}
