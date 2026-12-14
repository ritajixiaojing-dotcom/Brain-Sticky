//
//  AppLanguageManager.swift
//  Brain Sticky
//
//  Created for Brain Sticky - Personal Second Brain Super App.
//

import SwiftUI
import Combine

public enum AppLanguage: String, CaseIterable, Identifiable, Sendable {
    case chinese = "zh"
    case english = "en"
    case japanese = "ja"
    case korean = "ko"
    case spanish = "es"
    case french = "fr"
    case german = "de"
    case hindi = "hi"
    case arabic = "ar"
    case bengali = "bn"
    case portuguese = "pt"
    case indonesian = "id"
    case urdu = "ur"
    case russian = "ru"
    case nigerianPidgin = "pcm"
    case marathi = "mr"
    case turkish = "tr"
    case italian = "it"
    case vietnamese = "vi"
    case thai = "th"
    case filipino = "fil"
    case malay = "ms"
    case telugu = "te"
    case hausa = "ha"
    case tamil = "ta"
    case polish = "pl"
    case dutch = "nl"
    case ukrainian = "uk"
    case persian = "fa"

    nonisolated public var id: String { rawValue }

    nonisolated public var isRTL: Bool {
        self == .arabic || self == .urdu || self == .persian
    }

    nonisolated public var displayName: String {
        switch self {
        case .chinese: return "🇨🇳 简体中文"
        case .english: return "🇺🇸 English"
        case .japanese: return "🇯🇵 日本語"
        case .korean: return "🇰🇷 한국어"
        case .spanish: return "🇪🇸 Español"
        case .french: return "🇫🇷 Français"
        case .german: return "🇩🇪 Deutsch"
        case .hindi: return "🇮🇳 हिन्दी"
        case .arabic: return "🇸🇦 العربية"
        case .bengali: return "🇧🇩 বাংলা"
        case .portuguese: return "🇧🇷 Português"
        case .indonesian: return "🇮🇩 Indonesia"
        case .urdu: return "🇵🇰 اردو"
        case .russian: return "🇷🇺 Русский"
        case .nigerianPidgin: return "🇳🇬 Naijá"
        case .marathi: return "🇮🇳 मराठी"
        case .turkish: return "🇹🇷 Türkçe"
        case .italian: return "🇮🇹 Italiano"
        case .vietnamese: return "🇻🇳 Tiếng Việt"
        case .thai: return "🇹🇭 ไทย"
        case .filipino: return "🇵🇭 Filipino"
        case .malay: return "🇲🇾 Melayu"
        case .telugu: return "🇮🇳 తెలుగు"
        case .hausa: return "🇳🇬 Hausa"
        case .tamil: return "🇮🇳 தமிழ்"
        case .polish: return "🇵🇱 Polski"
        case .dutch: return "🇳🇱 Nederlands"
        case .ukrainian: return "🇺🇦 Українська"
        case .persian: return "🇮🇷 فارسی"
        }
    }

    nonisolated public var shortLabel: String {
        switch self {
        case .chinese: return "简中"
        case .english: return "EN"
        case .japanese: return "日本語"
        case .korean: return "한국어"
        case .spanish: return "ES"
        case .french: return "FR"
        case .german: return "DE"
        case .hindi: return "HI"
        case .arabic: return "AR"
        case .bengali: return "BN"
        case .portuguese: return "PT"
        case .indonesian: return "ID"
        case .urdu: return "UR"
        case .russian: return "RU"
        case .nigerianPidgin: return "PCM"
        case .marathi: return "MR"
        case .turkish: return "TR"
        case .italian: return "IT"
        case .vietnamese: return "VI"
        case .thai: return "TH"
        case .filipino: return "FIL"
        case .malay: return "MS"
        case .telugu: return "TE"
        case .hausa: return "HA"
        case .tamil: return "TA"
        case .polish: return "PL"
        case .dutch: return "NL"
        case .ukrainian: return "UK"
        case .persian: return "FA"
        }
    }

    nonisolated public static func fromCode(_ code: String) -> AppLanguage {
        switch code.lowercased() {
        case "en": return .english
        case "ja": return .japanese
        case "ko": return .korean
        case "es": return .spanish
        case "fr": return .french
        case "de": return .german
        case "hi": return .hindi
        case "ar", "arz": return .arabic
        case "bn": return .bengali
        case "pt", "pt-br", "pt-pt": return .portuguese
        case "id", "in": return .indonesian
        case "ur": return .urdu
        case "ru": return .russian
        case "pcm": return .nigerianPidgin
        case "mr": return .marathi
        case "tr": return .turkish
        case "it": return .italian
        case "vi": return .vietnamese
        case "th": return .thai
        case "fil", "tl": return .filipino
        case "ms": return .malay
        case "te": return .telugu
        case "ha": return .hausa
        case "ta": return .tamil
        case "pl": return .polish
        case "nl": return .dutch
        case "uk": return .ukrainian
        case "fa": return .persian
        // Legacy Traditional Chinese preference ("zh-Hant"/"zh-TW"/"zh-HK") falls back to Simplified Chinese.
        default: return .chinese
        }
    }

    nonisolated public static func fromLocaleTag(_ tag: String) -> AppLanguage? {
        let normalized = tag.lowercased().replacingOccurrences(of: "_", with: "-")
        let primary = normalized.split(separator: "-").first.map(String.init) ?? normalized
        switch primary {
        case "zh": return .chinese
        case "en": return .english
        case "ja": return .japanese
        case "ko": return .korean
        case "es": return .spanish
        case "fr": return .french
        case "de": return .german
        case "hi": return .hindi
        case "ar", "arz": return .arabic
        case "bn": return .bengali
        case "pt": return .portuguese
        case "id", "in": return .indonesian
        case "ur": return .urdu
        case "ru": return .russian
        case "pcm": return .nigerianPidgin
        case "mr": return .marathi
        case "tr": return .turkish
        case "it": return .italian
        case "vi": return .vietnamese
        case "th": return .thai
        case "fil", "tl": return .filipino
        case "ms": return .malay
        case "te": return .telugu
        case "ha": return .hausa
        case "ta": return .tamil
        case "pl": return .polish
        case "nl": return .dutch
        case "uk": return .ukrainian
        case "fa": return .persian
        default: return nil
        }
    }

    nonisolated public static func detectSystemLanguage(preferredLanguages: [String] = Locale.preferredLanguages) -> AppLanguage {
        for tag in preferredLanguages {
            if let matched = fromLocaleTag(tag) {
                return matched
            }
        }
        return .english
    }

    nonisolated public static func savedFromDefaults() -> AppLanguage {
        if let saved = UserDefaults.standard.string(forKey: "app_selected_language") {
            return fromCode(saved)
        }
        return detectSystemLanguage()
    }

    nonisolated public func pick(
        _ zh: String,
        _ zhHant: String,
        _ en: String,
        _ ja: String,
        _ ko: String,
        _ es: String,
        _ fr: String,
        _ de: String
    ) -> String {
        _ = zhHant
        switch self {
        case .chinese: return zh
        case .english: return en
        case .japanese: return ja
        case .korean: return ko
        case .spanish: return es
        case .french: return fr
        case .german: return de
        case .hindi, .arabic, .bengali, .portuguese, .indonesian, .urdu, .russian, .nigerianPidgin, .marathi, .turkish, .italian, .vietnamese,
             .thai, .filipino, .malay, .telugu, .hausa, .tamil, .polish, .dutch, .ukrainian, .persian:
            return ExtraTranslations.lookup(zh: zh, en: en, langCode: rawValue)
        }
    }
}

public class AppLanguageManager: ObservableObject {
    public typealias AppLanguage = Brain_Sticky.AppLanguage
    public static let shared = AppLanguageManager()

    private let languageKey = "app_selected_language"
    private var isUpdatingFromSystem = false

    @Published public var isFollowingSystemLanguage: Bool

    @Published public var currentLanguage: AppLanguage {
        didSet {
            if !isUpdatingFromSystem {
                UserDefaults.standard.set(currentLanguage.rawValue, forKey: languageKey)
                isFollowingSystemLanguage = false
                HapticManager.shared.notification(.success)
            }
            WidgetSync.sync()
        }
    }

    public var followSystemLabel: String {
        tr(
            "跟随系统默认",
            "跟隨系統預設",
            "System Default",
            "システムデフォルト",
            "시스템 기본값",
            "Predeterminado del sistema",
            "Défaut du système",
            "Systemstandard"
        )
    }

    private init() {
        if let saved = UserDefaults.standard.string(forKey: languageKey) {
            self.isFollowingSystemLanguage = false
            self.currentLanguage = AppLanguage.fromCode(saved)
        } else {
            self.isFollowingSystemLanguage = true
            self.currentLanguage = AppLanguage.detectSystemLanguage()
        }
    }

    public func useSystemLanguage() {
        UserDefaults.standard.removeObject(forKey: languageKey)
        isFollowingSystemLanguage = true
        let detected = AppLanguage.detectSystemLanguage()
        if detected != currentLanguage {
            isUpdatingFromSystem = true
            currentLanguage = detected
            isUpdatingFromSystem = false
        }
        HapticManager.shared.notification(.success)
    }

    public func refreshSystemLanguageIfUnset() {
        if UserDefaults.standard.string(forKey: languageKey) == nil {
            isFollowingSystemLanguage = true
            let detected = AppLanguage.detectSystemLanguage()
            if detected != currentLanguage {
                isUpdatingFromSystem = true
                currentLanguage = detected
                isUpdatingFromSystem = false
            }
        }
    }

    nonisolated public static func trWidget(
        _ zh: String,
        _ zhHant: String,
        _ en: String,
        _ ja: String,
        _ ko: String,
        _ es: String,
        _ fr: String,
        _ de: String
    ) -> String {
        AppLanguage.savedFromDefaults().pick(zh, zhHant, en, ja, ko, es, fr, de)
    }

    public func tr(
        _ zh: String,
        _ zhHant: String,
        _ en: String,
        _ ja: String,
        _ ko: String,
        _ es: String,
        _ fr: String,
        _ de: String
    ) -> String {
        currentLanguage.pick(zh, zhHant, en, ja, ko, es, fr, de)
    }

    public func localized(_ key: LocalizedKey) -> String {
        key.value(for: currentLanguage)
    }
}

public enum LocalizedKey {
    // Header & Dashboard
    case appName
    case appSubtitle
    case searchPlaceholder
    case captureDropButton
    case cloudsCount(Int)

    // Bento Modules
    case todoTitle
    case dropsTitle
    case vaultTitle
    case groceryTitle
    case wishlistTitle
    case habitTitle

    // Empty states
    case emptyTodo
    case emptyDrops
    case emptyVault
    case emptyGrocery
    case emptyWishlist
    case emptyHabit
    case statusCompleted
    case statusPending

    // Wishlist Inner
    case tabCooling
    case tabPurchased
    case tabAbandoned
    case totalBudget
    case savedBudget
    case itemsCount(Int)
    case buyAction
    case giveUpAction
    case restoreAction
    case ownedBadge
    case abandonedBadge

    // Settings
    case settingsTitle
    case languageHeader
    case securityHeader
    case hapticsHeader
    case dataHeader
    case aboutHeader
    case biometricGuard(String)
    case biometricActive
    case autoLockBackground
    case hapticsFeedback
    case resetData
    case clearAllData
    case version
    case offlinePrivacyTitle
    case offlinePrivacyBody
    case done
    case cancel
    case save
    case delete
    case edit
    case copy
    case copied
    case share
    case clear
    case clearAll
    case close
    case ok

    public func value(for lang: AppLanguage) -> String {
        switch self {
        case .appName:
            return lang.pick("脑雾收集站", "腦霧收集站", "Brain Sticky", "Brain Sticky", "Brain Sticky", "Brain Sticky", "Brain Sticky", "Brain Sticky")
        case .appSubtitle:
            return lang.pick("今天也把所有琐事交给我吧", "今天也把所有瑣事交給我吧", "Leave all the little chores to me today", "今日も雑事は任せてね", "오늘도 잡일은 내게 맡겨봐요", "Déjame tus pendientes de hoy", "Confie-moi tes tâches du jour", "Überlass mir deine Aufgaben")
        case .searchPlaceholder:
            return lang.pick("搜索脑雾与灵感...", "搜尋腦霧與靈感...", "Search brain fog & notes...", "メモやタスクを検索...", "메모와 할 일 검색...", "Buscar notas y tareas...", "Rechercher notes et tâches...", "Notizen & Aufgaben suchen...")
        case .captureDropButton:
            return lang.pick("收集点滴 🫧", "收集點滴 🫧", "Capture Drop 🫧", "クイック記録 🫧", "빠른 기록 🫧", "Capturar nota 🫧", "Capture rapide 🫧", "Schnellnotiz 🫧")
        case .cloudsCount(let n):
            return lang.pick("\(n) 朵", "\(n) 朵", "\(n) Clouds", "\(n) 件", "\(n) 개", "\(n) Nubes", "\(n) Nuages", "\(n) Wolken")

        case .todoTitle:
            return lang.pick("待办", "待辦", "Todo", "タスク", "할 일", "Tareas", "Tâches", "Aufgaben")
        case .dropsTitle:
            return lang.pick("日常", "日常", "Drops", "メモ", "일상", "Notas", "Notes", "Notizen")
        case .vaultTitle:
            return lang.pick("密码", "密碼", "Vault", "金庫", "보관함", "Claves", "Coffre", "Tresor")
        case .groceryTitle:
            return lang.pick("买菜", "買菜", "Market", "買い物", "장보기", "Compras", "Courses", "Einkauf")
        case .wishlistTitle:
            return lang.pick("剁手", "剁手", "Wishlist", "欲しい物", "위시", "Deseos", "Envies", "Wünsche")
        case .habitTitle:
            return lang.pick("打卡", "打卡", "Check-in", "習慣", "습관", "Hábitos", "Habitudes", "Gewohnheiten")

        case .emptyTodo:
            return lang.pick("脑袋放空，今天超棒 ✨", "腦袋放空，今天超棒 ✨", "Mind is clear, having a great day ✨", "タスク完了、素晴らしい一日を ✨", "마음이 가볍고 멋진 하루예요 ✨", "Mente libre, gran día ✨", "Esprit libre, belle journée ✨", "Kopf frei, super Tag ✨")
        case .emptyDrops:
            return lang.pick("写下此刻的想法...", "寫下此刻的想法...", "Jot down your instant thoughts...", "今のひらめきを書こう...", "지금 떠오른 생각을 적어보세요...", "Anota tus ideas al instante...", "Notez vos idées sur le vif...", "Schreibe deine Gedanken auf...")
        case .emptyVault:
            return lang.pick("钥匙密码已妥善安放 🔒", "鑰匙密碼已妥善安放 🔒", "All passwords secured 🔒", "パスワードは安全に保管中 🔒", "비밀번호가 안전하게 보호 중 🔒", "Claves guardadas 🔒", "Mots de passe sécurisés 🔒", "Passwörter sicher verwahrt 🔒")
        case .emptyGrocery:
            return lang.pick("冰箱满满当当 🥕", "冰箱滿滿噹噹 🥕", "Fridge is fully stocked 🥕", "冷蔵庫はいっぱい 🥕", "냉장고가 가득 찼어요 🥕", "Nevera llena 🥕", "Frigo bien rempli 🥕", "Kühlschrank ist voll 🥕")
        case .emptyWishlist:
            return lang.pick("心如止水，钱包保住啦 🧸", "心如止水，錢包保住啦 🧸", "Peaceful mind, wallet saved 🧸", "物欲なし・お財布安心 🧸", "마음의 평화, 지갑 방어 성공 🧸", "Sin tentaciones 🧸", "Aucune tentation 🧸", "Wunschlos glücklich 🧸")
        case .emptyHabit:
            return lang.pick("点击添加习惯\n如 🏃 跑步 · 💧 喝水 ✨", "點擊新增習慣\n如 🏃 跑步 · 💧 喝水 ✨", "Tap to add habits\ne.g. 🏃 Run · 💧 Water ✨", "タップして習慣を追加\n例: 🏃 走る · 💧 水 ✨", "탭하여 습관 추가\n예: 🏃 달리기 · 💧 물 ✨", "Toca para añadir hábitos\nej. 🏃 Correr · 💧 Agua ✨", "Touchez pour ajouter\nex. 🏃 Courir · 💧 Eau ✨", "Tippen für Gewohnheiten\nz. B. 🏃 Laufen · 💧 Wasser ✨")
        case .statusCompleted:
            return lang.pick("已完成", "已完成", "Done", "完了", "완료", "Hecho", "Fait", "Erledigt")
        case .statusPending:
            return lang.pick("待打卡", "待打卡", "Pending", "未完了", "대기 중", "Pendiente", "À faire", "Offen")

        case .tabCooling:
            return lang.pick("冷静 ⏳", "冷靜 ⏳", "Cooling ⏳", "検討中 ⏳", "고민 중 ⏳", "En pausa ⏳", "En pause ⏳", "Bedenkzeit ⏳")
        case .tabPurchased:
            return lang.pick("已买 🛍️", "已買 🛍️", "Bought 🛍️", "購入済み 🛍️", "구매함 🛍️", "Comprado 🛍️", "Acheté 🛍️", "Gekauft 🛍️")
        case .tabAbandoned:
            return lang.pick("已放弃 🗑️", "已放棄 🗑️", "Passed 🗑️", "見送り 🗑️", "포기함 🗑️", "Descartado 🗑️", "Abandonné 🗑️", "Verworfen 🗑️")
        case .totalBudget:
            return lang.pick("总额", "總額", "Total", "合計", "총액", "Total", "Total", "Gesamt")
        case .savedBudget:
            return lang.pick("已省下", "已省下", "Saved", "節約額", "아낀 금액", "Ahorrado", "Économisé", "Gespart")
        case .itemsCount(let n):
            return lang.pick("\(n)件", "\(n)件", "\(n) items", "\(n)件", "\(n)개", "\(n) ítems", "\(n) art.", "\(n) Pos.")
        case .buyAction:
            return lang.pick("买下 ✨", "買下 ✨", "Buy ✨", "購入する ✨", "구매하기 ✨", "Comprar ✨", "Acheter ✨", "Kaufen ✨")
        case .giveUpAction:
            return lang.pick("放弃 🗑️", "放棄 🗑️", "Pass 🗑️", "見送る 🗑️", "포기하기 🗑️", "Pasar 🗑️", "Passer 🗑️", "Verwerfen 🗑️")
        case .restoreAction:
            return lang.pick("放回冷静 ♻️", "放回冷靜 ♻️", "Restore ♻️", "検討に戻す ♻️", "다시 고민하기 ♻️", "Restaurar ♻️", "Restaurer ♻️", "Wiederherstellen ♻️")
        case .ownedBadge:
            return lang.pick("已拥有 ✨", "已擁有 ✨", "Owned ✨", "入手済み ✨", "보유 중 ✨", "Comprado ✨", "Acquis ✨", "Gekauft ✨")
        case .abandonedBadge:
            return lang.pick("已省钱 🍃", "已省錢 🍃", "Saved 🍃", "節約成功 🍃", "절약 성공 🍃", "Ahorrado 🍃", "Économisé 🍃", "Gespart 🍃")

        case .settingsTitle:
            return lang.pick("设置与偏好", "設定與偏好", "Settings & Preferences", "設定と環境設定", "설정 및 기본 설정", "Ajustes y preferencias", "Paramètres et préférences", "Einstellungen")
        case .languageHeader:
            return lang.pick("语言设置 (Language)", "語言設定 (Language)", "Language", "言語設定 (Language)", "언어 설정 (Language)", "Idioma", "Langue", "Sprache")
        case .securityHeader:
            return lang.pick("安全与生物识别", "安全與生物辨識", "Security & Biometrics", "セキュリティと生体認証", "보안 및 생체 인증", "Seguridad y biometría", "Sécurité et biométrie", "Sicherheit & Biometrie")
        case .hapticsHeader:
            return lang.pick("触觉震动", "觸覺震動", "Haptics", "触覚フィードバック", "햅틱 진동", "Vibración", "Haptique", "Haptik")
        case .dataHeader:
            return lang.pick("外脑数据", "外腦資料", "MindOS Data", "データ管理", "데이터 관리", "Datos de MindOS", "Données MindOS", "MindOS-Daten")
        case .aboutHeader:
            return lang.pick("关于 Brain Sticky & 隐私安全", "關於 Brain Sticky & 隱私安全", "About Brain Sticky & Privacy", "Brain Sticky とプライバシー", "앱 정보 및 개인정보 보호", "Acerca de y privacidad", "À propos et confidentialité", "Über & Datenschutz")
        case .biometricGuard(let name):
            return lang.pick("\(name) 硬件守护", "\(name) 硬體防護", "\(name) Security Guard", "\(name) 保護機能", "\(name) 하드웨어 보안", "Protección \(name)", "Protection \(name)", "\(name)-Schutz")
        case .biometricActive:
            return lang.pick("已激活", "已啟用", "Active", "有効", "활성화됨", "Activo", "Actif", "Aktiv")
        case .autoLockBackground:
            return lang.pick("切出后台自动锁闭钥匙匣", "切出背景自動鎖定鑰匙匣", "Auto-lock vault when backgrounded", "バックグラウンド時に自動ロック", "백그라운드 전환 시 자동 잠금", "Bloquear al ir a segundo plano", "Verrouiller en arrière-plan", "Im Hintergrund automatisch sperren")
        case .hapticsFeedback:
            return lang.pick("触觉震动 (Haptics)", "觸覺震動 (Haptics)", "Haptic Vibration (Haptics)", "触覚振動 (Haptics)", "촉각 진동 (Haptics)", "Respuesta háptica", "Retour haptique", "Haptisches Feedback")
        case .resetData:
            return lang.pick("重置演示模板与示例卡片", "重設示範範本與範例卡片", "Reset demo cards & templates", "サンプルデータに戻す", "예시 데이터로 초기화", "Restablecer tarjetas de ejemplo", "Réinitialiser les exemples", "Beispieldaten wiederherstellen")
        case .clearAllData:
            return lang.pick("清空全部外脑记录", "清空全部外腦記錄", "Clear all MindOS data", "すべてのデータを消去", "모든 기록 삭제", "Borrar todos los datos", "Effacer toutes les données", "Alle Daten löschen")
        case .version:
            return lang.pick("版本", "版本", "Version", "バージョン", "버전", "Versión", "Version", "Version")
        case .offlinePrivacyTitle:
            return lang.pick("🔒 100% 离线隐私架构", "🔒 100% 離線隱私架構", "🔒 100% Offline Privacy Architecture", "🔒 100% オフライン保護", "🔒 100% 오프라인 보안 설계", "🔒 Privacidad 100% sin conexión", "🔒 Confidentialité 100 % hors ligne", "🔒 100 % Offline-Datenschutz")
        case .offlinePrivacyBody:
            return lang.pick(
                "Brain Sticky 秉持纯端侧极简原则，不设立任何中心化数据收集服务器。您的钥匙密码盒经由苹果安全芯片（Secure Enclave）加密存储，完全离线可用。",
                "Brain Sticky 秉持純端側極簡原則，不設立任何中心化資料收集伺服器。您的鑰匙密碼盒經由蘋果安全晶片（Secure Enclave）加密儲存，完全離線可用。",
                "Brain Sticky is designed with zero cloud data collection. Your secrets and passwords are encrypted via Apple Secure Enclave and work 100% offline.",
                "Brain Sticky はクラウドにデータを収集しません。すべてのパスワードは Secure Enclave により暗号化され、完全にオフラインで安全に動作します。",
                "Brain Sticky는 클라우드 서버로 데이터를 수집하지 않습니다. 모든 비밀번호는 Secure Enclave로 암호화되어 100% 오프라인으로 안전하게 작동합니다.",
                "Brain Sticky no recopila datos en la nube. Todas tus claves y notas se cifran localmente mediante Secure Enclave.",
                "Brain Sticky ne collecte aucune donnée dans le cloud. Vos secrets sont chiffrés localement via Secure Enclave et utilisables 100 % hors ligne.",
                "Brain Sticky sammelt keine Daten in der Cloud. Deine Passwörter werden lokal via Secure Enclave verschlüsselt und funktionieren 100 % offline."
            )
        case .done:
            return lang.pick("完成", "完成", "Done", "完了", "완료", "Listo", "Terminé", "Fertig")
        case .cancel:
            return lang.pick("取消", "取消", "Cancel", "キャンセル", "취소", "Cancelar", "Annuler", "Abbrechen")
        case .save:
            return lang.pick("保存", "儲存", "Save", "保存", "저장", "Guardar", "Enregistrer", "Speichern")
        case .delete:
            return lang.pick("删除", "刪除", "Delete", "削除", "삭제", "Eliminar", "Supprimer", "Löschen")
        case .edit:
            return lang.pick("修改", "修改", "Edit", "編集", "수정", "Editar", "Modifier", "Bearbeiten")
        case .copy:
            return lang.pick("复制", "複製", "Copy", "コピー", "복사", "Copiar", "Copier", "Kopieren")
        case .copied:
            return lang.pick("已复制", "已複製", "Copied", "コピー済み", "복사됨", "Copiado", "Copié", "Kopiert")
        case .share:
            return lang.pick("分享", "分享", "Share", "共有", "공유", "Compartir", "Partager", "Teilen")
        case .clear:
            return lang.pick("清空", "清空", "Clear", "クリア", "비우기", "Limpiar", "Effacer", "Leeren")
        case .clearAll:
            return lang.pick("清空全部", "全部清空", "Clear All", "すべて削除", "모두 삭제", "Vaciar todo", "Tout effacer", "Alles löschen")
        case .close:
            return lang.pick("关闭", "關閉", "Close", "閉じる", "닫기", "Cerrar", "Fermer", "Schließen")
        case .ok:
            return lang.pick("确定", "確定", "OK", "OK", "확인", "Aceptar", "OK", "OK")
        }
    }

    var chineseValue: String { value(for: .chinese) }
    var englishValue: String { value(for: .english) }
    var spanishValue: String { value(for: .spanish) }
}
