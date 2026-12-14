package id.otonota.nativeapp.store

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

/** Both stores share this single app-wide DataStore instance. */
internal val Context.otoNotaDataStore: DataStore<Preferences> by preferencesDataStore(name = "otonota")
