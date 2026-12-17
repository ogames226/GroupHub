package com.example.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.nio.ByteBuffer
import java.security.KeyFactory
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import java.security.spec.ECGenParameterSpec
import java.security.spec.X509EncodedKeySpec
import javax.crypto.Cipher
import javax.crypto.KeyAgreement
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Pure JVM AES-256-GCM + ECDH session crypto utilities so security logic is
 * deterministic and unit-testable on JVM as well as on Android devices.
 */
object CryptoCipherCore {
  private const val AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding"
  private const val GCM_IV_BYTES = 12
  private const val GCM_TAG_BITS = 128

  fun generateAes256Key(): SecretKey {
    val bytes = ByteArray(32)
    SecureRandom().nextBytes(bytes)
    return SecretKeySpec(bytes, "AES")
  }

  fun keyFromPassphrase(secret: String): SecretKey {
    val digest = MessageDigest.getInstance("SHA-256").digest(secret.toByteArray(Charsets.UTF_8))
    return SecretKeySpec(digest, "AES")
  }

  fun encryptBytes(plaintext: ByteArray, key: SecretKey): ByteArray {
    val iv = ByteArray(GCM_IV_BYTES)
    SecureRandom().nextBytes(iv)
    val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
    cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
    val ciphertext = cipher.doFinal(plaintext)
    return ByteBuffer.allocate(1 + iv.size + ciphertext.size)
      .put(iv.size.toByte())
      .put(iv)
      .put(ciphertext)
      .array()
  }

  fun decryptBytes(payload: ByteArray, key: SecretKey): ByteArray {
    require(payload.size > 1 + GCM_IV_BYTES) { "Encrypted payload too short" }
    val buffer = ByteBuffer.wrap(payload)
    val ivLen = buffer.get().toInt() and 0xFF
    require(ivLen in 12..16 && payload.size > 1 + ivLen) { "Invalid IV length" }
    val iv = ByteArray(ivLen)
    buffer.get(iv)
    val ciphertext = ByteArray(buffer.remaining())
    buffer.get(ciphertext)
    val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
    cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
    return cipher.doFinal(ciphertext)
  }

  fun encryptStringBase64(plaintext: String, key: SecretKey): String {
    if (plaintext.isEmpty()) return ""
    val encrypted = encryptBytes(plaintext.toByteArray(Charsets.UTF_8), key)
    return java.util.Base64.getEncoder().encodeToString(encrypted)
  }

  fun decryptStringBase64(encoded: String, key: SecretKey): String {
    if (encoded.isEmpty()) return ""
    val raw = java.util.Base64.getDecoder().decode(encoded)
    return decryptBytes(raw, key).toString(Charsets.UTF_8)
  }

  fun generateEcdhKeyPair(): KeyPair {
    val kpg = KeyPairGenerator.getInstance("EC")
    kpg.initialize(ECGenParameterSpec("secp256r1"), SecureRandom())
    return kpg.generateKeyPair()
  }

  fun deriveSharedSession(
    localKeyPair: KeyPair,
    remotePublicKeyBytes: ByteArray,
  ): Pair<SecretKey, String> {
    val keyFactory = KeyFactory.getInstance("EC")
    val remotePublicKey = keyFactory.generatePublic(X509EncodedKeySpec(remotePublicKeyBytes))
    val keyAgreement = KeyAgreement.getInstance("ECDH")
    keyAgreement.init(localKeyPair.private)
    keyAgreement.doPhase(remotePublicKey, true)
    val rawSecret = keyAgreement.generateSecret()
    val digest = MessageDigest.getInstance("SHA-256").digest(rawSecret)
    val aesKey = SecretKeySpec(digest, "AES")
    val pinInt =
      ((digest[0].toInt() and 0x7F) shl 8) or (digest[1].toInt() and 0xFF)
    val pairingCode = (pinInt % 10000).toString().padStart(4, '0')
    return aesKey to pairingCode
  }
}

/**
 * Android Keystore-backed AES-GCM manager for protecting private space metadata,
 * invite codes, and offline encrypted payloads on device.
 */
object LocalCryptoManager {
  private const val ANDROID_KEYSTORE = "AndroidKeyStore"
  private const val KEY_ALIAS = "grouphub_local_master_aes_v1"
  private const val PREFIX = "enc_v1:"

  @Volatile private var cachedKey: SecretKey? = null

  private fun getOrCreateKeystoreKey(): SecretKey {
    cachedKey?.let { return it }
    return synchronized(this) {
      cachedKey?.let { return@synchronized it }
      val key =
        runCatching {
          val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
          val existing = ks.getKey(KEY_ALIAS, null) as? SecretKey
          if (existing != null) {
            existing
          } else {
            val kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
            val spec =
              KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
              )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
            kg.init(spec)
            kg.generateKey()
          }
        }.getOrElse {
          // Headless JVM fallback only when AndroidKeyStore is absent
          CryptoCipherCore.keyFromPassphrase("grouphub_jvm_test_master_key")
        }
      cachedKey = key
      key
    }
  }

  fun encryptForLocalStorage(plaintext: String): String {
    if (plaintext.isBlank()) return ""
    return runCatching {
      val key = getOrCreateKeystoreKey()
      val bytes = CryptoCipherCore.encryptBytes(plaintext.toByteArray(Charsets.UTF_8), key)
      PREFIX + Base64.encodeToString(bytes, Base64.NO_WRAP)
    }.getOrDefault(plaintext)
  }

  fun decryptFromLocalStorage(stored: String): String {
    if (stored.isBlank()) return ""
    if (!stored.startsWith(PREFIX)) return stored
    return runCatching {
      val key = getOrCreateKeystoreKey()
      val raw = Base64.decode(stored.removePrefix(PREFIX), Base64.NO_WRAP)
      CryptoCipherCore.decryptBytes(raw, key).toString(Charsets.UTF_8)
    }.getOrDefault("")
  }
}
