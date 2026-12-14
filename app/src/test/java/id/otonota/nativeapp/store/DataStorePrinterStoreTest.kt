package id.otonota.nativeapp.store

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import id.otonota.nativeapp.domain.SavedPrinter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStorePrinterStoreTest {
    @get:Rule val temporaryFolder = TemporaryFolder()

    @Test
    fun `missing keys return null until a printer is saved`() = runTest {
        val store = DataStorePrinterStore(newDataStore())

        assertNull(store.savedPrinter.first())
    }

    @Test
    fun `saved printer round trips with name and address`() = runTest {
        val store = DataStorePrinterStore(newDataStore())
        val printer = SavedPrinter(name = "Xantri BT-58D", address = "AA:BB:CC:DD:EE:FF")

        store.save(printer)

        assertEquals(printer, store.savedPrinter.first())
    }

    @Test
    fun `incomplete printer preferences return null`() = runTest {
        val dataStore = newDataStore()
        dataStore.edit { it[PRINTER_NAME_KEY] = "Xantri BT-58D" }

        assertNull(DataStorePrinterStore(dataStore).savedPrinter.first())
    }

    @Test
    fun `persistent key names stay printer_name and printer_address`() {
        assertEquals("printer_name", PRINTER_NAME_KEY.name)
        assertEquals("printer_address", PRINTER_ADDRESS_KEY.name)
    }

    private fun TestScope.newDataStore() = PreferenceDataStoreFactory.create(
        scope = backgroundScope,
        produceFile = { temporaryFolder.root.resolve("otonota_printer.preferences_pb") },
    )
}
