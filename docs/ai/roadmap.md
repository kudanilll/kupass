# Kupass Roadmap: Epics, Features, Stories

> Built with the `breakdown-plan` skill on 2026-09-18 from `docs/ai/prd.md` (backlog + §8 Decision Log) and `docs/codebase/CONCERNS.md`. Adapted for a small team: no sprints or velocity, just ordered milestones, dependencies, and estimates.
>
> Each item ID (e.g. `EN-06`) is meant to become one GitHub issue and one branch (`feat/…`, `fix/…`, `chore/…`). Update the checkboxes and IDs here as issues are created and merged.

## 0. Progress (updated 2026-11-15)

- **M3 Features in progress:** F-7.2 Autofill v1 merged to `master` in PR #34 (2026-11-08), on top of the core-module split from PR #32. S-7.1 Password Generator partly done (cryptographically secure generator, accidental overwrite protection, lookalike character exclusion setting; open: custom length slider modal & strength meter).
- **M1 Trustworthy Vault: done**, merged to `master` in PR #2: EN-00, EN-01, EN-03, EN-06 (+EN-06b), F-2.1, EN-04, S-3.1, S-3.2, EN-07, EN-05, S-2.4, S-2.5, S-3.3, plus a security-review fix for the app lock.
- **M0 Foundation: done.** EN-02 (Spotless/ktfmt + detekt with Compose rules, 0 findings, enforced in CI) is on `build/format-and-static-analysis`.
- **Released:** `v3.1.0-beta.1` (2026-11-11), the first prerelease built and signed by CI with the release key, and `v3.1.0-beta.2` (2026-11-12).
- **Next (Danil, 2026-11-13):** UI/UX polish (the list under Epic E4), then the stable `3.1.0`, ideally without a `beta.3`. The autofill device QA (EN-7.2c) must pass before it, and its release notes tell `v2.0.0` users to move over by hand (decided 2026-11-16, CONCERNS §1). Room 3 waits until after `3.1.0`. The independent review of `:feature:autofill` ran on 2026-11-10 and all its findings are fixed.

## 1. Overview

**Goal:** turn Kupass v3.1 (a working local vault with known security gaps) into a password manager that is secure, has few bugs, performs well, and stays light, without ever adding telemetry.

**Success criteria (measurable, no telemetry needed)**

- 0 open `Critical`/`High` items in `CONCERNS.md` §1.
- CI green on every PR: build, unit tests, lint (0 errors), format check.
- A backup exported on phone A restores correctly on phone B with the backup password (automated test + manual check).
- Account opens reuse the authenticated activity session until its configured background timeout; each export still requires fresh native authentication. Public browsing/creation stay available (SEC-2 revised 2026-10-11).
- Release APK size is recorded per release. The target is < 8 MB (proposed). The font is down from ~3.9 MB to 236 KB (S-5.1).
- Every Room schema change ships with a migration test.

**Milestones** (the app version stays `3.1.0`; milestones are not releases, see the Decision Log)

| Milestone                | Theme                                                            | Exit criteria                                              |
| ------------------------ | ---------------------------------------------------------------- | ---------------------------------------------------------- |
| **M0 Foundation**        | Tooling and safety nets that every later change depends on       | CI + format + migration harness + DI + typed errors merged |
| **M1 Trustworthy Vault** | Crypto hardening, portable backups, app lock                     | C-1…C-4, C-6, C-7 closed                                   |
| **M2 Polish & Light**    | Reliability, UX, performance, APK size, feedback                 | REL-3/4, QA-3, FEAT-5, perf items done                     |
| **M3 Features**          | Autofill (first), generator, favicons, organization, adaptive UI | Per feature                                                |

**Top risks**

| Risk                                                                                              | Impact                                 | Mitigation                                                                                                           |
| ------------------------------------------------------------------------------------------------- | -------------------------------------- | -------------------------------------------------------------------------------------------------------------------- |
| Crypto/format changes corrupt or lock out existing vaults                                         | Data loss (the worst possible outcome) | Versioned ciphertext, read-old/write-new, migration tests, never delete the old key before re-encryption succeeds    |
| Encrypting `site_name`/`username` breaks SQL `LIKE` search                                        | Search stops working                   | Decide the search strategy first (Q1). In-memory search over decrypted rows is fine for vault sizes ≤ a few thousand |
| Biometric lock + Keystore auth binding can make keys unusable after a biometric enrollment change | Vault lockout                          | Don't bind the vault key to user auth in M1 (Q3). Gate the UI instead                                                |
| Single maintainer                                                                                 | Slow review                            | Small PRs, CI as the reviewer of record, `/code-review` on every PR                                                  |

## 2. Work Item Hierarchy

```mermaid
graph TD
    M0[M0 Foundation] --> E1[Epic E1: Quality & Delivery]
    M1[M1 Trustworthy Vault] --> E2[Epic E2: Data Protection]
    M1 --> E3[Epic E3: App Lock]
    M2[M2 Polish & Light] --> E4[Epic E4: Reliability & UX]
    M2 --> E5[Epic E5: Lightweight & Fast]
    M2 --> E6[Epic E6: Feedback]
    M3[M3 Features] --> E7[Epic E7: Power Features]

    E1 --> EN01[EN-01 CI workflow]
    E1 --> EN02[EN-02 ktfmt + detekt]
    E1 --> EN03[EN-03 Room schema + migration harness]
    E1 --> EN04[EN-04 AppContainer DI]
    E1 --> EN05[EN-05 Typed events + error UI]
    E1 --> EN06a[EN-00 Repo security settings]

    E2 --> EN06[EN-06 CryptoManager v2 fail-closed]
    E2 --> F21[F-2.1 Portable backup]
    E2 --> S24[S-2.4 Atomic import + dedupe]
    E2 --> EN07[EN-07 Encrypt all fields]
    E2 --> S25[S-2.5 Backup/D2D exclusion]

    E3 --> S31[S-3.1 Unlock on launch]
    E3 --> S32[S-3.2 Auto-lock timeout]
    E3 --> S33[S-3.3 Clipboard auto-clear]
```

## 3. Epics, Features, Stories

Estimates use story points (1 < 4 h · 2 < 1 day · 3 = 1–2 days · 5 = 3–5 days · 8 = 1–2 weeks · 13 = must split). Priorities: P0 blocks a trustworthy release, P1 core, P2 important, P3 nice to have.

### Epic E1: Quality & Delivery Foundation (M0, size M)

Enablers only. They make every later change safer and cheaper.

| ID    | Type    | Title                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        | Pts | Pri | Blocked by | Source                     |
| ----- | ------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --- | --- | ---------- | -------------------------- |
| EN-00 | Enabler | Enable Dependabot alerts, security updates, secret scanning + push protection (repo settings)                                                                                                                                                                                                                                                                                                                                                                                                                                                | 1   | P1  | none       | CONCERNS, Dependabot check |
| EN-01 | Enabler | CI workflow: `assembleDebug`, `testDebugUnitTest`, `lintDebug` on push/PR to `master`; hardened (pinned SHAs, `permissions: {}`); Gradle `dependency-submission` for Dependabot alerts                                                                                                                                                                                                                                                                                                                                                       | 3   | P0  | none       | QA-2                       |
| EN-02 | Enabler | Formatter + static analysis: ktfmt (or ktlint) + detekt in Gradle, a one-time format commit, and a CI check                                                                                                                                                                                                                                                                                                                                                                                                                                  | 3   | P1  | EN-01      | QA-1                       |
| EN-03 | Enabler | Room `exportSchema = true` + committed schema JSON + `MigrationTestHelper` harness (no schema change yet)                                                                                                                                                                                                                                                                                                                                                                                                                                    | 3   | P0  | EN-01      | REL-1, C-5                 |
| EN-04 | Enabler | Lightweight DI: `AppContainer` in `App`, `ViewModelProvider.Factory`, repository injected. Enables ViewModel tests                                                                                                                                                                                                                                                                                                                                                                                                                           | 3   | P1  | EN-01      | Tech debt                  |
| EN-05 | Enabler | Typed one-shot events (`sealed interface` + `Channel`) replacing string keys. Render `SaveState.Error`/`DeleteState.Error`. Switch to `collectAsStateWithLifecycle`                                                                                                                                                                                                                                                                                                                                                                          | 3   | P1  | EN-04      | C-8, C-9, tech debt        |
| EN-08 | Enabler | Beta releases. ✅ Part 1 done 2026-11-11: a `vX.Y.Z-beta.N` tag publishes a GitHub prerelease, release builds take versionCode from the tag, and `BuildConfig.BETA_NUMBER` holds the beta number. Part 2 built 2026-11-11: the in-app update (checked at every app open, on by default with a Settings switch; Download installs inside Kupass after a SHA-256 check). Device QA passed on API 28 and 37. `v3.1.0-beta.1` published 2026-11-11, signed by CI with the release key. Open: updating `beta.1` to `beta.2` in the app on a phone | 5   | P1  | EN-01      | Decision Log 2026-11-11    |

**Acceptance:** CI blocks merges on failure. Formatter is enforced. The schema JSON exists in the repo. ViewModels have at least one unit test each.

### Epic E2: Data Protection (M1, size L)

| ID        | Type    | Title                                                                                                                                                                                                                                                              | Pts | Pri | Blocked by    | Source          |
| --------- | ------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | --- | --- | ------------- | --------------- |
| EN-06     | Enabler | **CryptoManager v2**: fail-closed (typed `CryptoException`, no plaintext fallback, no `printStackTrace`), versioned ciphertext prefix (`v2:`), legacy read path for existing rows, run crypto off the main thread                                                  | 5   | P0  | EN-01         | C-2, SEC-4      |
| EN-06b    | Test    | Instrumented test for the real AndroidKeyStore path (encrypt/decrypt/versioning) on an emulator                                                                                                                                                                    | 2   | P0  | EN-06         | TESTING gaps    |
| **F-2.1** | Feature | **Portable encrypted backup** (confirmed decision)                                                                                                                                                                                                                 | 11  | P0  | EN-06         | SEC-1, C-1      |
| EN-2.1a   | Enabler | Backup format v2: JSON envelope `{format, version, kdf, iterations, salt, iv, ciphertext}`, key from backup password via **PBKDF2-HMAC-SHA256** (platform API, no new dependency, decided Q2), AES-256-GCM over the whole payload (all fields, not just passwords) | 5   | P0  | EN-06         | SEC-1           |
| S-2.1b    | Story   | As a user, I set a backup password when exporting (confirm field, strength hint, "can't be recovered" warning) so that I can restore on another phone                                                                                                              | 3   | P0  | EN-2.1a       | SEC-1           |
| S-2.1c    | Story   | As a user, I enter the backup password when importing. A wrong password shows a clear error, and a legacy v1 file imports only if this device can decrypt it, otherwise it's rejected (never imported as ciphertext)                                               | 3   | P0  | EN-2.1a       | C-1             |
| S-2.4     | Story   | As a user, import is all-or-nothing (`withTransaction`), skips duplicates, and shows "X imported, Y skipped". The file size is checked before parsing                                                                                                              | 3   | P1  | EN-05, S-2.1c | REL-2, C-7, C-8 |
| EN-07     | Enabler | Encrypt `site_name`, `username`, `url`, `notes` at rest. Room migration v1→v2 re-encrypts existing rows. Search moves to in-memory over decrypted rows (decided, Q1)                                                                                               | 8   | P0  | EN-03, EN-06  | SEC-3, C-3      |
| S-2.5     | Story   | Exclude `database` and `sharedpref` from `cloud-backup` and `device-transfer` in `data_extraction_rules.xml`. Tidy `backup_rules.xml`                                                                                                                              | 1   | P1  | none          | SEC-5, C-6      |

**Acceptance:** a phone-A → phone-B restore works. A wrong password never imports garbage. No plaintext vault field in the DB file or the backup. The migration test passes from a v1 DB with real data.

### Epic E3: App Lock (M1, size M)

Confirmed decision, revised 2026-10-11: public launch/list/search/tabs/create; first account access unlocks a session which later account opens reuse until the background timeout. Export remains fresh-authenticated before its password dialog. Actual detail/positive-ID editor creation is still gated by current entry/account grants. Session/grants are memory-only; rotation retains them, process death does not. The timeout choices/defaults and bounded external-trip exemptions remain.

| ID    | Type  | Title                                                                                                                                                                     | Pts | Pri | Blocked by | Source             |
| ----- | ----- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --- | --- | ---------- | ------------------ |
| S-3.1 | Story | As a user, the vault requires `BiometricPrompt` (`BIOMETRIC_STRONG or DEVICE_CREDENTIAL`) on launch. If the device has no lock screen, show guidance instead of the vault | 5   | P0  | EN-04      | SEC-2, C-4         |
| S-3.2 | Story | As a user, the app re-locks after N seconds in the background (setting: immediately / 30 s / 1 min / 5 min)                                                               | 3   | P0  | S-3.1      | SEC-2              |
| S-3.3 | Story | As a user, a copied password is cleared from the clipboard after a timeout on every API level (27–37), not only < 33                                                      | 2   | P1  | none       | SEC-6, CONCERNS §3 |

**Current acceptance:** no individual-account detail/editor data is composed or loaded before authorization, restored sensitive routes fail closed, stale callbacks cannot grant access, and unauthorized exports never snapshot/write. Absence timing and bounded exemptions belong to the same activity-retained controller as its grants. Independent reviews accepted the authority, callback-routing and rapid-return corrections. Final serial verification on base `38717b6` passed all 107 tests, detekt (0 findings and compiler-analysis errors), lint (0 errors, 47 warnings) and debug assembly. Rebuilt-APK native QA passed API 33 rapid pause/resume-only and settled returns, detail/editor expiry, pending-prompt rotation and PIN success, fresh account/export challenges, and a real SAF export under Immediate timeout. Native coverage does not include API 27/28/29 fallback, API 37, physical biometrics or real process death; test-double results do not establish those behaviors.

### Epic E4: Reliability & UX (M2, size M)

| ID     | Type    | Title                                                                                                                                                                                                                                                                                                                                                                        | Pts | Pri | Blocked by | Source    |
| ------ | ------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --- | --- | ---------- | --------- |
| S-4.1  | Story   | Undo delete via snackbar (in addition to the confirm dialog)                                                                                                                                                                                                                                                                                                                 | 3   | P1  | EN-05      | REL-3     |
| S-4.2  | Story   | ✅ Done 2026-11-12. No user-facing hardcoded strings were left, only `@Preview` samples. The backup progress text is a plural (`backup_progress`), and `button_cancel` keeps the upper-case style of every other button with `tools:ignore="ButtonCase"`                                                                                                                     | 2   | P1  | none       | REL-4     |
| EN-4.3 | Enabler | ✅ Done 2026-11-12. `SettingsController` (tested by `SettingsControllerTest`) already holds the settings, reads them once from the `AppContainer` prefs and writes with `apply()`, so a ViewModel would add code without changing that. The two dynamic-color paths are not duplicates: `App` colors the activity windows, `KupassTheme` the Compose UI                      | 3   | P2  | EN-04      | Tech debt |
| EN-4.4 | Enabler | ✅ Done 2026-11-12, except the duplicated nav transitions, which move to EN-7.6. Removed the unused `AppConfig` constants, `PasswordDao.delete`, the test-only `deletePasswordById`, and the 34 resources lint reported unused. The `TextField.kt` package mismatch and the placeholder tests were already gone                                                              | 2   | P2  | EN-02      | Tech debt |
| EN-4.5 | Enabler | ✅ Done 2026-11-12. Robolectric 4.17 could throw `FileSystemAlreadyExistsException` when a second sandbox loaded the native runtime in the same JVM; 4.18-beta-1 reuses the open filesystem. With `UiSnapshotTest` in the run, 4.17 failed 1 of 2 full app runs and 4.18-beta-1 passed all 4. `UiSnapshotTest` now runs with the other tests. Move to 4.18 once it is stable | 2   | P2  | none       | CONCERNS  |

#### UI/UX polish for 3.1.0 (Danil, 2026-11-13)

Danil will send reference images for the redesign items, and the list may grow.

| ID    | Item                                                                                             | Status                                       |
| ----- | ------------------------------------------------------------------------------------------------ | -------------------------------------------- |
| UX-01 | Data page: swiping stopped working after a vertical drag, and the page did not stretch           | ✅ Done 2026-11-13 (PR #55)                  |
| UX-02 | MIUI: a light bar behind gesture navigation in the light theme                                   | ✅ Done 2026-11-13 (PR #55)                  |
| UX-03 | MIUI 14: the system font instead of Kupass's fonts                                               | ✅ Done 2026-11-13 (PR #55)                  |
| UX-04 | Settings: remove the Developer entry                                                             | ✅ Done 2026-11-14 (PR #56)                  |
| UX-05 | Settings: the Kupass entry opens the official website instead of GitHub                          | ✅ Done 2026-11-15 (PR #56)                  |
| UX-06 | Settings: Check for updates checks on tap; the automatic check always runs, at most once an hour | ✅ Done 2026-11-14 (PR #56)                  |
| UX-07 | Settings: on/off settings are switches                                                           | ✅ Done 2026-11-14 (PR #56)                  |
| UX-08 | Settings: dynamic colors apply without a restart                                                 | ✅ Done 2026-11-14 (PR #56)                  |
| UX-09 | App icon like the splash icon                                                                    | ✅ Done 2026-11-15 on `feat/splash-and-icon` |
| UX-10 | Animated splash icon                                                                             | ✅ Done 2026-11-15 on `feat/splash-and-icon` |
| UX-11 | Splash background follows the app background, with or without dynamic colors                     | ✅ Done 2026-11-15 on `feat/splash-and-icon` |
| UX-12 | Top and bottom content gradient with blur (blur on Android 12 and later only)                    | Open                                         |
| UX-13 | Undo snackbar after deleting a password (S-4.1)                                                  | Open                                         |
| UX-14 | Bottom navigation: a thin but wide shadow                                                        | Open                                         |
| UX-15 | A smoother show/hide animation for the add button                                                | Open                                         |
| UX-16 | Grouping: subdomains such as `member.domain.com` and `admin.domain.com` join `domain.com`        | Open                                         |
| UX-17 | Grouping: group and ungroup accounts by long-press (needs a Room migration and a design)         | Open                                         |
| UX-18 | Redesign: text fields, the editor app bar, dialogs, and empty and other states                   | Waiting for reference images                 |
| UX-19 | Autofill: the account picker as a dialog, and a redesigned Kupass button                         | Waiting for reference images                 |
| UX-20 | New color palette from Danil: `#0C6A4B` `#4E6F63` `#AFC7BD` `#F7F4ED` `#2F3D3A`, light and dark  | ✅ Done 2026-11-16 on `feat/palette`         |
| UX-21 | Try the mochi-compose components on the Settings screen before deciding on a full move           | ✅ Kept 2026-12-02 on `spike/mochi-settings` |
| UX-22 | Move every screen to mochi-compose (title bars, fields, dialogs, tab bar, autofill list)         | Built 2026-12-03 on `feat/mochi-ui`          |
| UX-23 | Brand guidelines in the app: icon and splash key, `#004D25` palette, `DESIGN.md`                 | Built 2026-12-05 on `feat/brand-refresh`     |

### Epic E5: Lightweight & Fast (M2, size S)

| ID     | Type    | Title                                                                                                                                                                                                                                                                                                                                                                                                          | Pts | Pri | Blocked by   | Source            |
| ------ | ------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --- | --- | ------------ | ----------------- |
| EN-5.0 | Enabler | ✅ Done 2026-11-12. CI builds `:app:assembleRelease` and writes its size to the job summary (3,977,871 bytes on 2026-11-11, before EN-5.3)                                                                                                                                                                                                                                                                     | 1   | P1  | EN-01        | Lightweight goal  |
| S-5.1  | Story   | ✅ Done 2026-09-19. Subset/optimize `googlesansflex.ttf` (Latin + Indonesian glyphs, only the needed axis ranges). Keep the font                                                                                                                                                                                                                                                                               | 3   | P1  | EN-5.0       | QA-3              |
| EN-5.2 | Enabler | Partly done 2026-11-04: fingerprint-keyed decrypt cache + encrypted startup snapshot (`VaultCache`); crypto already runs on `Dispatchers.Default`. Open: list without decrypting passwords (projection), debounce search                                                                                                                                                                                       | 3   | P1  | EN-06, EN-07 | CONCERNS §4       |
| EN-5.3 | Enabler | ✅ Done 2026-11-12. The 30 icons in use live in `KupassIcons` (path data copied from material-icons 1.7.8, which is no longer updated) and the icon library is gone. `mipmap-anydpi-v26` became `mipmap-anydpi` with one adaptive icon, the duplicate round and monochrome layers and the legacy launcher PNGs are gone, and the splash logo moved to `drawable-nodpi` so it is no longer scaled up by density | 2   | P2  | none         | CONCERNS §4, lint |

### Epic E6: Feedback & Bug Report (M2, size S)

| ID     | Type    | Title                                                                                                                                                                                   | Pts | Pri | Blocked by | Source |
| ------ | ------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --- | --- | ---------- | ------ |
| S-6.1  | Story   | Settings → "Send feedback" / "Report a bug": opens a prefilled GitHub issue or email with app version + Android version the user can see and edit. **No automatic data, no vault data** | 3   | P1  | none       | FEAT-5 |
| EN-6.2 | Enabler | ✅ Done 2026-11-04. GitHub issue templates (bug report / feature request) that match the in-app fields                                                                                  | 1   | P2  | none       | FEAT-5 |

### Epic E7: Power Features (M3, size XL, to be split per feature)

| ID      | Type    | Title                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 | Pts | Pri | Blocked by | Source        |
| ------- | ------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --- | --- | ---------- | ------------- |
| S-7.1   | Story   | Password generator: ✅ partly done (cryptographically secure generator, accidental overwrite protection, lookalike character exclusion setting). Open: custom length slider modal & strength meter                                                                                                                                                                                                                                                                                                                                                                                                                                                                    | 5   | P2  | none       | SEC-7         |
| F-7.2   | Feature | ✅ Done 2026-11-08 (v1, PR #34): fill in apps and browsers after verification, generate-and-save on sign-up, save offer (Settings). Independent review done 2026-11-10, all findings fixed. Open: EN-7.2c. Later: Credential Manager provider/passkeys, inline (keyboard) suggestions, browser signing-certificate check, updating an entry when its password changes                                                                                                                                                                                                                                                                                                 | 13+ | P1? | E2, E3     | FEAT-1        |
| S-7.2a  | Story   | Won't do (decided 2026-11-11). The username of a suggested password still comes from the system save prompt after submitting; if the prompt is dismissed, the entry has no username. Asking for it on the generate screen was considered and declined                                                                                                                                                                                                                                                                                                                                                                                                                 | 3   | P2  | F-7.2      | CONCERNS      |
| S-7.2b  | Story   | ✅ Done 2026-11-11. The autofill account picker filters the already-decrypted list for the next frame instead of a database flow per keystroke, so the full list never flashes while typing                                                                                                                                                                                                                                                                                                                                                                                                                                                                           | 1   | P3  | F-7.2      | Self-review   |
| EN-7.2c | Test    | Autofill device QA that hasn't been run: sign-up and login forms in a native app, Firefox and other browsers, an API 27 emulator, Indonesian locale, dark theme, and auto-lock at 0 s and 5 min. Manual testing so far covers Chrome 149 on one emulator (including a cross-origin login iframe), and PIN unlock on API 28 and 29 emulators; unit tests cover the logic                                                                                                                                                                                                                                                                                               | 2   | P1  | F-7.2      | QA            |
| EN-7.2d | Enabler | ✅ Done 2026-11-11. Autofill review follow-ups (2026-11-10). Last one: the Settings "Autofill service" row did nothing on Android 13 and lower while Kupass was the active service (confirmed on API 33); it now offers a confirmed "Turn off autofill"                                                                                                                                                                                                                                                                                                                                                                                                               | 1   | P3  | F-7.2      | Review        |
| S-7.3   | Story   | ✅ Done 2026-09-19; revised 2026-09-21. Always-on favicons via Favget (public domain only, memory cached)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                             | 5   | P2  | EN-01      | FEAT-2        |
| S-7.4   | Story   | Categories/tags and favorites (proposed)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              | 5   | P3  | EN-03      | FEAT-3        |
| S-7.5   | Story   | Adaptive list-detail layout for tablets/foldables (proposed)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          | 5   | P3  | none       | FEAT-4        |
| EN-7.6  | Enabler | ✅ Done 2026-11-12. Navigation 3 (`navigation3` 1.2.1): `NavDisplay` over a saved back stack of typed keys, each with a per-navigation `entryId` that account grants bind to. `AppNavigator` is the only back stack writer. One set of transitions: public pages cross-fade, account pages slide up and back down, all in 400 ms. Device QA of the debug build on the API 37 emulator passed 2026-11-12: create, group, detail, and editor with the back key, the back gesture, and rotation; the open session was reused; after process death the restored detail showed only the lock screen. The R8 release build is first tested by the in-app update to `beta.2` | 5   | P3  | EN-04      | CONCERNS debt |

## 4. Critical Path & Order

```mermaid
graph LR
    EN01[EN-01 CI] --> EN02[EN-02 Format]
    EN01 --> EN03[EN-03 Migrations]
    EN01 --> EN04[EN-04 DI]
    EN04 --> EN05[EN-05 Typed events]
    EN01 --> EN06[EN-06 Crypto v2]
    EN06 --> BK[F-2.1 Portable backup]
    EN05 --> IMP[S-2.4 Atomic import]
    BK --> IMP
    EN03 --> ENC[EN-07 Encrypt all fields]
    EN06 --> ENC
    EN04 --> LOCK[S-3.1 App lock]
    LOCK --> AUTO[S-3.2 Auto-lock]
    ENC --> PERF[EN-5.2 List perf]
    BK --> M1DONE[M1 done]
    ENC --> M1DONE
    AUTO --> M1DONE
```

**Suggested order (one branch/PR each):**

1. EN-00 → EN-01 → EN-03 → EN-06 _(critical path; protects data before touching it)_
2. EN-2.1a → S-2.1b → S-2.1c _(fixes the Critical C-1)_
3. EN-04 → S-3.1 → S-3.2 _(app lock; can run in parallel with step 2)_
4. EN-07 → EN-05 → S-2.4 → S-2.5 → S-3.3 → **M1 done**
5. M2 in any order (EN-02 can move earlier if formatting churn becomes annoying)
6. M3 after deciding on Autofill

**Totals:** M0 ≈ 16 pts · M1 ≈ 40 pts · M2 ≈ 23 pts · M3 ≈ 38+ pts.

## 5. Decisions (answered by Danil, 2026-09-18)

1. **Q1 Search after full-field encryption:** decrypt in memory and filter in Kotlin. No SQLCipher.
2. **Q2 Backup KDF:** PBKDF2-HMAC-SHA256 (platform API). No Argon2 or native library.
3. **Q3 Key binding:** app lock at the **UI level only** for now. The vault key is _not_ bound to user authentication.
4. **Q4 Autofill:** an important Kupass feature. F-7.2 is P1 and is the first M3 item.
5. **Q5 Versioning:** **the app version stays `3.1.0`.** Milestones are not tied to version numbers, and agents never bump `versionName`/`versionCode`. Since 2026-11-11, release builds derive `versionCode` from the tag, so each beta updates the one before it.

## 6. Issue Creation Checklist

- [ ] Labels: `epic`, `feature`, `story`, `enabler`, `test`, `P0`–`P3`, `security`, `crypto`, `ui`, `build`, `ci`
- [ ] Milestones: `M0 Foundation`, `M1 Trustworthy Vault`, `M2 Polish & Light`, `M3 Features`
- [ ] Epic issues E1–E7 with the acceptance criteria above
- [ ] One issue per ID in §3, linked to its epic, with a "Blocked by" list from the tables
- [ ] Optional: a GitHub Project board (Backlog → Ready → In Progress → In Review → Done)
- [ ] Each PR references its issue (`Closes #N`) and follows Definition of Done (`prd.md` §7)
