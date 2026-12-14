package com.example.brainsticky.security

import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import android.util.Base64
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.brainsticky.model.AppLanguage
import java.security.MessageDigest
import java.security.SecureRandom
import kotlin.math.ceil

/**
 * Manages Password Vault lock state using only a 3x3 gesture pattern stored as a
 * salted SHA-256 hash. Device screen lock is only invoked if the user explicitly
 * taps "Forgot pattern? Reset".
 */
class VaultAuthManager private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var isVaultUnlocked by mutableStateOf(false)
        private set

    var isAuthenticating by mutableStateOf(false)
        private set

    var canUseDeviceCredentialForReset by mutableStateOf(false)
        private set

    var hasVaultPattern by mutableStateOf(false)
        private set

    var failedAttempts by mutableIntStateOf(0)
        private set

    var lockoutEndMs by mutableLongStateOf(0L)
        private set

    var requireVaultLock by mutableStateOf(prefs.getBoolean(KEY_REQUIRE_LOCK, true))
        private set

    var autoLockVaultOnBackground by mutableStateOf(prefs.getBoolean(KEY_AUTO_LOCK_BG, true))
        private set

    val remainingLockoutSeconds: Int
        get() {
            val remainingMs = lockoutEndMs - System.currentTimeMillis()
            return if (remainingMs > 0) ceil(remainingMs / 1000.0).toInt() else 0
        }

    val isLockedOut: Boolean
        get() = remainingLockoutSeconds > 0

    init {
        refreshState(appContext)
    }

    fun refreshState(context: Context = appContext) {
        hasVaultPattern = prefs.getString(KEY_PATTERN_BLOB, null) != null
        val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        val biometricManager = BiometricManager.from(context)
        canUseDeviceCredentialForReset = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            biometricManager.canAuthenticate(DEVICE_CREDENTIAL) == BiometricManager.BIOMETRIC_SUCCESS ||
                (keyguard?.isDeviceSecure == true)
        } else {
            keyguard?.isDeviceSecure == true
        }
    }

    fun updateRequireVaultLock(enabled: Boolean) {
        requireVaultLock = enabled
        prefs.edit().putBoolean(KEY_REQUIRE_LOCK, enabled).apply()
        isVaultUnlocked = !enabled
    }

    fun updateAutoLockVaultOnBackground(enabled: Boolean) {
        autoLockVaultOnBackground = enabled
        prefs.edit().putBoolean(KEY_AUTO_LOCK_BG, enabled).apply()
    }

    fun unlockManually() {
        isVaultUnlocked = true
        resetFailures()
    }

    fun lockVault() {
        isVaultUnlocked = false
    }

    // MARK: - 3x3 Pattern Lock (Salted SHA-256)

    fun setVaultPattern(pattern: String): Boolean {
        val nodes = pattern.split("-")
        if (nodes.size < 4 || nodes.size > 9) return false
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        val hash = deriveHash(pattern, salt)
        val combined = ByteArray(salt.size + hash.size)
        System.arraycopy(salt, 0, combined, 0, salt.size)
        System.arraycopy(hash, 0, combined, salt.size, hash.size)
        val encoded = Base64.encodeToString(combined, Base64.NO_WRAP)
        prefs.edit().putString(KEY_PATTERN_BLOB, encoded).apply()
        hasVaultPattern = true
        resetFailures()
        return true
    }

    fun verifyVaultPattern(pattern: String, unlockOnSuccess: Boolean = true): Boolean {
        if (isLockedOut) return false
        val encoded = prefs.getString(KEY_PATTERN_BLOB, null) ?: return false
        val blob = try {
            Base64.decode(encoded, Base64.NO_WRAP)
        } catch (_: Exception) {
            return false
        }
        if (blob.size != 48) return false
        val salt = blob.copyOfRange(0, 16)
        val storedHash = blob.copyOfRange(16, 48)
        val candidateHash = deriveHash(pattern, salt)

        return if (MessageDigest.isEqual(storedHash, candidateHash)) {
            resetFailures()
            if (unlockOnSuccess) isVaultUnlocked = true
            true
        } else {
            failedAttempts += 1
            if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
                lockoutEndMs = System.currentTimeMillis() + LOCKOUT_DURATION_MS
                failedAttempts = 0
            }
            false
        }
    }

    fun removeVaultPattern() {
        prefs.edit().remove(KEY_PATTERN_BLOB).apply()
        hasVaultPattern = false
        resetFailures()
    }

    // MARK: - Forgot Pattern Recovery (Device screen lock only, invoked explicitly)

    fun authenticateDeviceForReset(
        activity: FragmentActivity,
        lang: AppLanguage,
        onResult: (Boolean) -> Unit
    ) {
        if (isAuthenticating) return
        val executor = ContextCompat.getMainExecutor(activity)
        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                isAuthenticating = false
                removeVaultPattern()
                onResult(true)
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                isAuthenticating = false
                onResult(false)
            }
        }
        val prompt = BiometricPrompt(activity, executor, callback)
        val builder = BiometricPrompt.PromptInfo.Builder()
            .setTitle(
                lang.pick(
                    "验证手机锁屏密码", "驗證手機鎖屏密碼", "Verify Device Screen Lock",
                    "端末の画面ロックを確認", "기기 화면 잠금 확인", "Verificar bloqueo",
                    "Vérifier le code appareil", "Gerätesperre bestätigen"
                )
            )
            .setSubtitle(
                lang.pick(
                    "验证后可重置九宫格图案", "驗證後可重設九宮格圖案",
                    "Reset your unlock pattern after verification",
                    "確認後にパターンを再設定できます", "확인 후 패턴을 재설정할 수 있습니다",
                    "Restablece el patrón tras verificar", "Réinitialisez le schéma",
                    "Nach Bestätigung Muster zurücksetzen"
                )
            )
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                builder.setAllowedAuthenticators(DEVICE_CREDENTIAL)
            } else {
                @Suppress("DEPRECATION")
                builder.setDeviceCredentialAllowed(true)
            }
            isAuthenticating = true
            prompt.authenticate(builder.build())
        } catch (_: Exception) {
            isAuthenticating = false
            onResult(false)
        }
    }

    private fun resetFailures() {
        failedAttempts = 0
        lockoutEndMs = 0L
    }

    private fun deriveHash(secret: String, salt: ByteArray): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(salt)
        digest.update(secret.toByteArray(Charsets.UTF_8))
        var current = digest.digest()
        repeat(HASH_ITERATIONS - 1) {
            digest.reset()
            digest.update(salt)
            digest.update(current)
            current = digest.digest()
        }
        return current
    }

    companion object {
        private const val PREFS_NAME = "vault_security_prefs"
        private const val KEY_REQUIRE_LOCK = "require_vault_lock"
        private const val KEY_AUTO_LOCK_BG = "auto_lock_vault_bg"
        private const val KEY_PATTERN_BLOB = "pattern_blob"
        private const val MAX_FAILED_ATTEMPTS = 5
        private const val LOCKOUT_DURATION_MS = 15_000L
        private const val HASH_ITERATIONS = 2000

        @Volatile
        private var instance: VaultAuthManager? = null

        fun getInstance(context: Context): VaultAuthManager {
            return instance ?: synchronized(this) {
                instance ?: VaultAuthManager(context).also { instance = it }
            }
        }
    }
}
