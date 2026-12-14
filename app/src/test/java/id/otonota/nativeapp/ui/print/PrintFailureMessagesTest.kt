package id.otonota.nativeapp.ui.print

import id.otonota.nativeapp.R
import id.otonota.nativeapp.domain.PrintFailureReason
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/**
 * Every [PrintFailureReason] must reach the cashier as Indonesian text, so each
 * one has to map to its own string resource. A duplicated or missing mapping is
 * the bug this suite catches.
 */
class PrintFailureMessagesTest {

    @Test
    fun `every failure reason maps to a distinct non zero resource`() {
        val resources = PrintFailureReason.entries.map { it.messageRes() }

        resources.forEach { resourceId ->
            assertNotEquals("a failure reason has no string resource", 0, resourceId)
        }
        assertEquals(
            "two failure reasons share one message",
            resources.size,
            resources.toSet().size,
        )
    }

    @Test
    fun `printer not selected points at the printer not selected message`() {
        assertEquals(
            R.string.printer_not_selected,
            PrintFailureReason.PRINTER_NOT_SELECTED.messageRes(),
        )
    }

    @Test
    fun `permission denied points at the bluetooth permission message`() {
        assertEquals(
            R.string.bluetooth_permission_denied,
            PrintFailureReason.PERMISSION_DENIED.messageRes(),
        )
    }

    @Test
    fun `timeout points at the printer timeout message`() {
        assertEquals(
            R.string.printer_timeout,
            PrintFailureReason.TIMEOUT.messageRes(),
        )
    }

    @Test
    fun `io error points at the printer io error message`() {
        assertEquals(
            R.string.printer_io_error,
            PrintFailureReason.IO_ERROR.messageRes(),
        )
    }
}
