package com.antcashmanager.android.data.storage

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import co.touchlab.kermit.Logger
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Cifra il token di accesso Google Drive con una chiave AES-256-GCM in Android Keystore.
 *
 * **Formato**: ciphertext e IV in Base64 in SharedPreferences private. La chiave non lascia mai
 * il Keystore. Non dipende da `security-crypto`, deprecato per `EncryptedSharedPreferences`/`MasterKey`.
 *
 * **Migrazione**: il file cifrato della versione precedente (`google_drive_tokens`) non è più
 * leggibile: viene eliminato. L'utente riautorizza Drive una volta.
 *
 * **Utilizzo**:
 * ```kotlin
 * val storage = EncryptedGoogleDriveStorage(context)
 * storage.saveAccessToken("token_value")
 * val token = storage.getAccessToken()
 * storage.clearAllTokens()  // On logout
 * ```
 */
class EncryptedGoogleDriveStorage(
    private val context: Context,
) {
    companion object {
        private const val PREFS_NAME = "google_drive_tokens_v2"
        private const val LEGACY_PREFS_NAME = "google_drive_tokens"
        private const val KEY_TOKEN = "access_token"
        private const val KEY_IV = "access_token_iv"
        private const val KEYSTORE_ALIAS = "google_drive_token_key_v2"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_BITS = 128
    }

    private val logger = Logger

    init {
        // Rimuove il file della versione precedente (EncryptedSharedPreferences), non più leggibile.
        context.deleteSharedPreferences(LEGACY_PREFS_NAME)
    }

    /** Salva e cifra l'access token. */
    suspend fun saveAccessToken(token: String) {
        try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
            val encrypted = cipher.doFinal(token.toByteArray(Charsets.UTF_8))
            prefs()
                .edit()
                .putString(KEY_TOKEN, Base64.encodeToString(encrypted, Base64.NO_WRAP))
                .putString(KEY_IV, Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
                .apply()
            logger.d(tag = "GoogleDriveStorage") { "Access token saved successfully" }
        } catch (e: Exception) {
            logger.e(tag = "GoogleDriveStorage") { "Error saving access token: ${e.message}" }
            throw e
        }
    }

    /**
     * Recupera e decifra l'access token. Restituisce null se assente o non decifrabile
     * (es. chiave invalidata): in quel caso va riautorizzato.
     */
    suspend fun getAccessToken(): String? {
        return try {
            val prefs = prefs()
            val encrypted = prefs.getString(KEY_TOKEN, null) ?: return null
            val iv = prefs.getString(KEY_IV, null) ?: return null
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(
                Cipher.DECRYPT_MODE,
                getOrCreateKey(),
                GCMParameterSpec(GCM_TAG_BITS, Base64.decode(iv, Base64.NO_WRAP)),
            )
            String(cipher.doFinal(Base64.decode(encrypted, Base64.NO_WRAP)), Charsets.UTF_8)
        } catch (e: Exception) {
            logger.e(tag = "GoogleDriveStorage") { "Error retrieving access token: ${e.message}" }
            null
        }
    }

    /** Cancella il token di accesso dal device (logout). */
    suspend fun clearAllTokens() {
        try {
            prefs().edit().remove(KEY_TOKEN).remove(KEY_IV).apply()
            logger.d(tag = "GoogleDriveStorage") { "Access token cleared successfully" }
        } catch (e: Exception) {
            logger.e(tag = "GoogleDriveStorage") { "Error clearing tokens: ${e.message}" }
            throw e
        }
    }

    private fun prefs() = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (keyStore.getKey(KEYSTORE_ALIAS, null) as? SecretKey)?.let { return it }

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        generator.init(
            KeyGenParameterSpec
                .Builder(KEYSTORE_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build(),
        )
        return generator.generateKey()
    }
}
