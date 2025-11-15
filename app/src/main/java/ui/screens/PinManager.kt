package ui.screens

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.badro.hayatiai.data.security.EncryptionHelper
import com.badro.hayatiai.util.dataStore
import kotlinx.coroutines.flow.first

object PinManager {
    private const val KEY_ALIAS = "pin_key"
    private val PIN_KEY = stringPreferencesKey("user_pin")

    // 🟢 حفظ PIN مشفر
    suspend fun savePin(context: Context, pin: String) {
        val key = EncryptionHelper.getOrCreateSecretKey(KEY_ALIAS) ?: return
        val encrypted = EncryptionHelper.encryptToString(pin.toByteArray(Charsets.UTF_8), key) ?: return
        context.dataStore.edit { prefs -> prefs[PIN_KEY] = encrypted }
    }

    // 🟢 التحقق من الـ PIN
    suspend fun verifyPin(context: Context, pin: String): Boolean {
        val key = EncryptionHelper.getOrCreateSecretKey(KEY_ALIAS) ?: return false
        val storedEncrypted = context.dataStore.data.first()[PIN_KEY] ?: return false
        val decryptedBytes = EncryptionHelper.decryptFromString(storedEncrypted, key) ?: return false
        val decryptedPin = decryptedBytes.toString(Charsets.UTF_8)
        return pin == decryptedPin
    }

    // 🟢 قراءة القفل المحفوظ (إذا موجود)
    suspend fun getSavedPin(context: Context): String? {
        val key = EncryptionHelper.getOrCreateSecretKey(KEY_ALIAS) ?: return null
        val storedEncrypted = context.dataStore.data.first()[PIN_KEY] ?: return null
        val decryptedBytes = EncryptionHelper.decryptFromString(storedEncrypted, key) ?: return null
        return decryptedBytes.toString(Charsets.UTF_8)
    }

    // 🟢 حذف القفل نهائيًا (زر "نسيت القفل؟")
    suspend fun clearPin(context: Context) {
        context.dataStore.edit { prefs -> prefs.remove(PIN_KEY) }
    }
}
