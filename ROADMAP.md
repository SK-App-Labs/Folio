# Folio Ledger — Production Release Roadmap

Folio is an offline-first personal finance, budgeting, and double-entry ledger application for Android built with Jetpack Compose, Material 3, Room SQLite, and DataStore.

---

## ✅ Completed Feature Milestones

### M10: Secondary Currencies, PDF Statements & Auto-Backup Engine (v1.3.0)
- `[x]` **Multi-Currency Engine**: Custom secondary currencies with user-defined exchange rates and dynamic net worth valuation.
- `[x]` **Vector PDF Generator**: Zero-dependency Android Skia vector PDF generator for branded bank-style passbooks and universal annual tax statements.
- `[x]` **Tiered Rolling Auto-Backup**: Automated rolling session backups with 30-day tiered retention (hourly, daily, weekly) and dual local/SAF restore.
- `[x]` **Modular Data Sheets**: Bottom sheets for spreadsheet export/import, transfer & manual backup, and automated backup management.

### M11: Credit Cards Cockpit & Predictive Financial Intelligence Suite (v1.4.0)
- `[x]` **Credit Cards Cockpit (`StatsSubTab.CREDIT_CARDS`)**: Statement cycle timeline, bureau utilization threshold calibration (30% benchmark), smart swipe headroom, and debt-free milestone banner.
- `[x]` **Net Worth Velocity & Emergency Runway**: Monthly trajectory delta, burn rate, and runway calculation in months (`computeEmergencyRunway`).
- `[x]` **Merchant & Payee Intelligence**: Dual sort by outlay vs. frequency, 6-month historical trends, cadence detection, and drill-down inspection sheet.
- `[x]` **Events, Trips & Reimbursements Hub**: Smart mode detection in Tags (reimbursable claim netting vs. trip burn rate, 1-tap receipt drill-down).
- `[x]` **Discretionary Safe-to-Spend & 14-Day Overdraft Radar**: Real-time unencumbered cash protecting card debt and recurring commitments with proactive shortfall alerts.

### M12: Interactive Demo Mode, Auto-Stash Sandbox & Codebase Modularization (v1.5.0)
- `[x]` **Express Onboarding**: Welcome sheet for currency discovery, number grouping selection, and 1-tap interactive demo seeding.
- `[x]` **Headless Demo Sandbox**: `DemoModeManager` & `DemoDataSeeder` with atomic auto-stash to `filesDir/demo_stash/pre_demo_real_ledger.zip` (with `noBackupFilesDir` legacy fallback) and reverse-topological table resets.
- `[x]` **Architectural Decomposition**: 26-phase modularization of ViewModels, bottom sheets, dialogs, and domain calculators.
- `[x]` **Zero-Allocation Canvas Charts**: Zero-allocation Compose Canvas rendering for buttery 60/120 FPS UI responsiveness.
- `[x]` **Comprehensive QA Test Suite**: 240+ passing JVM unit tests covering persistence, demo mode, backup retention, PDF preset resolution, domain calculators, and ViewModels.

### M13: Local Bill & Credit Card Due Reminders (v1.6.0)
- `[x]` **Zero-Network Push Engine**: Native Android `WorkManager` daily background worker (`DueRemindersWorker` & `DueRemindersScheduler`) scheduled at user's preferred time (default 09:00 AM).
- `[x]` **Isolated Domain Evaluator**: `DueRemindersEvaluator` unit-tested across overdue alerts, notice windows, and zero-balance skip rules.
- `[x]` **Dedicated Notification Channels**: `folio_channel_credit_cards` and `folio_channel_recurring_bills` with Android 13+ `POST_NOTIFICATIONS` runtime permission flow.
- `[x]` **1-Tap Deep Linking**: Actionable notification buttons ("Settle Now" pre-filling `CreditCardSettlementSheet` and "Log Payment" opening `TransactionEntrySheet`).
- `[x]` **Biometric Guard Protection**: Strict authentication check preventing unauthorized ledger access from notification taps when app lock is active.

### M14: Payee Autocomplete & Predictive Smart Fill Engine (v1.8.0)
- `[x]` **Search-as-You-Type Autocomplete**: High-speed ranking over historical payees using Tier 1 prefix, Tier 2 word-boundary, and Tier 3 substring matching.
- `[x]` **Self-Healing Canonical Casing**: SQLite CTE and aggregate query grouping preserving canonical casing with zero database migrations.
- `[x]` **Predictive Metadata Autofill**: Non-destructive auto-fill of Category, Subcategory, Account, and Tags based on the payee's latest entry, strictly preserving any entered amount.
- `[x]` **Multi-Currency Safety**: Currency mismatch guards preventing inappropriate account substitution across different currency accounts.
- `[x]` **IME-Docked Suggestion Strip**: Smooth 120 FPS suggestion strip above the software keypad with 1-tap Undo banner.

### M15: Multi-Cadence & Rollover Budgets Engine (v1.9.0)
- `[x]` **Multi-Cadence Cadence Support**: Native budgeting across Weekly, Bi-Weekly, Monthly, Quarterly, Annual, and Custom Date Range cycles (`BudgetPeriodType`).
- `[x]` **Zero-Drift Rollover Engine**: Pure Kotlin `BudgetWindowAndRolloverCalculator` replaying completed historical periods dynamically using Long minor units exclusively.
- `[x]` **Room v6 Schema Migration (`MIGRATION_5_6`)**: Rebuilt `budgets` table to drop single-category uniqueness, enabling concurrent cadences and multiple custom date-range budgets.
- `[x]` **Pacing Progress Indicators**: Visual pacing indicators showing target vs. actual spend rates over time.
- `[x]` **Trips & Custom Budgets Section**: Pinned UI section with dynamic status badges (`Upcoming`, `Active · Day X of Y`, `Completed`).

### M16: 14-App Competitor CSV Migration Presets & Universal Parser (v1.9.0)
- `[x]` **100% Offline Pre-Normalization Bridge**: Universal migration tool supporting 14 top personal finance applications:
  - *Primary Featured*: Ivy Wallet, Cashew, Money Manager (Realbyte), Wallet by BudgetBakers, Money Lover, and YNAB.
  - *Secondary*: Intuit Mint, Spendee, Monefy, 1Money, Bluecoins Finance, Financisto, Money Manager (KTW), and Fortune City.
- `[x]` **Robust Delimiter & BOM Detection**: Pure JVM parser (`CompetitorCsvParser`) with automatic UTF-8 / UTF-16 BOM detection, RFC 4180 quote-aware delimiter resolution (comma, semicolon, tab), and regex-based DMY vs. MDY date order disambiguation.
- `[x]` **Shared Transfer Consolidator**: Intelligent pair matching uniting separate 2-row transfer entries into unified `TRANSFER` entities with cross-currency support.
- `[x]` **Decoupled Identity Guarantee**: External CSV identifiers are never mapped to SQLite auto-increment IDs, protecting existing ledger data from overwrites.

### M17: Jetpack Glance Home Screen Widgets & Quick Settings Tile (v1.9.0)
- `[x]` **Event-Driven Architecture**: Glance AppWidgets running with zero background polling wakeups (`updatePeriodMillis="0"`), updated exclusively via Room database invalidation and preference observers.
- `[x]` **Quick-Add Strip Widget (4×1 & 4×2)**: Instant 1-tap launchers for Expense, Income, and Transfer, with expanded mode displaying top bookmarked transaction presets.
- `[x]` **Safe-to-Spend & Daily Pulse Widget (2×2 & 4×2)**: Live discretionary spending cash, financial status tone (`SAFE`, `WARNING`, `CRITICAL`), liquidity breakdown, and upcoming card due date alerts.
- `[x]` **Privacy Eye Mask Toggle**: 1-tap interactive balance masking (`ToggleWidgetPrivacyAction`) with instance-level persistence and automatic sync with biometric lock preferences.
- `[x]` **Android Quick Settings Tile**: System pull-down shade tile (`FolioQuickAddTileService`) for instant transaction logging.
- `[x]` **Dynamic Theme & Glance `1.2.0` Previews**: Dedicated Day/Night RemoteViews fallbacks (`previewLayout`), privacy-safe generated `providePreview` compositions (`setWidgetPreviews`), and runtime theme synchronization with Folio's 6 theme modes and 12 accent palettes.

### M18: Google Play Billing Patron Tip Jar & In-Sheet Purchase Restoration (v1.9.0)
- `[x]` **Zero-Network In-App Purchases**: Integrates `billing-ktx` (`8.3.0`) client via Android IPC Binder to Google Play Services, preserving release builds with zero internet permissions.
- `[x]` **Localized Pricing**: Dynamic regional pricing fetched from Google Play cache across 170+ countries.
- `[x]` **Patron SKUs**: In-app supporter products (`folio_tip_coffee`, `folio_tip_supporter`, `folio_tip_patron`).
- `[x]` **In-Sheet Purchase Restoration**: "Restore Purchases" action querying Google Play to automatically re-unlock supporter badges on new devices.

### M19: Encrypted `.folio` Backups, SAF Auto-Mirror & Daily Log Reminders (v1.9.0)
- `[x]` **AES-256-GCM Encrypted `.folio` Backups (`BackupCryptoEngine`)**: Zero-dependency `FOLIOENC` v1 binary envelope with full-header GCM AAD, `PBKDF2WithHmacSHA256` (`310_000` iterations), and strict password validation/zeroization.
- `[x]` **Zero-Permission SAF Folder Auto-Mirror (`SafBackupMirrorEngine`, `AutoMirrorKeyVault`)**: Atomic `.tmp` staging to user-chosen `OpenDocumentTree` folders with AndroidKeyStore-backed encryption and App Lock privacy gating.
- `[x]` **Customizable Daily Transaction Log Reminder (`DailyLogReminderWorker`)**: Opt-in local reminder with ISO weekday bitmask, `skipIfLoggedToday` suppression, and background `"Snooze"` presets without opening the app.

### M20: Material 3 Expressive UI, Adaptive Rail, Privacy Audit & Currency Display (v1.9.0)
- `[x]` **Adaptive Navigation & Material 3 Expressive (`NavigationSuiteScaffold`, `FolioChromeIcons`)**: Responsive `NavigationRail` on screens `>= 600dp`, Material Symbols Rounded chrome icons, connected `ToggleButton` groups, and scroll-aware `64.dp` squircle Add FAB (`FabScrollVisibilityController`).
- `[x]` **In-App Zero-Network Verification Card (`ZeroNetworkAuditEvaluator`)**: Live runtime `PackageManager` permission check surfaced inside *Settings → Security & Privacy* alongside reorganized 8-card Settings architecture.
- `[x]` **Preference Toggle to Hide Currency Symbols** ([#19](https://github.com/SK-App-Labs/Folio/issues/19)): Opt-in `hidePrimaryCurrencySymbol` display toggle (`CurrencyDisplayPolicy`) hiding primary currency symbols across screens and widgets while keeping foreign currencies and PDFs explicit.
- `[x]` **13-Locale UI Parity & Hardening**: Full localization parity across all 13 `values*` bundles, `core-splashscreen` `1.2.0` hardened exit animation, and **69 test files / 764 JVM unit tests**.

---

## 🔮 Upcoming Feature Milestones

### Phase 1: High-Priority Fast Logging & Automation (v1.9.5 / v2.0)
- `[ ]` **Opt-In On-Device Notification Capture & Pending Inbox** ([#1](https://github.com/SK-App-Labs/Folio/issues/1)): 100% offline `NotificationListenerService` parsing bank/card/UPI payment notifications into a `pending_inbox_entries` Room table with 1-tap Approve/Edit/Dismiss using `PayeeAutofillResolver`.
- `[ ]` **1-Tap Recurring / Frequent Quick-Log Bar** ([#2](https://github.com/SK-App-Labs/Folio/issues/2) / [#25](https://github.com/SK-App-Labs/Folio/issues/25)): Surfaces top 3–4 micro-expense presets (e.g. "Coffee · ₹150") at the top of `TransactionEntrySheet` with progressive disclosure "More Options" drawer for ultra-fast daily expense logging *(Note: 1-tap bookmark presets on the 4×2 Quick-Add home screen widget shipped in v1.9.0)*.
- `[ ]` **Auto-Balancing Loan / EMI Split & Amortization Tracker** ([#3](https://github.com/SK-App-Labs/Folio/issues/3)): Atomic Principal vs. Interest split ($P = \text{EMI} - \text{Interest}$) on loan transfers with amortization progress and interest saved simulator.
- `[ ]` **Zero-Pollution "Split with Friends / IOU" Reimbursements** ([#4](https://github.com/SK-App-Labs/Folio/issues/4)): Tag reimbursable portions of shared expenses ("Owed by [Person]") with 1-tap "Mark Settled" that nets incoming funds without inflating Income or distorting category budgets.
- `[ ]` **1-Tap "Stealth / Discreet Mode" Balance Masking** ([#10](https://github.com/SK-App-Labs/Folio/issues/10)): Header eye toggle icon masking all monetary figures (`••••••`) across accounts and passbooks for discreet logging in public.
- `[ ]` **Multi-Select Bulk Transaction Actions** ([#7](https://github.com/SK-App-Labs/Folio/issues/7)): Long-press selection mode in Passbook/Search to batch recategorize, batch add/remove tags, batch change account, or batch delete with Room database atomicity.
- `[ ]` **Smart Search Enhancements & Export Filtered Results** ([#12](https://github.com/SK-App-Labs/Folio/issues/12)): 1-tap export of active search/filter results to CSV or PDF with saved search filter query presets.

### Phase 2: Enhanced Analytics, Storage & Workstation Experience (v2.0)
- `[ ]` **90-Day Projected Cashflow Timeline & Balance Forecast** ([#5](https://github.com/SK-App-Labs/Folio/issues/5)): 30/60/90-day balance forecast line chart projecting recurring bills, card statement dues, and scheduled EMIs forward.
- `[ ]` **Local-Only Compressed Receipt & Warranty Vault** ([#6](https://github.com/SK-App-Labs/Folio/issues/6)): Attach 1–3 photo receipts via Android Photo Picker, compressed locally to WebP (~80–150 KB) and bundled/restored inside Folio's ZIP backup engine.
- `[ ]` **Adaptive Tablet / Foldable / Chromebook Two-Pane Layout** ([#8](https://github.com/SK-App-Labs/Folio/issues/8)): `WindowSizeClass` two-pane Master-Detail layout for workstation experience on tablets, foldables, and Chromebooks *(Note: adaptive `NavigationSuiteScaffold` `NavigationRail` on `>= 600dp` shipped in v1.9.0)*.
- `[ ]` **Multi-Page Annual "Year in Review" Executive PDF Report** ([#9](https://github.com/SK-App-Labs/Folio/issues/9)): 12-month Net Worth trajectory, monthly Income vs. Expense bar chart, Savings Rate %, Top 10 Categories & Merchants, and Tax-tagged summary.
- `[ ]` **Two-Tier Custom Category Icon & Emoji Picker** ([#11](https://github.com/SK-App-Labs/Folio/issues/11)): Category Editor icon picker with reverse emoji-to-vector mapping and direct Unicode emoji badge fallback.
- `[ ]` **Commas in Amount Entry Fields** ([#15](https://github.com/SK-App-Labs/Folio/issues/15)): Live thousands-separator formatting (`10,00,000` / `1,000,000`) inside amount input fields respecting user's `NumberGroupingSystem`.
- `[ ]` **Custom Account Rearranging & Re-Ordering** ([#16](https://github.com/SK-App-Labs/Folio/issues/16)): Manual drag-and-drop or custom sort order using existing `sortOrder` column in `AccountEntity`.
- `[ ]` **Cross-Currency & Multi-Currency Account Transfers** ([#17](https://github.com/SK-App-Labs/Folio/issues/17)): Direct 1-click transfers between accounts of different currencies (e.g. INR → USD) using exchange rate conversions.

### Phase 3: Customization, Onboarding & Community Feedback Polish (v2.1+)
- `[ ]` **Ethical In-App Review Trigger** ([#14](https://github.com/SK-App-Labs/Folio/issues/14)): Non-nagging "Enjoying Folio?" card inside Settings after 14 days and 25+ logged transactions with zero-network safeguards.
- `[ ]` **12h / 24h Time Format Preference & System Clock Sync** ([#21](https://github.com/SK-App-Labs/Folio/issues/21)): Time format toggle in Settings → Regional Format with automatic system 24-hour clock sync.
- `[ ]` **Account Notes & Reference Memo Field** ([#22](https://github.com/SK-App-Labs/Folio/issues/22)): Optional notes/memo field on individual accounts for bank details, routing numbers, or card perks.
- `[ ]` **In-App Font Size Scaling Preference & Accessibility Audit** ([#23](https://github.com/SK-App-Labs/Folio/issues/23)): In-app font scaling preference and Compose layout audit across 1.0x, 1.3x, and 1.5x Android system font scales.
- `[ ]` **Opt-In Zero-Amount ($0 / ₹0) Diary & No-Spend Logging** ([#24](https://github.com/SK-App-Labs/Folio/issues/24)): Opt-in setting to allow $0 single entries with a mandatory Note or Payee for diary and no-spend tracking.
- `[ ]` **CSV Import & PDF Export Discoverability** ([#26](https://github.com/SK-App-Labs/Folio/issues/26)): Prominent migration CTA on Welcome sheet and Settings for 14 competitor CSV presets and PDF exports.
- `[ ]` **Contextual Onboarding Guidance & German Localization Polish** ([#27](https://github.com/SK-App-Labs/Folio/issues/27)): Audit `values-de` German financial translations and add contextual info tooltips for advanced accounting terms.
- `[ ]` **First-Week Local SAF Backup Nudge & Device Migration Guide** ([#28](https://github.com/SK-App-Labs/Folio/issues/28)): Subtle Settings nudge banner after 7 days and in-app migration guide explaining offline ZIP backup restoration.
- `[ ]` **Direct Editing & Deletion of Valuation Adjustments** ([#18](https://github.com/SK-App-Labs/Folio/issues/18)): Direct editing/deletion of `RECONCILIATION` transactions in Passbook with automatic balance recalculation.
- `[ ]` **Distinct Assets vs. Liabilities Account Grouping** ([#20](https://github.com/SK-App-Labs/Folio/issues/20)): Separate Asset accounts (Cash, Bank, Investments) from Liabilities (Credit Cards, Loans) in collapsible sections on the Accounts screen.
- `[ ]` **Cosmetic Supporter Appreciation Perks** ([#13](https://github.com/SK-App-Labs/Folio/issues/13)): Alternate minimalist launcher icons (`<activity-alias>`), collector accent themes, and custom ledger nameplate on PDF headers for Tip Jar supporters.
- `[ ]` **FOSS Product Flavor & F-Droid Reproducible Build Support**: Decouple Google Play dependencies into a `play` flavor while providing a clean `foss` flavor for F-Droid / IzzyOnDroid distribution.
