package ua.sportbook.util

import android.util.Base64
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import kotlin.experimental.xor

object Security {

    private const val ALGORITHM   = "PBKDF2WithHmacSHA256"
    private const val ITERATIONS  = 310_000
    private const val KEY_LEN     = 256
    private const val LOCK_DELAY  = 15 * 60 * 1000L // 15 min
    private const val MAX_ATTEMPTS = 3

    // ── Password hashing ─────────────────────────────────────────────────────
    fun generateSalt(): String {
        val bytes = ByteArray(32)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun hashPassword(password: String, salt: String): String {
        val saltBytes = Base64.decode(salt, Base64.NO_WRAP)
        val spec      = PBEKeySpec(password.toCharArray(), saltBytes, ITERATIONS, KEY_LEN)
        val factory   = SecretKeyFactory.getInstance(ALGORITHM)
        val hash      = factory.generateSecret(spec).encoded
        return Base64.encodeToString(hash, Base64.NO_WRAP)
    }

    /** Constant-time comparison to prevent timing attacks */
    fun constantTimeEquals(a: String, b: String): Boolean {
        val aBytes = a.toByteArray()
        val bBytes = b.toByteArray()
        val len    = maxOf(aBytes.size, bBytes.size)
        var diff   = aBytes.size xor bBytes.size
        for (i in 0 until len) {
            val ai = if (i < aBytes.size) aBytes[i] else 0
            val bi = if (i < bBytes.size) bBytes[i] else 0
            diff = diff or (ai xor bi).toInt()
        }
        return diff == 0
    }

    // ── OTP ──────────────────────────────────────────────────────────────────
    fun generateOtp(): String = (100_000 + SecureRandom().nextInt(900_000)).toString()

    fun isOtpValid(code: String, stored: String, expiresAt: Long): Boolean =
        System.currentTimeMillis() < expiresAt && constantTimeEquals(code, stored)

    // ── Brute-force lock ─────────────────────────────────────────────────────
    fun isLocked(lockedUntil: Long) =
        lockedUntil > 0 && System.currentTimeMillis() < lockedUntil

    fun lockUntil() = System.currentTimeMillis() + LOCK_DELAY

    fun shouldLock(failedAttempts: Int) = failedAttempts + 1 >= MAX_ATTEMPTS
}
