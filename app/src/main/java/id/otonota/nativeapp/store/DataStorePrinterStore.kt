package id.otonota.nativeapp.store

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import id.otonota.nativeapp.domain.SavedPrinter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Persisted key names must remain stable after users have saved data. */
internal val PRINTER_NAME_KEY = stringPreferencesKey("printer_name")
internal val PRINTER_ADDRESS_KEY = stringPreferencesKey("printer_address")

class DataStorePrinterStore(private val dataStore: DataStore<Preferences>) : PrinterStore {
    constructor(context: Context) : this(context.otoNotaDataStore)

    override val savedPrinter: Flow<SavedPrinter?> = dataStore.data.map { preferences ->
        val name = preferences[PRINTER_NAME_KEY]?.takeIf { it.isNotBlank() }
        val address = preferences[PRINTER_ADDRESS_KEY]?.takeIf { it.isNotBlank() }
        if (name != null && address != null) {
            SavedPrinter(name = name, address = address)
        } else {
            null
        }
    }

    override suspend fun save(printer: SavedPrinter) {
        dataStore.edit { preferences ->
            preferences[PRINTER_NAME_KEY] = printer.name
            preferences[PRINTER_ADDRESS_KEY] = printer.address
        }
    }
}
