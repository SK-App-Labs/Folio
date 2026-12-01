# Security Policy

## Zero-Network Architecture

Folio is built on a **100% offline, zero-network architecture**:

- Both `android.permission.INTERNET` and `android.permission.ACCESS_NETWORK_STATE` are explicitly stripped at manifest merge time via `tools:node="remove"` in [`app/src/main/AndroidManifest.xml`](app/src/main/AndroidManifest.xml).
- No analytics, telemetry, crash-reporting SDKs, or remote network endpoints exist anywhere in the application.
- In-app Tip Jar billing interacts exclusively with Google Play Services via local Android IPC Binder (`com.android.vending.BILLING`) without app-level network access.
- **In-App Runtime Verification:** Open *Settings → Security & Privacy* to view the **Zero-Network Verification Card** (`ZeroNetworkAuditEvaluator`), which inspects the installed APK's live `PackageManager` permissions on-device and fails closed if any network permission is detected.
- All ledger records, categories, budgets, backups, and preferences stay strictly on-device in private application storage or user-selected Storage Access Framework (SAF) locations.

## Local Storage, Encryption & Biometric Security

- **Database Protection:** Financial records are stored in local Room SQLite databases inside Android's private app sandbox.
- **Encrypted Backups & SAF Auto-Mirror:** Manual exports and SAF external-folder auto-mirrors support optional **AES-256-GCM encrypted `.folio` archives** (`BackupCryptoEngine`, `FOLIOENC` v1 envelope with full-header GCM AAD and `PBKDF2WithHmacSHA256` at `310_000` iterations, or `AndroidKeyStore`-backed `AutoMirrorKeyVault` in `noBackupFilesDir/folio_mirror_key.bin`).
- **Biometric Guard:** When biometric lock is enabled, `BiometricPrompt` authentication is enforced before accessing ledger balances, accounts, settlements, or transaction entry screens, and `FLAG_SECURE` prevents screen capture when lock/masking options are active.
- **Privacy Masking:** Balances and widget summaries can be masked (`••••••`) across the app, lock screen notifications, and home screen widgets. When biometric lock is enabled, public backup mirroring and plaintext SAF auto-mirroring are automatically disabled.
- **Authenticated Deep Links:** Home screen widgets and the Quick Settings tile route through `MainActivity` / `MainLockViewModel` so biometric authentication cannot be bypassed.

## Supported Versions

Only the latest release receives security fixes and updates:

| Version | Supported |
| :--- | :---: |
| `1.9.x` (Latest Play Store / GitHub Release) | ✅ |
| `< 1.9.0` | ❌ |

## Private Vulnerability Reporting

**Please do NOT open public GitHub Issues for security, backup, encryption, or biometric lock vulnerabilities.**

If you discover a security or privacy issue in Folio:
1. Report it privately using **[GitHub Security Advisories](https://github.com/SK-App-Labs/folio/security/advisories)** (*Repository → Security → Advisories → Report a vulnerability*) or contact the project maintainers directly via the support email listed on the Google Play Store listing.
2. Include clear reproduction steps, affected version, device model, and Android OS version.
3. Allow reasonable time for the maintainers to investigate, verify, and ship a fix before any public disclosure.
