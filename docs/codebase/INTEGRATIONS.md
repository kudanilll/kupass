# External Integrations

> Generated with the `acquire-codebase-knowledge` skill on 2026-09-18 (commit `8de433b`).

## 1) Integration Inventory

| System                                                  | Type                                                  | Purpose                                                                                                                                         | Auth model                                                                                                                  | Criticality                                       | Evidence                                                                      |
| ------------------------------------------------------- | ----------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------- | ----------------------------------------------------------------------------- |
| Android Keystore (`AndroidKeyStore`)                    | Platform crypto                                       | Holds the non-exportable AES-256 key `kupass_vault_key`                                                                                         | App UID. No user authentication is required for the key                                                                     | **High**: losing it makes the data undecryptable  | `CryptoManager.kt`                                                            |
| `androidx.biometric` 1.1.0 (`BiometricPrompt`)          | Platform auth                                         | Per-account-open and per-export UI authorization                                                                                                | Fresh native biometric/device credential; memory-only entry/request-bound grants                                            | High                                              | `MainActivity.kt`, `EntryAuthenticationViewModel.kt`                          |
| Android Autofill framework (`android.service.autofill`) | Platform service                                      | Fill and save sign-ins in other apps and browsers (`KupassAutofillService`)                                                                     | Bound only by the system (`BIND_AUTOFILL_SERVICE`); unlock via BiometricPrompt                                              | High                                              | `feature/autofill/`                                                           |
| Storage Access Framework                                | Platform file I/O                                     | User-chosen encrypted `.kupass` export; content-validated v1/v2 JSON or Google CSV import                                                       | Fresh request-bound native consent for export; import stays public                                                          | High (backups)                                    | `MainAppScreen.kt`, `BackupViewModel.kt`                                      |
| Clipboard (`ClipboardManager`)                          | Platform                                              | Copy fields. Password flagged `EXTRA_IS_SENSITIVE` (API 33+) and cleared after 45 s on all APIs                                                 | none                                                                                                                        | Medium (secret exposure)                          | `security/SecureClipboard.kt`                                                 |
| Browser via `ACTION_VIEW`                               | Implicit intent                                       | Open developer/GitHub URLs                                                                                                                      | none                                                                                                                        | Low                                               | `Util.kt`, `SettingsScreen.kt`                                                |
| Default browser's autofill settings                     | Explicit intents to the default browser               | Settings › Autofill button to Chromium's "Autofill using another service" or Firefox's Passwords page. `<queries>` on `https` finds the browser | none                                                                                                                        | Low                                               | `AutofillSettings.kt`, `feature/autofill/src/main/AndroidManifest.xml`        |
| `OssLicensesMenuActivity`                               | Play services lib                                     | Open-source license screen                                                                                                                      | none                                                                                                                        | Low                                               | `SettingsScreen.kt`                                                           |
| Favget API `https://favget.nielcode.web.id`             | HTTP API (`GET /v1/icon?domain=` → 302 to Cloudinary) | Always-on site icons in the vault list. Sends only the bare public domain; a single-word site name falls back to `<name>.com` when URL is empty | `Authorization: Bearer FAVGET_API_KEY`, sent only to the Favget host; the redirected image is fetched over HTTPS without it | Low (cosmetic; failures fall back to the initial) | `data/siteicon/FavgetIconSource.kt`, `SiteIconRepository.kt`, `SiteDomain.kt` |

| GitHub Releases API `https://api.github.com/repos/nielcode-oss/kupass/releases` | HTTPS GET (`BuildConfig.UPDATE_FEED_URL`) | In-app updates (`update/`), release builds only: at app open at most once an hour, and on Settings › Check for updates. Sends only `User-Agent: Kupass` | none | Medium | `update/ReleaseSource.kt`, `update/UpdateChecker.kt` |
| GitHub release assets (`kupass-<tag>.apk` + `.sha256`) | HTTPS GET, redirect to GitHub's storage host | Download a newer release after the user taps Download; the APK must match the listed size and the published SHA-256 | none | High | `update/UpdateDownloader.kt` |
| `PackageInstaller` (`REQUEST_INSTALL_PACKAGES`, `UPDATE_PACKAGES_WITHOUT_USER_ACTION`) | Platform install session | Self-update: a session limited to `com.nielcode.kupass`; Android 12+ installs without asking once "Install unknown apps" is allowed, older versions show the system confirmation. Android refuses an APK signed with another key | User grants "Install unknown apps" once | High | `update/UpdateInstaller.kt`, `update/UpdateInstallReceiver.kt` |

No analytics, crash reporting, or push service is present. Network use is the Favget lookup and the update check and download above (plain `HttpURLConnection`, no HTTP library). Icons are cached in memory and in a sealed file (`SiteIconStore`, 30-day expiry), so each is fetched once; a plaintext disk cache would reveal which sites are in the vault.

## 2) Data Stores

| Store                                              | Role                                                  | Access layer                           | Key risk                                                                                                       | Evidence                                 |
| -------------------------------------------------- | ----------------------------------------------------- | -------------------------------------- | -------------------------------------------------------------------------------------------------------------- | ---------------------------------------- |
| Room/SQLite `kupass_database`, table `passwords`   | Vault                                                 | `PasswordDao` via `PasswordRepository` | Only `password` is encrypted. No migrations (`version 1`, `exportSchema = false`)                              | `KupassDatabase.kt`, `PasswordEntity.kt` |
| SharedPreferences `kupass_preferences`             | `language`, `theme`, `dynamic_color` ints             | `PreferenceManager`                    | Low (no secrets)                                                                                               | `PreferenceManager.kt`                   |
| Backup file (user storage, `kupass-backup.kupass`) | Portable backup v2, unchanged encrypted JSON envelope | `data/backup/BackupCodec`              | Strength depends on the user's backup password (min 8 chars, PBKDF2 600k); old `.json` backups remain readable | `BackupCodec.kt`                         |

## 3) Secrets and Credentials Handling

- Signing secrets come from gitignored `secrets.properties` + `release-key.jks`. If the keystore is missing, release falls back to debug signing (`app/build.gradle.kts`).
- `BuildConfig.FAVGET_API_KEY` is read from `secrets.properties` (`FAVGET_API_KEY`, surrounding quotes tolerated) or, in the release workflow, from the optional `FAVGET_API_KEY` repository secret. It is extractable from the APK by design (accepted 2026-09-19); Favget's server-side rate limiting is the control. Without a key, Settings shows the feature as not available.
- Vault key lifecycle: created lazily on first `encrypt`, never rotated. It's deleted by the OS on uninstall/clear data. [TODO] no rotation or re-key procedure exists.

## 4) Reliability and Failure Behavior

- Retry/timeout: Favget requests time out after 8 s, at most 4 run at once, and concurrent requests for one domain share a fetch. Misses are remembered for 6 h and failures (network, 401/403/429, 5xx) for 5 min, in memory.
- Crypto failure policy (EN-06): fail-closed. `CryptoManager.encrypt`/`decrypt` throw `CryptoException`. ViewModels catch it: the list shows the `toast_vault_read_failed` toast and never ciphertext.
- SAF failures are caught generically and surfaced as the `export_failed`/`import_failed` toasts.
- Input is strict UTF-8 or BOM-marked UTF-16, capped at 32 MiB while reading; malformed sequences are rejected rather than replacing credential characters. JSON/CSV parsing is off main; CSV counts nonblank data records toward 10,000, including skipped records. File extension and provider MIME never select the decoder. Export uses `application/octet-stream` to preserve the `.kupass` suffix.
- Google CSV import follows [Chromium's exporter](https://chromium.googlesource.com/chromium/src/+/main/components/password_manager/core/browser/export/password_csv_writer.cc): `name,url,username,password,note` (older exports omit `note`). Header case/spaces, the `notes` alias, comma/semicolon record layouts, and blank lines are tolerated; field values remain verbatim. CSV-specific failures describe required columns rather than a JSON error. Android facets never go to Favget. No plaintext temporary file or CSV export is produced.

## 5) Observability

- Logging: none (`printStackTrace()` once in `CryptoManager`).
- Metrics/crash reporting: none.
- Gap: crypto fallbacks happen silently, so corruption can't be detected in the field.
- Decision (2026-09-18): **the app stays 100% telemetry-free.** Field issues come from a user-initiated feedback/bug-report feature (PRD FEAT-5), so errors must be shown to the user in-app instead of being swallowed.

## 6) Evidence

- `core/security/src/main/java/com/nielcode/kupass/security/CryptoManager.kt`
- `app/src/main/java/com/nielcode/kupass/ui/screens/home/HomeViewModel.kt`, `ui/screens/MainAppScreen.kt`
- `app/src/main/java/com/nielcode/kupass/ui/screens/detail/PasswordDetailScreen.kt`
- `app/src/main/AndroidManifest.xml`, `app/build.gradle.kts`
- `app/src/main/java/com/nielcode/kupass/data/siteicon/` (site icons)
