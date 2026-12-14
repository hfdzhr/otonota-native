package id.otonota.nativeapp.permission

import id.otonota.nativeapp.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BluetoothPermissionMessagesTest {

    @Test
    fun `denied status points at the bluetooth permission message`() {
        assertEquals(
            R.string.bluetooth_permission_denied,
            BluetoothPermissionStatus.DENIED.messageRes(),
        )
    }

    @Test
    fun `granted status shows no message`() {
        assertNull(BluetoothPermissionStatus.GRANTED.messageRes())
    }

    @Test
    fun `not required status shows no message`() {
        assertNull(BluetoothPermissionStatus.NOT_REQUIRED.messageRes())
    }
}
