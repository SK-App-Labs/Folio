# Folio — Shared Domain Models & Repository Contracts

All files declared in this specification reside in `com.folioledger.app.domain.*` and define the contract between data persistence and UI layers.

## 1. Core Value Classes & Enums (`com.folioledger.app.domain.model`)

```kotlin
package com.folioledger.app.domain.model

@JvmInline
value class MinorMoney(val amountMinor: Long) : Comparable<MinorMoney> {
    operator fun plus(other: MinorMoney): MinorMoney = MinorMoney(Math.addExact(amountMinor, other.amountMinor))
    operator fun minus(other: MinorMoney): MinorMoney = MinorMoney(Math.subtractExact(amountMinor, other.amountMinor))
    operator fun unaryMinus(): MinorMoney = MinorMoney(Math.negateExact(amountMinor))
    val isPositive: Boolean get() = amountMinor > 0L
    val isNegative: Boolean get() = amountMinor < 0L
    val isZero: Boolean get() = amountMinor == 0L
    override fun compareTo(other: MinorMoney): Int = amountMinor.compareTo(other.amountMinor)
    companion object {
        val ZERO = MinorMoney(0L)
    }
}

enum class NumberGroupingSystem { INTERNATIONAL, INDIAN }

data class CurrencySpec(
    val code: String,          // e.g. "INR", "USD", "EUR", "JPY", "KWD", "SAR"
    val symbol: String,        // e.g. "₹", "$", "€", "¥", "KD", "SAR"
    val displayName: String,
    val fractionDigits: Int,   // 2 for INR/USD/EUR, 0 for JPY, 3 for KWD
    val defaultGrouping: NumberGroupingSystem
)

enum class AccountGroup(val isLiabilityByDefault: Boolean) {
    CASH(false),
    BANK_ACCOUNT(false),
    DEBIT_CARD(false),
    CREDIT_CARD(true),
    SAVINGS(false),
    PREPAID_WALLET(false),
    INVESTMENT(false),
    OVERDRAFT(true),
    LOAN(true),
    OTHER(false)
}

enum class TransactionType {
    INCOME,
    EXPENSE,
    TRANSFER,
    CC_SETTLEMENT,
    REFUND,
    OPENING_BALANCE,
    RECONCILIATION
}

enum class CategoryType { INCOME, EXPENSE }

enum class BudgetPeriodType { WEEKLY, BI_WEEKLY, MONTHLY, QUARTERLY, ANNUAL, CUSTOM }

enum class BudgetWindowStatus { UPCOMING, ACTIVE, COMPLETED }

enum class AutoBackupRetention { TEN_SESSIONS, THIRTY_DAYS, NINETY_DAYS }

enum class FiscalYearType { CALENDAR_YEAR, APRIL_FISCAL_YEAR, JULY_FISCAL_YEAR, CUSTOM_RANGE }

enum class RepeatFrequency {
    EVERY_DAY, WEEKDAYS, WEEKENDS, EVERY_WEEK, EVERY_2_WEEKS, EVERY_4_WEEKS,
    EVERY_MONTH, END_OF_MONTH, EVERY_2_MONTHS, EVERY_3_MONTHS, EVERY_4_MONTHS,
    EVERY_6_MONTHS, ANNUALLY
}
```

## 2. Primary Domain Entities (`com.folioledger.app.domain.model`)

```kotlin
@Immutable
data class AccountSummary(
    val id: Long,
    val name: String,
    val groupType: AccountGroup,
    val currencyCode: String,
    val currentBalance: MinorMoney,          // For Credit Card: negative when owing debt
    val creditLimit: MinorMoney? = null,
    val creditCardStatementPayable: MinorMoney? = null,      // Amount due for closed statement cycle
    val creditCardPriorOverduePayable: MinorMoney? = null,   // Unpaid overdue debt from prior cycles
    val creditCardUnbilledAmount: MinorMoney? = null,        // Unbilled spend in active cycle
    val settlementDayOfMonth: Int? = null,
    val paymentDueDayOfMonth: Int? = null,
    val parentAccountId: Long? = null,                       // Used by DEBIT_CARD
    val debitCardPeriodSpend: MinorMoney? = null,            // Current financial month spend via Debit Card
    val includeInNetWorth: Boolean = true,
    val isArchived: Boolean = false,
    val colorHex: String = "#10B981",
    val iconName: String = "account_balance_wallet",
    val isPinned: Boolean = false,
    val sortOrder: Int = 0,
    val investedPrincipal: MinorMoney? = null,
    val unrealizedPnl: MinorMoney? = null,
    val returnPercentage: Float? = null,
)

data class NetWorthOverview(
    val totalAssets: MinorMoney,
    val totalLiabilities: MinorMoney,
    val netWorth: MinorMoney,
    val accountsByGroup: Map<AccountGroup, List<AccountSummary>>
)

data class CategoryNode(
    val id: Long,
    val name: String,
    val type: CategoryType,
    val parentId: Long?,
    val iconName: String,
    val colorHex: String,
    val subcategories: List<CategoryNode> = emptyList()
)

data class SplitLineItem(
    val id: Long = 0L,
    val categoryId: Long,
    val categoryName: String = "",
    val amount: MinorMoney,
    val note: String = ""
)

data class TransactionItem(
    val id: Long,
    val type: TransactionType,
    val timestampEpochMillis: Long,
    val ledgerDateEpochDay: Long,
    val amount: MinorMoney,
    val currencyCode: String,
    val accountId: Long,
    val accountName: String,
    val transferToAccountId: Long?,
    val transferToAccountName: String?,
    val transferFee: MinorMoney,
    val categoryId: Long?,
    val categoryName: String?,
    val parentCategoryName: String?,
    val categoryColorHex: String?,
    val categoryIconName: String?,
    val isSplit: Boolean,
    val splits: List<SplitLineItem>,
    val tags: List<String>,
    val payeeOrDescription: String,
    val note: String,
    val installmentIndex: Int?,
    val installmentTotalCount: Int?
)

data class PeriodLedgerSummary(
    val startEpochDay: Long,
    val endEpochDay: Long,
    val totalIncome: MinorMoney,
    val totalExpense: MinorMoney,
    val netCashflow: MinorMoney,
    val carryOverFromPreviousPeriod: MinorMoney
)

data class CategorySpendStat(
    val categoryId: Long,
    val categoryName: String,
    val colorHex: String,
    val iconName: String,
    val netAmount: MinorMoney,
    val percentageOfTotal: Float, // 0f..100f for UI display only
    val transactionCount: Int
)

@Immutable
data class BudgetProgress(
    val budgetId: Long,
    val categoryId: Long?, // null = Overall Budget
    val categoryName: String,
    val customName: String = "",
    val colorHex: String,
    val periodType: BudgetPeriodType = BudgetPeriodType.MONTHLY,
    val periodStartEpochDay: Long = 0L,
    val periodEndEpochDay: Long = 0L,
    val periodLabel: String = "",
    val windowStatus: BudgetWindowStatus = BudgetWindowStatus.ACTIVE,
    val baseLimitAmount: MinorMoney = MinorMoney.ZERO,
    val rolloverAmount: MinorMoney = MinorMoney.ZERO,
    val limitAmount: MinorMoney,     // Effective limit = baseLimitAmount + rolloverAmount
    val spentAmount: MinorMoney,
    val remainingAmount: MinorMoney, // Effective limit - spentAmount
    val usagePercentage: Float,
    val alertThresholdPercent: Int = 80,
    val rolloverEnabled: Boolean = false,
    val rolloverIncludeDeficit: Boolean = false,
    val startDateEpochDay: Long? = null,
    val endDateEpochDay: Long? = null,
)

data class RecurringCommitmentItem(
    val id: Long,
    val title: String,
    val type: TransactionType,
    val amountMinor: Long,
    val currencyCode: String,
    val accountId: Long,
    val transferToAccountId: Long?,
    val categoryId: Long?,
    val frequency: RepeatFrequency,
    val startDateEpochDay: Long,
    val nextOccurrenceEpochDay: Long,
    val endDateEpochDay: Long?,
    val payeeOrDescription: String,
    val note: String,
    val isActive: Boolean
)

@Immutable
data class SecondaryCurrency(
    val code: String,
    val exchangeRateToPrimary: Double,
)

@Immutable
data class UserPreferences(
    val primaryCurrencyCode: String = "INR",
    val secondaryCurrencies: List<SecondaryCurrency> = emptyList(),
    val numberGrouping: NumberGroupingSystem = NumberGroupingSystem.INDIAN,
    val hidePrimaryCurrencySymbol: Boolean = false,
    val monthStartDay: Int = 1,         // 1..28
    val weekStartDayIso: Int = 1,       // 1 = Monday, 7 = Sunday
    val subcategoriesEnabled: Boolean = true,
    val carryOverEnabled: Boolean = false,
    val themeMode: String = "SYSTEM",   // SYSTEM, LIGHT, SEPIA, SLATE_GRAY, DARK, AMOLED_BLACK
    val dynamicColorEnabled: Boolean = false,
    val accentPalette: String = "EMERALD", // EMERALD, COBALT, INDIGO, PURPLE, ROSE, LIME, CYAN, BRONZE, TEAL, CRIMSON, AMBER, SLATE
    val biometricLockEnabled: Boolean = false,
    val isSupporter: Boolean = false,
    val supporterTier: String? = null,
    val lastBackupEpochMillis: Long? = null,
    val autoBackupEnabled: Boolean = true,
    val autoBackupPublicMirrorEnabled: Boolean = false,
    val autoBackupRetention: AutoBackupRetention = AutoBackupRetention.THIRTY_DAYS,
    val cardMilestonesJson: String = "{}",
    val iconPackTheme: String = "MATERIAL_FILLED",
    val monthlySavingsTargetMinor: Long = 0L,
    val savingsGoalsJson: String = "{}",
    val hasSeenWelcomeSheet: Boolean = false,
    val isDemoModeActive: Boolean = false,
    val hasStashedRealLedger: Boolean = false,
    val remindersEnabled: Boolean = false,
    val ccReminderLeadDays: Int = 3,
    val billReminderLeadDays: Int = 1,
    val reminderHourOfDay: Int = 9,
    val reminderMinute: Int = 0,
    val hideAmountsOnLockScreen: Boolean = false,
    val dailyLogReminderEnabled: Boolean = false,
    val dailyLogReminderHour: Int = 20,
    val dailyLogReminderMinute: Int = 30,
    val dailyLogReminderDaysMask: Int = 0b1111111, // Mon..Sun bitmask
    val dailyLogReminderSkipIfLoggedToday: Boolean = true,
    val dailyLogReminderSnoozeMinutes: Int = 60,   // 15, 30, 60, 120
    val dailyLogReminderMessage: String = "",
    val safMirrorEnabled: Boolean = false,
    val safMirrorTreeUri: String? = null,
    val safMirrorFolderDisplayName: String? = null,
    val safMirrorEncryptEnabled: Boolean = false,
    val lastSafMirrorEpochMillis: Long? = null,
    val safMirrorErrorCode: String? = null,
)
```

> **Note:** Additional modularized domain contracts reside alongside `DomainModels.kt` and `DomainEnumsAndMoney.kt` under `com.folioledger.app.domain.model`: `CsvImportPreset.kt`, `DueReminderModels.kt`, `LedgerDomainModels.kt`, `PassbookDomainModels.kt`, and `StatsAndAnalyticsModels.kt`.

## 3. Repository Interfaces (`com.folioledger.app.domain.repository`)

- **AccountRepository**: Observe NetWorthOverview and active accounts (`observeAllAccounts`, `getActiveAccountsSnapshot`), create/update/archive accounts, settle credit card statement.
- **TransactionRepository**: Observe daily/calendar/weekly/monthly transactions, insert/update/delete single, split, refund, transfer, and installment-plan transactions, search & multi-filter, payee autocomplete suggestions.
- **CategoryAndTagRepository**: Observe category trees, manage categories, subcategories, tags, and bookmarks.
- **AnalyticsAndBudgetRepository**: Observe PeriodLedgerSummary, category breakdown stats, 6-month trend bars, note/tag rankings, multi-cadence/rollover BudgetProgress, and `observeActiveRecurringCommitments()`.
- **SettingsAndBackupRepository**: Observe/update UserPreferences, export/import CSV, create/inspect/restore `.zip` and encrypted `.folio` backups, manage SAF auto-mirroring, and control Demo Mode transitions.

## 4. Demo Mode & Sandbox Contracts (`com.folioledger.app.data.demo`)

```kotlin
class DemoModeManager(
    private val context: Context,
    private val database: FolioDatabase,
    private val userPreferences: UserPreferencesDataSource,
    private val backupEngine: DatabaseBackupEngine,
    private val backupMutex: Mutex = Mutex(),
) {
    fun isStashAvailable(): Boolean
    suspend fun enterDemoMode(primaryCurrencyCode: String? = null): Result<Unit>
    suspend fun exitDemoMode(): Result<Unit>
}
```

> `UserPreferences.isDemoModeActive` and `UserPreferences.hasStashedRealLedger` expose reactive state via `SettingsAndBackupRepository`.

## 5. Extracted UI State Models & Domain Models
- **`AccountsUiModels.kt`**: `AccountEditorDialogState`, `SettlementAmountPreset`, `CreditCardSettlementSheetState`, `ReconcileBalanceDialogState`, `AccountsUiState` (passbook models reside in `domain.model.PassbookDomainModels`)
- **`TransactionEntryUiModels.kt`**: `SplitLineDraft`, `TransactionEntryUiState` (installment/split domain models reside in `domain.model.DomainModels`)
- **`SettingsUiModels.kt`**: `CategoryEditorDialogState`, `FileExportSuccessUiModel`, `BackupSnapshotDisplayItem`, `SettingsUiState`
- **`StatsAndBudgetsUiModels.kt`**: `StatsSubTab`, `BudgetEditorDialogState`, `CategoryDrillDownState`, `StatsAndBudgetsUiState`

