package security

import android.content.Context
import android.util.Base64
import java.io.File
import java.security.SecureRandom
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec

object SecurityHelper {

    private const val FILE_NAME = "secure_key.dat"
    private const val AES_KEY_SIZE = 256
    private const val GCM_TAG_SIZE = 128
    private const val GCM_IV_SIZE = 12

    fun getOrCreateSecret(context: Context): ByteArray {
        val file = File(context.filesDir, FILE_NAME)

        return if (file.exists()) {
            // استرجاع المفتاح من الملف
            val data = file.readBytes()
            val iv = data.copyOfRange(0, GCM_IV_SIZE)
            val encrypted = data.copyOfRange(GCM_IV_SIZE, data.size)

            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            val secretKey = getKeyFromKeystore()
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_SIZE, iv))
            cipher.doFinal(encrypted)
        } else {
            // إنشاء مفتاح جديد وتخزينه بشكل مشفر
            val secret = ByteArray(32)
            SecureRandom().nextBytes(secret)

            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            val secretKey = getKeyFromKeystore()
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)

            val encrypted = cipher.doFinal(secret)
            val iv = cipher.iv

            file.writeBytes(iv + encrypted)
            secret
        }
    }

    private fun getKeyFromKeystore(): SecretKey {
        val keyGenerator = KeyGenerator.getInstance("AES")
        keyGenerator.init(AES_KEY_SIZE)
        return keyGenerator.generateKey()
    }
}
