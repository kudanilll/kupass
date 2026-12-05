# AGENTS.md

Overview of **Kupass** for AI coding agents (Codex, Claude Code, Copilot, Gemini, and others). Keep this file short: it is loaded into every session. Details live in `docs/ai/` and are read on demand. `CLAUDE.md` imports this file, so shared instructions belong here.

## What Kupass Is

Kupass is an open-source (GPL-3.0) offline password manager for Android by **nielcode**, written in Kotlin with Jetpack Compose. Everything is stored locally; there is no account or sync server.

**North star:** a password manager that is secure, has few bugs, performs well, and stays lightweight. Every change is judged against those four goals, with security first.

- Package: `com.nielcode.kupass`
- Branch: `master` (main/default). Never code directly on `master`: every feature or fix gets its own branch
- Version: `3.1.0` (versionCode `5`; release builds take versionCode from the tag), minSdk 27, compile SDK 37.2, target SDK 37
- Stack: Kotlin 2.4.21, AGP 9.5.3, Gradle 9.9.3, Compose BOM 2026.11, Material 3, mochi-compose 0.3.0 (every screen) and mochi-icons 0.3.0 (tab bar icons), Navigation 3 (typed `@Serializable` keys), Lifecycle ViewModel, Room 2.8 + KSP, Kotlinx Serialization, Android Keystore (AES-GCM)
- People: Danil (founder, lead software engineer at nielcode) owns product decisions.

## Architecture In One Glance

```plaintext
MainActivity -> MainAppScreen (NavDisplay over a saved back stack; AppNavigator is its only writer)
  ├─ HomeBase: HorizontalPager [Home (labelled "Vault") | Data | Settings] + BottomNav
  ├─ PasswordGroup(groupId): public site/app account list
  ├─ PasswordDetail(passwordId)
  └─ PasswordEditor(passwordId = -1 for create)

MainActivity: public MainAppScreen + activity-retained native authentication requests
MainAppScreen: entry-bound grants gate detail/positive-ID editor before screen/ViewModel creation
Export: fresh native auth → backup-password dialog → bounded, single-use SAF consent

Screen (Compose) -> ViewModel(Factory) -> PasswordRepository -> PasswordDao (Room)
                                              ├─ CryptoManager (Keystore AES-GCM, every field, `kp2:` format)
                                              └─ VaultCache (by ciphertext fingerprint) + VaultSnapshotStore (encrypted, no_backup)
Backup: BackupCodec (PBKDF2-HMAC-SHA256 + AES-256-GCM, password-protected, portable)
Autofill: KupassAutofillService → locked "Kupass" rows (no values) | unlock (BiometricPrompt) → memory-only AutofillSession
          (auto-lock timeout) → matching accounts; sign-up → AutofillGenerateActivity saves, then fills
Updates:  MainActivity (app open) or Settings (Check for updates) → UpdateManager → UpdateChecker (release builds;
          GitHub release list at most hourly, newer releases remembered)
          → UpdateDialog → UpdateDownloader (size + SHA-256) → UpdateInstaller (PackageInstaller, Kupass only)

Modules: :app → :core:data (Room, repository, caches, prefs) → :core:security (CryptoManager, PasswordGenerator, AppLock)
         :app → :core:designsystem (theme, fonts); :core:testing = shared test fakes (testImplementation only)
         :app → :feature:autofill → :core:data, :core:security, :core:designsystem (via CoreContainerProvider)
         build-logic/ = convention plugins kupass.android.{application,library,compose}. Kotlin packages are unchanged.
```

No DI framework: `App.container` (`di/AppContainer`) provides the repository and prefs; each ViewModel exposes a `Factory`. The authenticated account session and private `AppLock` timer share an activity-retained `EntryAuthenticationViewModel`, never saved state, prefs, or a process singleton. The first account open unlocks a session; later account opens reuse it until the background timeout expires. Destination grants still bind entry/account IDs before sensitive screen creation. Export always requires fresh native authentication and single-use consent. Public pages and creation remain accessible; bounded exemptions and timeout defaults remain unchanged.

## Where To Read More

Read the relevant file **before** you work in that area:

**How we work** (`docs/ai/`, intent and rules):

| File                                                     | Read it when                                                                               |
| -------------------------------------------------------- | ------------------------------------------------------------------------------------------ |
| [`docs/ai/rules.md`](docs/ai/rules.md)                   | Always, at the start of a task. Covers workflow, tool/skill/MCP usage, git, and reporting. |
| [`docs/ai/prd.md`](docs/ai/prd.md)                       | You are building a feature or making a product decision.                                   |
| [`docs/ai/best-practices.md`](docs/ai/best-practices.md) | You are writing or reviewing Kotlin/Compose/Room/security code.                            |
| [`DESIGN.md`](DESIGN.md)                                 | You touch colors, type, the logo, the splash, or any brand or marketing asset.             |

**What the code is** (`docs/codebase/`, evidence-based map generated with the `acquire-codebase-knowledge` skill):

| File                                               | Read it when                                                                                    |
| -------------------------------------------------- | ----------------------------------------------------------------------------------------------- |
| [`STACK.md`](docs/codebase/STACK.md)               | Versions, dependencies, build commands, config/secrets files.                                   |
| [`STRUCTURE.md`](docs/codebase/STRUCTURE.md)       | Finding code, entry points, routes, data model, where new files go.                             |
| [`ARCHITECTURE.md`](docs/codebase/ARCHITECTURE.md) | Layers, data flow (save/export/import), patterns, architectural risks.                          |
| [`CONVENTIONS.md`](docs/codebase/CONVENTIONS.md)   | Naming, error handling, logging, localization as actually practiced.                            |
| [`INTEGRATIONS.md`](docs/codebase/INTEGRATIONS.md) | Keystore, SAF, clipboard, data stores, and the Favget site-icon API.                            |
| [`TESTING.md`](docs/codebase/TESTING.md)           | Test stack, layout, what is and isn't covered.                                                  |
| [`CONCERNS.md`](docs/codebase/CONCERNS.md)         | **Known bugs, security risks, tech debt, open `[ASK USER]` questions.** Single source of truth. |

Regenerate the scan with the skill's `scan.py` (output: `docs/codebase/.codebase-scan.txt`) when the structure changes significantly.

## Non-Negotiables

1. **Secrets never leave the device in plaintext** and are never logged. That covers vault data, backups, the clipboard, and logs.
2. **Never lose user data.** Room schema changes need a migration, and destructive actions need confirmation.
3. **Verify, don't assume.** Check library APIs with context7 or the docs, and check claims against the code. These docs can go stale, so fix them when they do.
4. **Use the available tooling:** skills, MCP servers, and plugins (details in `rules.md`).
5. **Zero telemetry.** No analytics or crash-reporting SDKs. Feedback and bug reports are user-initiated only.
6. License is **GPL-3.0**. New dependencies must be compatible with it.
7. Do not commit `secrets.properties`, `*.jks`, or `local.properties`.

Confirmed product decisions (app lock, portable backups, font, CI, etc.) are in the `docs/ai/prd.md` §8 Decision Log. The ordered plan (milestones M0–M3, item IDs such as `EN-06` and `S-3.1`, dependencies, and open questions) is in [`docs/ai/roadmap.md`](docs/ai/roadmap.md). Check it before picking up work.

## Build & Test

```bash
./gradlew :app:assembleDebug        # build debug APK
./gradlew testDebugUnitTest         # JVM + Robolectric unit tests, every module
./gradlew lintDebug                 # Android lint, every module
./gradlew :core:data:connectedDebugAndroidTest :core:security:connectedDebugAndroidTest   # DB migration + Keystore device tests (emulator)
./gradlew :app:connectedDebugAndroidTest   # app device tests; uninstalls Kupass afterwards (emulator only)
./gradlew :app:testDebugUnitTest --tests "*UiSnapshotTest"  # UI PNGs in app/build/ui-snapshots/ (also part of the full run)
./gradlew spotlessApply            # format all Kotlin/Gradle files with ktfmt (spotlessCheck verifies)
./gradlew detektMain detektTest  # static analysis, every module, incl. Compose rules (must report 0 issues)
```

## Agent Protocol

- Read [`docs/ai/rules.md`](docs/ai/rules.md) before your first change: it holds the git, commit, device, and docs rules.
- **Reporting requirement:** at the end of every message that completes a task, append a brief report of which skills, MCP servers, and plugins were actively used during the turn.
- When code changes invalidate anything in this file or in `docs/ai/`, update the docs in the same change.
