//
//  BiometricAuthManager.swift
//  Brain Sticky
//
//  Manages Password Vault lock state using a 3x3 gesture pattern stored as a
//  salted SHA-256 hash in Keychain. Device screen lock is only invoked when
//  the user explicitly taps "Forgot pattern? Reset".
//

import Foundation
import LocalAuthentication
import SwiftUI
import Combine
import Security
import CryptoKit

@MainActor
public final class BiometricAuthManager: ObservableObject {
    public static let shared = BiometricAuthManager()
    
    private static let requireLockKey = "requireVaultLock"
    private static let autoLockBackgroundKey = "autoLockVaultOnBackground"
    private static let installSentinelKey = "vaultHasInitializedOnCurrentInstall"
    private static let keychainService = "xj.Brain-Sticky.vault"
    private static let patternAccount = "patternHash"
    private static let legacyPasscodeAccount = "passcodeHash"
    private static let maxFailedAttempts = 5
    private static let lockoutDurationSeconds: TimeInterval = 15
    private static let hashIterations = 2000
    
    @Published public var isVaultUnlocked: Bool = false
    @Published public var canUseDeviceCredentialForReset: Bool = false
    @Published public private(set) var hasVaultPattern: Bool = false
    @Published public private(set) var failedAttempts: Int = 0
    @Published public private(set) var lockoutEnd: Date? = nil
    
    @Published public var requireVaultLock: Bool {
        didSet {
            UserDefaults.standard.set(requireVaultLock, forKey: Self.requireLockKey)
            isVaultUnlocked = !requireVaultLock
        }
    }
    
    @Published public var autoLockVaultOnBackground: Bool {
        didSet {
            UserDefaults.standard.set(autoLockVaultOnBackground, forKey: Self.autoLockBackgroundKey)
        }
    }
    
    public var remainingLockoutSeconds: Int {
        guard let end = lockoutEnd else { return 0 }
        return max(0, Int(ceil(end.timeIntervalSinceNow)))
    }
    
    public var isLockedOut: Bool {
        remainingLockoutSeconds > 0
    }
    
    private init() {
        let defaults = UserDefaults.standard
        // Clear orphaned Keychain credentials when the app is freshly installed after uninstall
        if !defaults.bool(forKey: Self.installSentinelKey) {
            Self.deleteBlob(account: Self.patternAccount)
            Self.deleteBlob(account: Self.legacyPasscodeAccount)
            defaults.set(true, forKey: Self.installSentinelKey)
        }
        if defaults.object(forKey: Self.requireLockKey) == nil {
            defaults.set(true, forKey: Self.requireLockKey)
        }
        if defaults.object(forKey: Self.autoLockBackgroundKey) == nil {
            defaults.set(true, forKey: Self.autoLockBackgroundKey)
        }
        self.requireVaultLock = defaults.bool(forKey: Self.requireLockKey)
        self.autoLockVaultOnBackground = defaults.bool(forKey: Self.autoLockBackgroundKey)
        refreshState()
    }
    
    public func refreshState() {
        self.hasVaultPattern = Self.loadBlob(account: Self.patternAccount) != nil
        let context = LAContext()
        var error: NSError?
        self.canUseDeviceCredentialForReset = context.canEvaluatePolicy(.deviceOwnerAuthentication, error: &error)
    }
    
    public func unlockManually() {
        isVaultUnlocked = true
        resetFailures()
        HapticManager.shared.notification(.success)
    }
    
    public func lockVault(withHaptic: Bool = false) {
        isVaultUnlocked = false
        if withHaptic {
            HapticManager.shared.impact(.light)
        }
    }
    
    // MARK: - 3x3 Pattern Lock (Keychain Salted SHA-256)
    
    public func setVaultPattern(_ pattern: String) -> Bool {
        let nodes = pattern.split(separator: "-")
        guard nodes.count >= 4, nodes.count <= 9 else { return false }
        guard Self.saveSecret(pattern, account: Self.patternAccount) else { return false }
        self.hasVaultPattern = true
        resetFailures()
        HapticManager.shared.notification(.success)
        return true
    }
    
    public func verifyVaultPattern(_ pattern: String, unlockOnSuccess: Bool = true) -> Bool {
        if isLockedOut {
            HapticManager.shared.notification(.error)
            return false
        }
        guard let blob = Self.loadBlob(account: Self.patternAccount), blob.count == 48 else {
            return false
        }
        let salt = blob.subdata(in: 0..<16)
        let storedHash = blob.subdata(in: 16..<48)
        let candidateHash = Self.deriveHash(secret: pattern, salt: salt)
        
        if Self.constantTimeEquals(storedHash, candidateHash) {
            resetFailures()
            if unlockOnSuccess {
                isVaultUnlocked = true
            }
            HapticManager.shared.notification(.success)
            return true
        } else {
            failedAttempts += 1
            if failedAttempts >= Self.maxFailedAttempts {
                lockoutEnd = Date().addingTimeInterval(Self.lockoutDurationSeconds)
                failedAttempts = 0
            }
            HapticManager.shared.notification(.error)
            return false
        }
    }
    
    public func removeVaultPattern() {
        Self.deleteBlob(account: Self.patternAccount)
        hasVaultPattern = false
        resetFailures()
        HapticManager.shared.impact(.light)
    }
    
    // MARK: - Forgot Pattern Recovery (explicitly invoked only)
    
    public func authenticateDeviceForReset(
        completion: @escaping @MainActor @Sendable (Bool) -> Void
    ) {
        let context = LAContext()
        context.localizedCancelTitle = AppLanguageManager.shared.localized(.cancel)
        let reason = AppLanguageManager.shared.tr(
            "验证手机锁屏密码以重置图案",
            "驗證手機鎖屏密碼以重設圖案",
            "Verify device screen lock to reset pattern",
            "端末ロックで本人確認してリセット",
            "기기 잠금을 확인하여 패턴 재설정",
            "Verifica el bloqueo para restablecer",
            "Vérifiez le verrouillage pour réinitialiser",
            "Gerätesperre bestätigen zum Zurücksetzen"
        )
        var error: NSError?
        guard context.canEvaluatePolicy(.deviceOwnerAuthentication, error: &error) else {
            completion(false)
            return
        }
        context.evaluatePolicy(.deviceOwnerAuthentication, localizedReason: reason) { success, _ in
            Task { @MainActor in
                if success {
                    completion(true)
                    HapticManager.shared.notification(.success)
                } else {
                    completion(false)
                }
            }
        }
    }
    
    private func resetFailures() {
        failedAttempts = 0
        lockoutEnd = nil
    }
    
    private static func saveSecret(_ secret: String, account: String) -> Bool {
        var salt = [UInt8](repeating: 0, count: 16)
        guard SecRandomCopyBytes(kSecRandomDefault, salt.count, &salt) == errSecSuccess else { return false }
        let saltData = Data(salt)
        let hashData = deriveHash(secret: secret, salt: saltData)
        var blob = Data()
        blob.append(saltData)
        blob.append(hashData)
        return saveBlob(blob, account: account)
    }
    
    private static func deriveHash(secret: String, salt: Data) -> Data {
        var current = Data()
        current.append(salt)
        current.append(Data(secret.utf8))
        var digest = Data(SHA256.hash(data: current))
        for _ in 1..<hashIterations {
            var nextInput = Data()
            nextInput.append(salt)
            nextInput.append(digest)
            digest = Data(SHA256.hash(data: nextInput))
        }
        return digest
    }
    
    private static func constantTimeEquals(_ lhs: Data, _ rhs: Data) -> Bool {
        guard lhs.count == rhs.count else { return false }
        var diff: UInt8 = 0
        for (a, b) in zip(lhs, rhs) {
            diff |= (a ^ b)
        }
        return diff == 0
    }
    
    private static func saveBlob(_ data: Data, account: String) -> Bool {
        let query: [CFString: Any] = [
            kSecClass: kSecClassGenericPassword,
            kSecAttrService: keychainService,
            kSecAttrAccount: account
        ]
        SecItemDelete(query as CFDictionary)
        var attributes = query
        attributes[kSecValueData] = data
        attributes[kSecAttrAccessible] = kSecAttrAccessibleWhenUnlockedThisDeviceOnly
        return SecItemAdd(attributes as CFDictionary, nil) == errSecSuccess
    }
    
    private static func loadBlob(account: String) -> Data? {
        let query: [CFString: Any] = [
            kSecClass: kSecClassGenericPassword,
            kSecAttrService: keychainService,
            kSecAttrAccount: account,
            kSecReturnData: true,
            kSecMatchLimit: kSecMatchLimitOne
        ]
        var result: AnyObject?
        let status = SecItemCopyMatching(query as CFDictionary, &result)
        guard status == errSecSuccess, let data = result as? Data else { return nil }
        return data
    }
    
    private static func deleteBlob(account: String) {
        let query: [CFString: Any] = [
            kSecClass: kSecClassGenericPassword,
            kSecAttrService: keychainService,
            kSecAttrAccount: account
        ]
        SecItemDelete(query as CFDictionary)
    }
}
