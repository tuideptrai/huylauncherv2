# HUYLAUNCHER

Minecraft: Java Edition launcher for Android, with a fully redesigned UI
("Aurora" light / "Midnight Neon" dark theme, violet → cyan gradient accents).

Based on [ZalithLauncher](https://github.com/ZalithLauncher/ZalithLauncher)
(GPL-3.0). Rebranded and re-themed as **HUYLAUNCHER**.

## Build
```
./gradlew assembleDebug
```
Requires Android SDK 34, NDK 25.2.9519653, JDK 17. Optionally set
`CURSEFORGE_API_KEY` for CurseForge downloads.

## License
GPL-3.0 (see `LICENSE`). Original copyright remains with the ZalithLauncher /
PojavLauncher authors; HUYLAUNCHER modifications are released under the same license.

## Beta notes
- App id: `com.huy.huylauncher` (does not clash with ZalithLauncher).
- **Mod Manager**: sidebar → "Mod Manager" opens the mods folder of the selected version
  (enable / disable / delete mods, search & download mods).
- **Update notice**: the launcher checks the newest release of its own GitHub repo
  (`BuildConfig.UPDATE_REPO`, filled automatically by GitHub Actions) and shows a dialog + a
  banner on the home screen when a newer build exists. Release tags look like `v1.0.0-alpha.N`;
  the trailing number is the build number that is compared.
  Local builds can set the repo with `-Phuy_github_repo=OWNER/REPO`.
