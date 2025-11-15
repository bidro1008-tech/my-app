package com.badro.hayatiai.data.security

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.SecureRandom
import javax.crypto.SecretKey

private val Context.dataStore by preferencesDataStore("secure_prefs")
private const val PREFS_KEY = "db_passphrase_v2"
private const val KEY_ALIAS = "hayatiai_key"

object PassphraseManager {

    suspend fun getOrCreatePassphrase(context: Context): ByteArray {
        val secretKey = EncryptionHelper.getOrCreateSecretKey(KEY_ALIAS)
            ?: throw Exception("Failed to create or retrieve SecretKey")

        val key = stringPreferencesKey(PREFS_KEY)
        val existing = context.dataStore.data.map { it[key] }.first()

        return if (existing != null) {
            EncryptionHelper.decryptFromString(existing, secretKey) ?: generateAndStore(context, secretKey, key)
        } else {
            generateAndStore(context, secretKey, key)
        }
    }

    private suspend fun generateAndStore(
        context: Context,
        secretKey: SecretKey,
        key: androidx.datastore.preferences.core.Preferences.Key<String>
    ): ByteArray {
        val newPass = ByteArray(32).apply { SecureRandom().nextBytes(this) }
        val encrypted = EncryptionHelper.encryptToString(newPass, secretKey)
            ?: throw Exception("Failed to encrypt passphrase")
        context.dataStore.edit { it[key] = encrypted }
        return newPass
    }
}
