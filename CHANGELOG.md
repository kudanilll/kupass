# Changelog

All notable changes to Kupass are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [3.1.0] - 2026-12-05

### Security

- Autofill matches a login form inside a frame from another site (an iframe) against that frame's site, never against the page around it, so an embedded third-party frame can't receive the page's accounts.
- The autofill unlock lasts for the auto-lock time from the last verification. Using autofill no longer extends it.
- Account access and background exemptions are isolated per activity instance. Starting or authenticating another Kupass activity cannot revive an account whose background timeout has expired.
- Copied passwords are cleared from the clipboard after 45 seconds on every Android version, including when Kupass is in the background.
- Vault data is excluded from Android cloud backup and device-to-device transfer on every Android version. Use the password-protected export to move your vault.
- Site names, usernames, URLs, and notes are now encrypted on the device like passwords. Existing vaults are upgraded automatically on first launch.
- The vault cache that speeds up app start is stored encrypted (AES-256-GCM, with a key wrapped by the vault's Keystore key) in app storage that Android never backs up or transfers. Kupass deletes it whenever it can't be read.

### Added

- In-app updates: when you open Kupass, it asks GitHub for a newer release, at most once an hour, and offers to install it. Download fetches the APK inside the app, checks it against the SHA-256 published with the release, and installs it; Android asks once to allow Kupass to install apps, and on Android 12 and later the update then installs without another prompt. Beta builds are offered newer betas, stable builds only stable releases. Later hides the offer until the next time you open Kupass, and a release Kupass has found is offered at every open until you install it, also without a connection. Settings › Check for updates asks GitHub right away. The request sends nothing about you or your vault.
- Settings shows a beta build's version as, for example, `3.1.0-beta.2`.
- Beta releases: pushing a tag such as `v3.1.0-beta.1` publishes the signed APK as a GitHub prerelease. Release builds take their versionCode from the tag, so each beta installs as an update over the previous one, and the stable release over every beta.
- Autofill: Kupass fills saved sign-ins in apps and supported browsers after fingerprint/face or device-credential verification, and stays unlocked for your auto-lock time. Before verification it shows nothing but "Kupass".
- On sign-up forms, Kupass suggests a strong password and saves it before filling it; the username is added when you confirm the save prompt. Kupass can also offer to save new sign-ins (Settings › Autofill, on by default).
- While Kupass is the autofill service, Settings › Autofill has a button for the default browser, such as "Use Kupass in Firefox". Chrome and browsers built on Chromium open "Autofill using another service". Firefox, Firefox Beta, and Firefox Nightly open their Passwords page, where their own saving and filling can be turned off. Browsers that open neither page get no button.
- Accidental password overwrite protection in the password editor: clicking the generator button when a password is already present displays a confirmation dialog before replacing it.
- Setting to exclude lookalike and ambiguous characters (O, 0, I, l, 1, |) from generated passwords in Security settings.
- Instant password generator on the password editor screen: generate strong, cryptographically secure 16-character passwords using a dice button next to the password field.
- The vault opens faster. Decrypted entries are cached, so only new or changed entries are decrypted, and the next app start reads the encrypted cache instead of decrypting every entry again. Switching to the vault after a large import no longer waits for the whole vault to be decrypted again.
- While the vault loads, the list shows placeholder rows instead of the empty-vault message.
- App entries imported from Google Password Manager get site icons, from the app's name or a domain read from its package name (for example `com.instagram.android` becomes `instagram.com`). Only that domain is sent; the package name never leaves the device.
- Local import from Google Password Manager CSV exports, including notes and Android app entries. Quoted multiline fields and exact password whitespace are preserved; invalid records and duplicates are reported as skipped.
- Account authentication unlocks an activity-local session with fingerprint/face or device credentials. Accounts can be opened and edited without another prompt until the selected background timeout expires. Launch, browsing, search, tabs, and new-entry creation stay public; export still requires fresh authentication.
- Site icons in the vault list, with domain-only requests to the Favget icon service. Icons are kept in memory and in an encrypted file on the phone, so each icon is fetched once instead of on every app start.
- Empty states for an empty vault (with an "Add password" button) and for searches without results.
- Portable encrypted backups: export asks for a backup password and encrypts the whole vault (PBKDF2-HMAC-SHA256 + AES-256-GCM), so a backup can be restored on a new phone or after reinstalling.

### Changed

- Kupass moved to [github.com/nielcode-oss/kupass](https://github.com/nielcode-oss/kupass). Update checks, the security report links and the docs use the new address.
- A new color palette from the Kupass brand: deep green `#004D25` with sage, a lime-tinted accent and a pale green-cream background in the light theme, and mint green on near-black green in the dark theme. The splash screen uses it too. Every text color keeps at least 4.5:1 contrast against its background, and the selected tab and row dividers stand out in both themes. With dynamic colors on (the default on Android 12 and later) Kupass still follows the wallpaper.
- The code is split into core modules (security, data, design system) built with shared Gradle convention plugins. The app behaves exactly as before, and CI now checks every module.
- The Home tab is now called Vault (Brankas in Indonesian) and uses a padlock icon.
- Encrypted backups now use the name `kupass-backup.kupass`, with the same portable v2 encrypted JSON format. Older `.json` backups remain importable, and import detects the format from validated content rather than filenames or provider MIME types.
- Every export requires fresh native authentication before the backup-password dialog. Permission is bound to one export request, expires after five minutes, and is consumed before writing the encrypted backup. Cancelled or stale pickers cannot export.
- Restored detail/editor destinations require authentication before any sensitive screen or ViewModel loads. Devices without a screen lock show guidance only when opening an existing account or exporting. An existing account that fails to load in the editor can never become an accidental new account.
- Site icons are always enabled when an entry has a public domain and the build has a Favget API key; the Settings toggle was removed. When the URL is empty, a single-word site name such as `GitHub` tries `github.com`.
- Dynamic colors now default to enabled on supported devices, and the open-source licenses screen follows Kupass's selected color scheme.
- Tightened the spacing between the bottom navigation and add button, added a subtle navigation shadow, and removed the duplicate add button from the empty-vault state.
- Updated the build toolchain to the latest stable releases: Android Gradle Plugin 9.5.3, Gradle 9.9.3 (checksum-verified wrapper), Kotlin 2.4.21 (Compose compiler and serialization plugin), and KSP 2.3.13.
- Updated development tooling: Spotless 8.11.0, detekt 2.0.0-alpha.7 with Compose detekt rules 0.6.10, and the SHA-pinned upload-artifact action 7.0.2.
- Updated libraries: Compose BOM 2026.09.00, Room 2.8.5, OSS Licenses 17.5.2 (plugin 0.13.0), kotlinx.coroutines 1.11.0, AndroidX Annotation 1.11.0, and Robolectric 4.18-beta-1 (Android 17 / API 37 support for tests).
- Navigation now uses Jetpack Navigation 3 (1.2.1). A new page slides in from the right, like on iOS, while the page under it drifts left and dims. Closing it, by the back button or the back gesture, slides it back out. The license pages in Settings open and close the same way, and swiping between Vault, Data, and Settings is unchanged.
- Kupass draws its own set of the icons it uses instead of including the whole Material icons library, so the release APK is smaller (about 3.7 MB).
- AppCompat 1.8.0 and Material Components 1.14.0 are now declared explicitly instead of arriving transitively.
- Redesigned bottom navigation: smoother spring animations, Material 3 tonal colors, and shadows on the navigation bar and the add button.
- The password detail screen puts Edit and Delete in one overflow menu.
- Text fields in the editor and backup dialogs match the password detail cards, and the editor stays usable with the keyboard open.
- Settings and Data pages fill the screen and scroll clear of the floating navigation.
- Settings shares Home's bottom content gradient. The navigation shadow is centered, and Data keeps navigation visible while providing native overscroll stretch on short content.
- Backup loading dialogs show the current import/export operation with centered progress and explanatory text.
- Search filters the already-decrypted vault in memory instead of decrypting every entry on each keystroke.
- Sites/apps with multiple accounts use the same vault item with a primary-color total badge on the right. Tapping opens an account list without a search bar; account details use the current authenticated session. Single-account sites remain normal account items.
- All pages use native overscroll feedback even when their content fits the viewport. Long content keeps normal scrolling; Data keeps its navigation visible.
- Search uses one input without an expanding popup. The heading collapses smoothly as search moves upward, results animate in place, and group badges retain their total account count when filtering.
- The app font is 94% smaller (3.9 MB → 236 KB) with identical rendering.
- Swipe an individual account physically left-to-right to request its existing delete confirmation; leftward swipes on Home reach Data, and vertical swipes still scroll. Site/app items never perform bulk deletion; accessibility delete uses the same confirmation.
- Lookalike characters, Offer to save logins, and Dynamic colors in Settings are switches you flip in place instead of Enable/Disable dialogs.
- Turning dynamic colors on or off recolors Kupass at once, without a restart.
- Settings has a new look built with mochi-compose: rounded cards without icons under the usual section titles, shorter text, and menus for language, auto-lock, and theme. Row text wraps at large font sizes instead of being cut off, and the page scrolls under a transparent status bar with a fade at the top, like the one at the bottom.
- Every other screen now uses the same mochi-compose look: rounded cards for the vault and account lists, a floating tab bar, Mochi title bars, buttons, text fields, menus, and dialogs on the detail, editor, lock, backup, and update screens, and in the autofill account list. TalkBack now names the copy buttons on the detail page, for example "Copy Username".
- In the light theme, pages and the splash screen use a darker tone and the cards a soft cream in place of white, so the cards stand out without glare. The tab bar uses Mochi's icons, filled for the open tab, and glides to the center when the add button hides. Site icons in the vault list have no circle behind them, the search field is solid so rows no longer show through it, and Data shows Export and Import as separate sections.
- The vault and Data pages scroll under the status bar the way Settings does. The vault headline fades out beneath it, and the search bar stops just below it while the list scrolls.
- The account list of a site, account details, and the editor have a large title like iOS, in the same style as the vault's headline and always on one line: a long title shrinks to fit. It fades into a lower title bar as the content scrolls under it, and the content bounces at the ends. Each detail and editor field sits in its own card under its name, the way Settings looks. In the editor, an eye button inside the password field shows or hides it, and a row below generates one. TalkBack reads the eye button as "Hide password" while the password is shown.
- Settings › Kupass opens the Kupass website, kupass.nielcode.com, instead of the GitHub repository.
- A new app icon: the Kupass key from the new logo, mint on deep green. Android 13 and later can tint it with the other themed icons.
- The splash screen shows the same key as the app icon, in the app primary color. On Android 12 and later it builds itself from the bow to the teeth while it grows into place, in 0.6 seconds. When Kupass is ready sooner, the splash screen waits for the whole key.
- The splash key takes the Kupass primary color instead of a fixed green. With dynamic colors on Android 12 and later, the key and the splash background take your wallpaper colors like the rest of Kupass.

### Removed

- The Developer entry in Settings.

### Fixed

- Tapping a tab in the bottom bar highlights it right away, instead of passing through the tab in between. The add button and the bar's position change with the page from the start, rather than jumping sideways halfway through. A short swipe that snaps back no longer moves the bar.
- Going back from an account's details or editor sometimes showed the lock screen on the page as it slid away. The page now keeps what it showed until it is gone.
- On Android 12 and later, the splash screen used the phone's light or dark mode even when Settings › Theme chose the other one.
- On the Data page, swiping to Vault or Settings stopped working after one drag up or down, and the page never stretched at its edges.
- On Xiaomi phones with MIUI, a light bar covered the gesture navigation area in the light theme.
- On Xiaomi phones with MIUI 14, Kupass showed the phone's system font instead of its own fonts.
- On Android 13 and lower, tapping Settings › Autofill service did nothing while Kupass was the active service. The row now offers to turn autofill off, after a confirmation.
- After Kupass was force-stopped, Settings › Autofill showed the service as off, and hid the browser button, until another app asked for autofill.
- Saving a two-step sign-in from autofill (username on one screen, password on the next) keeps the username.
- The autofill account search no longer shows the whole vault for a moment on each keystroke.
- Autofill unlock with a PIN, pattern, or password works on Android 8.1 to 10, where the PIN screen is a separate screen. Kupass closed its unlock screen as soon as the PIN screen opened, so nothing was filled after entering the PIN.
- Tapping Kupass in an autofill list works even after Android has shown a newer list for another field; a newer list no longer disables the rows of an older one.
- Rotating the screen during autofill no longer asks for verification again, and no longer saves a suggested password twice.
- Saving a sign-in from autofill no longer renames another saved account that has the same password. Kupass only adds a username to an entry that has none; anything else becomes a new entry.
- On change-password forms, autofill saves the new password instead of the current one and keeps the entry with the old password. A suggested password goes only into the new-password fields, and a saved account's password only into the current-password field.
- Typing in the vault search no longer drops letters or puts new letters in front of the ones already typed.
- Clearing a search that found nothing with the X button shows the vault list again instead of an empty screen.
- The release workflow called a release unit-test task that AGP 9 no longer creates, so a tagged release would have failed before building. It now runs the unit tests of every module.
- Google CSV import accepts normalized headers and aliases, optional username/password/url/note columns or empty values, extra unrecognized columns, blank record separators, comma/semicolon delimiters, omitted trailing columns, and BOM-marked UTF-16 as well as strict UTF-8. Credential fields are preserved exactly; malformed data still inserts nothing.
- CSV errors identify the supported columns instead of incorrectly referring to a JSON file.
- Import errors distinguish selected-file access failures from account storage/encryption failures, while keeping error messages free of credential values.
- Editing imported entries preserves username and note formatting and accepts nonempty whitespace-only passwords. Empty passwords and blank site names still disable Save.
- Import waits for a cancelled native export prompt's terminal callback before accessing the selected file or vault.
- Imports reject malformed UTF-8, CSV headers, quotes, and row widths before any insertion, and limit input to 32 MiB and 10,000 data entries including skipped rows. Duplicate submits are ignored and cancelled import passwords are cleared.
- Android app facet URLs never trigger site-icon lookups for package names or guessed website domains.
- Rapid returns from the Android launcher now enforce the account background timeout even when the activity resumes without stopping first.
- Type-aware detekt analysis now resolves generated Java classes such as `BuildConfig` instead of reporting compiler errors.
- Importing is now all-or-nothing, skips entries that already exist (or appear twice in the file), and reports how many were imported and skipped.
- Importing an old backup made on another device no longer imports encrypted text as passwords. The import is refused with an explanation.
- Encryption failures no longer fall back to storing plaintext, and unreadable entries are no longer shown as ciphertext.
- The English backup progress line says "1/1 password" instead of "1/1 passwords".
- Copied passwords are now cleared from the clipboard without crashing on Android 8.1 (API 27), where `clearPrimaryClip()` is unavailable.

## [2.0.0] - 2024-02-11

See the [GitHub release](https://github.com/nielcode-oss/kupass/releases/tag/v2.0.0).

## [1.0.0] - 2023-10-26

See the [GitHub release](https://github.com/nielcode-oss/kupass/releases/tag/v1.0.0).

[Unreleased]: https://github.com/nielcode-oss/kupass/compare/v3.1.0...HEAD
[3.1.0]: https://github.com/nielcode-oss/kupass/compare/v2.0.0...v3.1.0
[2.0.0]: https://github.com/nielcode-oss/kupass/compare/v1.0.0...v2.0.0
[1.0.0]: https://github.com/nielcode-oss/kupass/releases/tag/v1.0.0
