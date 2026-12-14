package id.otonota.nativeapp.permission

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BluetoothPermissionPolicyTest {

    @Test
    fun `android 12 asks for connect and scan`() {
        assertEquals(
            listOf("android.permission.BLUETOOTH_CONNECT", "android.permission.BLUETOOTH_SCAN"),
            BluetoothPermissionPolicy.requiredPermissions(31),
        )
    }

    @Test
    fun `android 13 and later ask for the same two permissions`() {
        val expected = BluetoothPermissionPolicy.requiredPermissions(31)
        listOf(32, 33, 34, 35, 36).forEach { sdkInt ->
            assertEquals(expected, BluetoothPermissionPolicy.requiredPermissions(sdkInt))
        }
    }

    @Test
    fun `android 11 asks for nothing at runtime`() {
        assertTrue(BluetoothPermissionPolicy.requiredPermissions(30).isEmpty())
    }

    @Test
    fun `older versions below min sdk ask for nothing at runtime`() {
        assertTrue(BluetoothPermissionPolicy.requiredPermissions(29).isEmpty())
    }
}
