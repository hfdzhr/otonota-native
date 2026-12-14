package id.otonota.nativeapp.permission

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * The Bluetooth permission state the print path needs, plus the only way to ask
 * for it.
 *
 * Composing this never opens a system dialog: only [request] does, so the cashier
 * is prompted when they press Cetak, not when the app opens (ADR-0002).
 */
data class BluetoothPermissionState(
    val status: BluetoothPermissionStatus,
    val request: () -> Unit,
    val resultCount: Int = 0,
)

/**
 * Remembers the Bluetooth permission state for the current screen.
 *
 * The status is read once when the screen first composes and refreshed after the
 * cashier answers the system dialog. Nothing is requested automatically, so a
 * screen that only displays the permission state never interrupts the cashier.
 */
@Composable
fun rememberBluetoothPermissionState(): BluetoothPermissionState {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val requiredPermissions = BluetoothPermissionPolicy.requiredPermissions(Build.VERSION.SDK_INT)
    var status by remember(requiredPermissions) {
        mutableStateOf(readStatus(context, requiredPermissions))
    }
    var resultCount by remember { mutableIntStateOf(0) }

    DisposableEffect(lifecycleOwner, context, requiredPermissions) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                status = readStatus(context, requiredPermissions)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { granted ->
        status = if (granted.values.all { isGranted -> isGranted }) {
            BluetoothPermissionStatus.GRANTED
        } else {
            BluetoothPermissionStatus.DENIED
        }
        resultCount++
    }

    return remember(status, resultCount, requiredPermissions, launcher) {
        BluetoothPermissionState(
            status = status,
            resultCount = resultCount,
            request = {
                // API 30 and below have no runtime permission to ask for.
                if (requiredPermissions.isNotEmpty()) {
                    launcher.launch(requiredPermissions.toTypedArray())
                }
            },
        )
    }
}

private fun readStatus(
    context: Context,
    requiredPermissions: List<String>,
): BluetoothPermissionStatus {
    if (requiredPermissions.isEmpty()) return BluetoothPermissionStatus.NOT_REQUIRED
    val allGranted = requiredPermissions.all { permission ->
        context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
    }
    return if (allGranted) {
        BluetoothPermissionStatus.GRANTED
    } else {
        BluetoothPermissionStatus.DENIED
    }
}
