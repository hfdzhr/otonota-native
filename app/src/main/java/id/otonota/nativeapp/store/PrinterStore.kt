package id.otonota.nativeapp.store

import id.otonota.nativeapp.domain.SavedPrinter
import kotlinx.coroutines.flow.Flow

interface PrinterStore {
    val savedPrinter: Flow<SavedPrinter?>
    suspend fun save(printer: SavedPrinter)
}
