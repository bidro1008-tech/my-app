package com.badro.hayatiai

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

val Context.secureDataStore by preferencesDataStore(name = "secure_datastore")

class EncryptedDataStoreManager(private val context: Context) {

    private val KEY_ALIAS = "secure_key_alias"
    private val ANDROID_KEYSTORE = "AndroidKeyStore"

    private val USER_TOKEN = stringPreferencesKey("user_token")

    // ✅ Get or generate AES key from Keystore
    private fun getSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE)
        keyStore.load(null)

        // ✅ إذا المفتاح موجود، نرجعه
        keyStore.getKey(KEY_ALIAS, null)?.let {
            return it as SecretKey
        }

        // ✅ إذا غير موجود، ننشئ مفتاح جديد بطريقة صحيحة
        val keyGenerator = KeyGenerator.getInstance("AES", ANDROID_KEYSTORE)

        val keyGenParameterSpec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()

        keyGenerator.init(keyGenParameterSpec)
        return keyGenerator.generateKey()
    }

    // ✅ Encrypt plain text
    private fun encrypt(plainText: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getSecretKey())
        val iv = cipher.iv
        val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        val combined = iv + encrypted
        return Base64.encodeToString(combined, Base64.DEFAULT)
    }

    // ✅ Decrypt text
    private fun decrypt(encryptedText: String): String {
        val combined = Base64.decode(encryptedText, Base64.DEFAULT)
        val iv = combined.copyOfRange(0, 12)
        val encrypted = combined.copyOfRange(12, combined.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val spec = GCMParameterSpec(128, iv)
        cipher.init(Cipher.DECRYPT_MODE, getSecretKey(), spec)
        val decrypted = cipher.doFinal(encrypted)
        return String(decrypted, Charsets.UTF_8)
    }

    // ✅ Save token encrypted
    suspend fun saveUserToken(token: String) {
        val encryptedToken = encrypt(token)
        context.secureDataStore.edit { prefs ->
            prefs[USER_TOKEN] = encryptedToken
        }
    }

    // ✅ Read token decrypted
    suspend fun readUserToken(): String? {
        val prefs = context.secureDataStore.data.first()
        val encryptedToken = prefs[USER_TOKEN] ?: return null
        return decrypt(encryptedToken)
    }
}