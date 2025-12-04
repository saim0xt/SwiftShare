package com.swiftshare.domain

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import android.util.Base64

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class PreferencesManager(private val context: Context) {
    
    companion object {
        private val DEVICE_NAME_KEY = stringPreferencesKey("device_name")
        private val ENCRYPTION_KEY = stringPreferencesKey("encryption_key")
    }
    
    /**
     * Save device name
     */
    suspend fun saveDeviceName(name: String) {
        context.dataStore.edit { preferences ->
            preferences[DEVICE_NAME_KEY] = name
        }
    }
    
    /**
     * Get device name
     */
    fun getDeviceName(): Flow<String?> {
        return context.dataStore.data.map { preferences ->
            preferences[DEVICE_NAME_KEY]
        }
    }
    
    /**
     * Save encryption key (Base64 encoded)
     */
    suspend fun saveEncryptionKey(keyBytes: ByteArray) {
        val encoded = Base64.encodeToString(keyBytes, Base64.DEFAULT)
        context.dataStore.edit { preferences ->
            preferences[ENCRYPTION_KEY] = encoded
        }
    }
    
    /**
     * Get encryption key
     */
    fun getEncryptionKey(): Flow<ByteArray?> {
        return context.dataStore.data.map { preferences ->
            preferences[ENCRYPTION_KEY]?.let { encoded ->
                Base64.decode(encoded, Base64.DEFAULT)
            }
        }
    }
}
