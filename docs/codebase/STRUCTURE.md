# Codebase Structure

> Generated with the `acquire-codebase-knowledge` skill on 2026-09-18 (commit `8de433b`).

## 1) Top-Level Map

| Path                                                        | Purpose                                                                                                                                                                                                                                                                                                                                                                                                            | Evidence                                                  |
| ----------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | --------------------------------------------------------- |
| `app/`                                                      | Android application module `:app`: activities, navigation, screens, ViewModels, `AppContainer`, backup/CSV, site icons, app-lock UI. Unit tests in `src/test/`, backup KDF device test in `src/androidTest/`                                                                                                                                                                                                       | `settings.gradle.kts`                                     |
| `app/src/main/res/`                                         | Resources: `values/` (EN), `values-in/` (ID), `values-night/`, `xml/` (backup rules), the adaptive launcher icon (`mipmap-anydpi/`), the Kupass key as vectors (`drawable/`; the animated splash key in `drawable-v31/`), and the splash colors per API level (`values-v31/`, `values-v34/` and their `-night` folders; the key color is the `kupassSplashKey` theme attribute)                                    | directory listing                                         |
| `core/security/`                                            | `:core:security`: `CryptoManager` (Keystore AES-GCM), `PasswordGenerator`, `AppLock` timer. Keystore device tests in `src/androidTest/`                                                                                                                                                                                                                                                                            | `core/security/build.gradle.kts`                          |
| `core/data/`                                                | `:core:data`: Room (entity, DAO, database), `PasswordRepository`, `VaultCache`, sealed caches, `PreferenceManager`, `AppConfig`. Migration and legacy-upgrade device tests in `src/androidTest/`                                                                                                                                                                                                                   | `core/data/build.gradle.kts`                              |
| `core/data/schemas/`                                        | Room exported schemas (`<version>.json`), committed. Source of truth for migration tests                                                                                                                                                                                                                                                                                                                           | `core/data/build.gradle.kts` (`room { schemaDirectory }`) |
| `core/designsystem/`                                        | `:core:designsystem`: Kupass theme (`Color`, `Theme`, `Type`), `KupassSearchField` (`ui/components/SearchField.kt`, Home and autofill search), and the `res/font/` files                                                                                                                                                                                                                                           | `core/designsystem/build.gradle.kts`                      |
| `core/testing/`                                             | `:core:testing`: shared test fakes (`FakePasswordDao`, `MainDispatcherRule`), used only as `testImplementation`                                                                                                                                                                                                                                                                                                    | `core/testing/build.gradle.kts`                           |
| `feature/autofill/`                                         | `:feature:autofill`: Android `AutofillService`, unlock/generate activities, form parser, target matcher, autofill session                                                                                                                                                                                                                                                                                          | `feature/autofill/build.gradle.kts`                       |
| `build-logic/`                                              | Included build with the convention plugins `kupass.android.application`, `kupass.android.library`, `kupass.android.compose` (SDK levels, Java 11, Robolectric args, detekt), and `ReleaseVersion.kt` (release tag → versionCode, tested by `:build-logic:convention:test`)                                                                                                                                         | `settings.gradle.kts` (`includeBuild`)                    |
| `gradle/`                                                   | Version catalog, wrapper, daemon JVM toolchain                                                                                                                                                                                                                                                                                                                                                                     | `libs.versions.toml`                                      |
| `config/detekt/detekt.yml`                                  | detekt overrides on top of the defaults (Compose rules enabled)                                                                                                                                                                                                                                                                                                                                                    | `build-logic/.../Detekt.kt`                               |
| `docs/ai/`                                                  | Agent rules, PRD, best practices                                                                                                                                                                                                                                                                                                                                                                                   | this repo                                                 |
| `docs/codebase/`                                            | Evidence-based codebase map (these docs)                                                                                                                                                                                                                                                                                                                                                                           | this repo                                                 |
| `image/`                                                    | README banner and screenshots                                                                                                                                                                                                                                                                                                                                                                                      | `README.md`                                               |
| `.github/`                                                  | `dependabot.yml` (Gradle + Actions updates, weekly, target `master`), `workflows/ci.yml` (checks on push/PR + dependency graph), `workflows/release.yml` (signed APK + GitHub Release on tag `vX.Y.Z`, or a prerelease on `vX.Y.Z-beta.N`), `ISSUE_TEMPLATE/` (bug report and feature request forms, security contact link), `PULL_REQUEST_TEMPLATE.md`. `CONTRIBUTING.md` and `SECURITY.md` live at the repo root | this repo                                                 |
| `CHANGELOG.md`                                              | Keep a Changelog. The release workflow publishes the `## [X.Y.Z]` section as release notes                                                                                                                                                                                                                                                                                                                         | this repo                                                 |
| `AGENTS.md`                                                 | Short agent overview for every coding agent. Links here                                                                                                                                                                                                                                                                                                                                                            | repo root                                                 |
| `CLAUDE.md`                                                 | Imports `AGENTS.md`, plus Claude Code notes                                                                                                                                                                                                                                                                                                                                                                        | repo root                                                 |
| `secrets.properties`, `release-key.jks`, `local.properties` | Local-only signing/SDK config. Gitignored                                                                                                                                                                                                                                                                                                                                                                          | `.gitignore`                                              |
| `app/release/`, `build/`, `.gradle/`, `.idea/`, `.kotlin/`  | Build output and IDE state. Gitignored, don't document or edit                                                                                                                                                                                                                                                                                                                                                     | `.gitignore`                                              |

## 2) Entry Points

- Process entry: `App.kt` (`android:name=".App"`). It blocks screenshots on every Activity (`FLAG_SECURE`) in release builds (debug builds allow them for now) and applies the saved locale, night mode, and dynamic colors.
- UI entry: `MainActivity.kt`, the only exported launcher Activity. It installs the splash screen and edge-to-edge; `Splash.kt` waits for the key animation and tells the system which splash background the next launch needs. It reattaches `BiometricPrompt` to the activity-retained authentication request, and always hosts public `MainAppScreen`. Sensitive destinations show `LockScreen` until their entry/account-bound grant permits screen/ViewModel creation. There is no global launch gate.
- Navigation root: `ui/screens/MainAppScreen.kt` (Navigation 3 `NavDisplay` over a saved `NavBackStack<Route>`, start destination `HomeBase`). `AppNavigator` in `EntryNavigation.kt` is the only code that changes the back stack.
- Secondary entry points: `KupassAutofillService` (bound only by the system through `BIND_AUTOFILL_SERVICE`) and the non-exported `AutofillUnlockActivity` / `AutofillGenerateActivity`, all in `:feature:autofill`. No receivers, providers, or workers.

## 3) Source Map

Kotlin packages are shared across modules (files kept their packages when they moved):
`security/{CryptoManager,PasswordGenerator,AppLock}` live in `:core:security`;
`data/local/{db,prefs,cache}`, `data/repository/` and `utils/AppConfig` in `:core:data`;
`ui/theme/{Color,Theme,Type,MochiColors}` and `ui/components/SearchField.kt` in `:core:designsystem`; everything else in `:app`.
Dependency rules: `app → core:*`, `core:data → core:security`; core modules never depend on `app`.

```plaintext
com/nielcode/kupass/
├── App.kt                         Application: FLAG_SECURE, locale, theme, dynamic colors
├── MainActivity.kt                AppCompatActivity host for Compose
├── di/AppContainer.kt             manual DI: repository, prefs, ContentResolver; `CreationExtras.appContainer()`
├── security/CryptoManager.kt     Keystore AES-GCM (`kp2:` format), CryptoException, alias "kupass_vault_key"
├── security/AppLock.kt           sensitive-access background timer (timeout, bounded exemptions)
├── security/EntryAuthenticationViewModel.kt activity-retained native requests, entry-bound grants, single-use export consent
├── security/SecureClipboard.kt   sensitive clipboard copy + 45 s auto-clear on every API level
├── data/
│   ├── local/db/
│   │   ├── KupassDatabase.kt      Room singleton "kupass_database", version 1, exportSchema=true, `MIGRATIONS` registry
│   │   ├── PasswordDao.kt         Flow getAll/getById, getAllOnce, insert(REPLACE)/update/updateAll/delete (no SQL search: data is ciphertext)
│   │   └── PasswordEntity.kt      table "passwords"
│   ├── backup/BackupCodec.kt      portable backup v2 (PBKDF2 + AES-GCM) + strict legacy v1 import
│   │   ├── GooglePasswordCsv.kt   strict Google/Chromium CSV import, optional note, exact credential fields
│   │   └── BackupInput.kt         bounded strict UTF-8 input (32 MiB, optional BOM)
│   ├── local/prefs/PreferenceManager.kt SharedPreferences "kupass_preferences"
│   ├── siteicon/                  site icons: SiteDomain (domain extraction), FavgetIconSource (HTTP), SiteIconRepository (memory + sealed disk cache, dedupe, decode)
│   ├── local/cache/               SealedFile (encrypted file), VaultSnapshotStore (vault-cache), SiteIconStore (site-icons), all in noBackupFilesDir
│   └── repository/PasswordRepository.kt encrypt/decrypt all text fields, in-memory sort+search, legacy format upgrade
│       └── repository/VaultEntityMapping.kt  field encrypt/decrypt, identity, search match, sort
├── update/                       in-app updates: AppVersion (tag order), ReleaseFeed (GitHub list + newest eligible release), ReleaseSource (feed request), UpdateChecker (GitHub at most hourly, newer releases remembered), UpdateDownloader (APK + SHA-256), UpdateInstaller + UpdateInstallReceiver (PackageInstaller self-update), UpdateManager (dialog state). Device-QA builds (`-Pkupass.updateFeedUrl`) also merge `app/src/qaFeed/`: plain HTTP to loopback only
├── ui/
│   ├── components/                BottomNav (+ navSpring, BottomNavHeight), MainTab, EmptyState, SectionHeader, ListRows (ListSection, ListRow, SwitchRow, PickerRow: Mochi rows whose text wraps), TitleBar (`KupassPage` and `KupassLazyPage`: pushed pages with a large title in the vault headline's style that fades into a lowered `MochiTitleBar` with a labelled back button), VaultTextField (+ PasswordVisibilityToggle, and `FormTextField`, a text row for a Mochi list card with an optional trailing button; Mochi colors, own fields because MochiTextField's and MochiListTextFieldRow's buttons have Chinese TalkBack labels), DeletePasswordDialog, UpdateDialog, DialogButtonGuard (a Mochi dialog button runs its action without the dismiss callback), TopFade (status bar scrim), MochiOverlayAccessibility (`mochiOverlayOpen()`: hides the page from TalkBack behind a Mochi dialog or menu; `mergeButtonLabel()`: one TalkBack node per Mochi button)
│   ├── screens/
│   │   ├── MainAppScreen.kt       routes, state-hoisting MainPagerScreen + stateless MainPagerContent, hide-on-scroll BottomNav, auth-bound backup dialogs + SAF launchers, event toasts
│   │   ├── EntryNavigation.kt     `AppNavigator`, protected detail/editor entries, the screen transitions, and the pre-ViewModel authorization gate
│   │   ├── FlowDefaults.kt        `WhileUiSubscribed`, `recoverable {}` (I/O, SecurityException, crypto, SQL)
│   │   ├── VaultEvent.kt          one-shot UI events (toasts) shared by Home and Backup
│   │   ├── PageInsets.kt          `pagerPageInsets()`: pager pages take top/side insets, bottom comes from the floating nav
│   │   ├── home/                  HomeScreen (stateless), HomeViewModel (list, search, delete), components/{VaultList, VaultSearchBar, PasswordListItem, SwipeToDeleteRow, RightwardDeleteGesture, VaultListSkeleton}
│   │   ├── data/DataScreen.kt     export and import rows, each in its own section
│   │   ├── data/BackupPasswordDialog.kt  export/import password dialogs + progress
│   │   ├── data/BackupViewModel.kt  auth-bound export token/password, strict JSON/Google CSV import, encrypted-import prompt, synchronous busy state, events
│   │   ├── lock/LockScreen.kt     locked state / "set up a screen lock" guidance
│   │   ├── detail/                PasswordDetailScreen (+ copyToClipboard), PasswordDetailViewModel
│   │   ├── editor/                PasswordEditorScreen (EditorFormState, top bar, form), PasswordEditorViewModel
│   │   └── settings/              SettingsScreen (Mochi cards: language/auto-lock/theme menus, on/off switches, Check for updates, about links), AutofillSettingsSection (service row, browser settings button, save offer)
│   └── theme/                     Color.kt, Theme.kt (KupassTheme: MaterialTheme with one MochiTheme inside), MochiColors.kt (Mochi colors and text styles from the Kupass theme), Type.kt (Heming display, Google Sans Flex body) + AppearanceSettings.kt (apply language/night mode; from Android 12 the system keeps the night mode, so the splash screen matches)
└── utils/
    ├── AppConfig.kt               int codes for language/theme/dynamic color
    └── UrlUtils.kt                openUrl() with ActivityNotFoundException guard
```

### Navigation routes (`MainAppScreen.kt`)

Every route is a `Route` (`NavKey`). `entryId` is a random UUID made for each navigation and saved with the back stack, so an account grant binds to one visit and survives rotation. Only IDs are saved.

| Route            | Args                                               | Screen                                                                                                               |
| ---------------- | -------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------- |
| `HomeBase`       | none (`entryId` is `"home"`)                       | `MainPagerScreen`: `HorizontalPager` pages 0 Home, 1 Data, 2 Settings                                                |
| `PasswordDetail` | `passwordId: Long`, `entryId`                      | `PasswordDetailScreen`                                                                                               |
| `PasswordGroup`  | `groupId: Long` (representative row ID), `entryId` | Public `PasswordGroupScreen`; only IDs are saved, and child account navigation uses the existing authentication gate |
| `PasswordEditor` | `passwordId: Long` (create when `<= 0`), `entryId` | `PasswordEditorScreen`                                                                                               |

`home/PasswordGroupScreen.kt` reuses the existing vault list and Home ViewModel cache. Multi-account Home rows use `PasswordListItem.accountCount`; the CSV reader normalizes header variants while preserving credential fields and supports UTF-8/BOM-marked UTF-16.

`ui/components/PageScroll.kt` shares native stretch behavior for fitting content and standard scrolling for overflow. Group pages omit search; account access uses the activity-retained session, while export stays fresh-authenticated.

### Data model (`passwords` table)

| Column                     | Kotlin                 | Stored                                                          |
| -------------------------- | ---------------------- | --------------------------------------------------------------- |
| `id`                       | `Long` PK autoGenerate | plain                                                           |
| `site_name`                | `siteName: String`     | v2 ciphertext                                                   |
| `username`                 | `String = ""`          | v2 ciphertext                                                   |
| `password`                 | `String`               | v2 ciphertext: `kp2:` + Base64(IV[12] ‖ AES-GCM ciphertext+tag) |
| `url`                      | `String = ""`          | v2 ciphertext                                                   |
| `notes`                    | `String = ""`          | v2 ciphertext                                                   |
| `created_at`, `updated_at` | `Long` epoch ms        | plain                                                           |

## 4) Module Boundaries

| Boundary                | What belongs here                                      | What must not be here     |
| ----------------------- | ------------------------------------------------------ | ------------------------- |
| `ui/screens/<feature>/` | Composables and the feature ViewModel                  | DAO/Room/crypto calls     |
| `ui/components/`        | Reusable stateless composables                         | Feature logic, ViewModels |
| `data/repository/`      | Single access point for vault data. Transparent crypto | Android UI types          |
| `data/local/*`          | Room, JSON, and SharedPreferences details              | UI or navigation          |
| `utils/`                | Stateless helpers and constants                        | Business state            |

Settings state lives in `SettingsController`, a state holder over the `AppContainer` prefs. `MainActivity` reads the dynamic-color setting once in `onCreate`, before `setContent`.

## 5) Naming and Organization Rules

- Files: PascalCase, named after the main declaration (`PasswordDetailScreen.kt`, `HomeViewModel.kt`). Files of top-level functions are named for their topic (`UrlUtils.kt`, `SiteDomain.kt`).
- Directories: lowercase feature names under `ui/screens/` (feature-based), layer names under `data/` (layer-based).
- Packages mirror directories.
- No path aliases. Plain Kotlin package imports.

## 6) Evidence

- `settings.gradle.kts`, `build-logic/`, `.gitignore`, `git ls-files`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/java/com/nielcode/kupass/App.kt`, `MainActivity.kt`, `ui/screens/MainAppScreen.kt`
- `core/data/src/main/java/com/nielcode/kupass/data/local/db/PasswordEntity.kt`
