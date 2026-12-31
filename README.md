<div align="center">

<img src="assets/readme/banner.jpg" alt="BitInstaller, an Android save editor" width="100%" />

**Review and edit local saves from supported BitLife-family games on Android.**

[![Download latest APK](https://img.shields.io/badge/Download-Latest%20APK-635BBA?style=flat-square)](https://github.com/BIDAZA/BitInstaller/releases/latest/download/BitInstaller.apk)
![Android 12 or later](https://img.shields.io/badge/Android-12%2B-635BBA?style=flat-square)
![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-635BBA?style=flat-square)
[![MIT License](https://img.shields.io/badge/license-MIT-635BBA?style=flat-square)](LICENSE)

[Download](#download) · [Features](#features) · [Use the save editor](#use-the-save-editor) · [Troubleshooting](#troubleshooting) · [Develop](#develop)

</div>

> **Development build.** Keep a separate copy of any save you plan to edit. BitInstaller is an independent project and is unaffiliated with the game publishers.

## Download

- [**Download latest APK**](https://github.com/BIDAZA/BitInstaller/releases/latest/download/BitInstaller.apk) (direct install for Android 12 or later)
- [**View pinned latest release**](https://github.com/BIDAZA/BitInstaller/releases/latest) (build commit, notes, and SHA-256 checksum)

The pinned release is rebuilt automatically on every push to `main`.

## Features

- **Save slots.** See the character, age, and file details for each readable slot.
- **Field editing.** Browse stats and family records, or search across ordinary and advanced fields.
- **Review before saving.** Changes stay in a draft until you choose **Save**. Leaving a slot with unsaved changes prompts you to confirm.
- **Scan feedback.** See how many slots have been scanned, keep the previous list visible during a rescan, and retry a failed scan from the same screen.

<details>
<summary>Save editor illustration</summary>

<img src="assets/readme/save-files.jpg" alt="Three acrylic file cards and a purple stylus" width="100%" />

The README artwork is illustrative.

</details>

## Use the save editor

1. Open **Save editor** and choose a supported game.
2. Tap **Open editor** on the slot you want to review.
3. Browse sections or use **Search fields**. The results include field labels and their location in the save.
4. Check the edited values, then tap **Save changes**. Wait for the save confirmation before leaving the editor.

The app requires Android 12 or later. It works with direct root access (Magisk, KernelSU, APatch) or Shizuku to read and write game save data.

## Troubleshooting

| What you see | What to do |
| --- | --- |
| No supported games found | Check whether a supported game is installed on this device. |
| No save slots found | Create an in-game save, return to BitInstaller, and tap **Rescan**. |
| A scan fails | Read the message above the list and tap **Try again**. |
| Advanced fields fail to load | Return to the slot list and reopen the slot. |
| A value is rejected | Read the message below the field and enter a value of the indicated type or range. |

## Develop

Use a full JDK 21 and Android SDK 37. The project pins Gradle and its Android dependencies. From a checkout, run:

```sh
./scripts/check-save-editor
```

The script compiles the app, runs Spotless, Detekt and Android lint, then verifies the search and draft regression suites. It limits Gradle to two workers and exits without a persistent build or Kotlin compiler daemon.

| Directory | Purpose |
| --- | --- |
| `app/src/main/kotlin/dev/bitinstaller/app/home/` | Android UI, navigation and save-editor state |
| `app/src/main/kotlin/dev/bitinstaller/app/save/` | Save models, parsing and field conversion |
| `app/src/test/` | Unit tests |
| `assets/readme/` | README artwork |

## License

BitInstaller is licensed under the [MIT License](LICENSE). Lexend is bundled under the [SIL Open Font License](app/src/main/assets/licenses/lexend.txt).

<div align="center">

[Report an issue](https://github.com/BIDAZA/BitInstaller/issues) · [Upstream project](https://github.com/S0methingSomething/BitInstaller-dev)

</div>
