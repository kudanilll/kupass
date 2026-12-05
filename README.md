<p align="center">
	<img src="image/banner.jpg" alt="Kupass: your vault never leaves your phone">
</p>

# Kupass

Kupass is a password manager for Android that keeps your vault on your phone. You don't create an account, nothing syncs to a server, and every password is encrypted on the device before it is saved.

It is free, open source, and works without an internet connection.

<p align="center">
	<img src="image/showcase-light.jpg" alt="Kupass screens in light mode: the vault, the password generator, a saved account, and settings">
</p>

## Why Kupass

### Your passwords stay on your phone

Kupass saves your vault only on your phone. Every field of every account, from the site name to your notes, is encrypted with a key that Android Keystore protects and that can't be copied off the device. Kupass collects no analytics and sends no crash reports.

### Sign in with your fingerprint

Kupass fills usernames and passwords in apps and browsers after you confirm with your fingerprint, face, or screen lock. Until you do, the autofill suggestion just says "Kupass", so someone holding your unlocked phone can't see which accounts you have.

### A strong password in one tap

On a sign-up form, Kupass suggests a strong password and saves it before it fills it in, so you never lose a password you just made up. In the app, the dice button next to the password field makes a new 16-character password, and you can leave out characters that are easy to confuse, such as O and 0.

### Only you can open an account

Opening a saved account asks for your fingerprint, face, or screen lock. Passwords you copy are cleared from the clipboard after 45 seconds, and Android blocks screenshots and screen recordings of Kupass.

### Take your vault to a new phone

Export your whole vault as one file, locked with a password you choose, and restore it on any phone running Kupass. Moving from Google Password Manager? Export your passwords there and import the file into Kupass.

### Updates you can trust

Kupass tells you when a new version is out. It downloads the update, checks it against the SHA-256 checksum published with the release, and Android installs only an update signed with Kupass's own key.

Kupass speaks English and Indonesian, and comes in light and dark themes that follow your wallpaper's colors on Android 12 and later.

<p align="center">
	<img src="image/showcase-dark.jpg" alt="Kupass screens in dark mode: the vault, the password generator, a saved account, and settings">
</p>

## Privacy

Your usernames, passwords, and notes never leave your phone, unless you export a backup yourself. Kupass goes online for two things only: to ask GitHub whether a new version exists, at most once an hour, and to load site icons, which sends only a site's domain, such as `github.com`.

[SECURITY.md](SECURITY.md) explains how Kupass protects your vault, what it can't protect against, and how to report a security problem.

## Download

Download the latest APK from [GitHub Releases](https://github.com/nielcode-oss/kupass/releases/latest). Kupass needs Android 8.1 or newer. Once it is installed, Kupass offers each new version itself.

Every release also has a `.sha256` file. To check the APK before you install it, download both into the same folder and run:

```bash
sha256sum -c kupass-vX.Y.Z.apk.sha256
```

## Contributing

Bug reports, ideas, and pull requests are welcome. [CONTRIBUTING.md](CONTRIBUTING.md) explains how to build Kupass from source and what a pull request needs. Please report security problems privately, as described in [SECURITY.md](SECURITY.md).

## Support

If Kupass keeps your passwords safe, you can [buy me a coffee](https://www.buymeacoffee.com/kudanil). Feedback helps just as much: open an issue and tell me what works and what doesn't.

## License

Kupass is licensed under the GNU General Public License v3.0 (GPL-3.0). See the [`LICENSE`](LICENSE) file for the full text.

```
Copyright (C) 2023-present  Achmad Daniel Syahputra

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU General Public License for more details.
```
