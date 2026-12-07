//
//  BiometricAuthManager.swift
//  MindOS
//
//  Created for MindOS - Personal Second Brain Super App.
//

import Foundation
import LocalAuthentication
import SwiftUI
import Combine

@MainActor
public final class BiometricAuthManager: ObservableObject {
    public static let shared = BiometricAuthManager()
    
    @Published public var isVaultUnlocked: Bool = false
    @Published public var biometricType: LABiometryType = .none
    @Published public var authErrorMessage: String? = nil
    
    private init() {
        checkBiometricAvailability()
    }
    
    public func checkBiometricAvailability() {
        let context = LAContext()
        var error: NSError?
        if context.canEvaluatePolicy(.deviceOwnerAuthenticationWithBiometrics, error: &error) {
            self.biometricType = context.biometryType
        } else if context.canEvaluatePolicy(.deviceOwnerAuthentication, error: &error) {
            self.biometricType = .none
        }
    }
    
    public var biometricName: String {
        switch biometricType {
        case .faceID: return "Face ID"
        case .touchID: return "Touch ID"
        case .opticID: return "Optic ID"
        default: return AppLanguageManager.shared.tr("密码解锁", "密碼解鎖", "Passcode", "パスコード", "암호", "Código", "Code", "Code")
        }
    }
    
    public var biometricIcon: String {
        switch biometricType {
        case .faceID: return "faceid"
        case .touchID: return "touchid"
        case .opticID: return "eye"
        default: return "lock.fill"
        }
    }
    
    public func authenticate(reason: String? = nil, completion: (@MainActor @Sendable (Bool) -> Void)? = nil) {
        let context = LAContext()
        context.localizedCancelTitle = AppLanguageManager.shared.localized(.cancel)
        let localizedReason = reason ?? AppLanguageManager.shared.tr(
            "解锁您的健忘密码保险盒",
            "解鎖您的健忘密碼保險盒",
            "Unlock your password vault",
            "パスワード保管庫のロックを解除",
            "비밀번호 보관함 잠금 해제",
            "Desbloquea tu bóveda de contraseñas",
            "Déverrouillez votre coffre-fort",
            "Passwort-Tresor entsperren"
        )
        let failureFallback = AppLanguageManager.shared.tr(
            "验证未通过",
            "驗證未通過",
            "Authentication failed",
            "認証に失敗しました",
            "인증에 실패했습니다",
            "Autenticación fallida",
            "Échec de l'authentification",
            "Authentifizierung fehlgeschlagen"
        )
        
        var error: NSError?
        // Fallback to device passcode if biometrics not available or failed
        let policy: LAPolicy = context.canEvaluatePolicy(.deviceOwnerAuthenticationWithBiometrics, error: &error) 
            ? .deviceOwnerAuthenticationWithBiometrics 
            : .deviceOwnerAuthentication
            
        context.evaluatePolicy(policy, localizedReason: localizedReason) { [weak self] success, authError in
            let errDesc = authError?.localizedDescription ?? failureFallback
            Task { @MainActor [weak self] in
                guard let self = self else { return }
                if success {
                    self.isVaultUnlocked = true
                    self.authErrorMessage = nil
                    HapticManager.shared.notification(.success)
                    completion?(true)
                } else {
                    self.isVaultUnlocked = false
                    self.authErrorMessage = errDesc
                    HapticManager.shared.notification(.error)
                    completion?(false)
                }
            }
        }
    }
    
    public func lockVault() {
        isVaultUnlocked = false
        HapticManager.shared.impact(.light)
    }
}