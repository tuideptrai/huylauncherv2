# HUYLAUNCHER — GitHub Actions build

This source archive contains the HUYLAUNCHER branding, the HUY EZ MOD local `.jar` installer, and a GitHub Actions workflow.

## Build without building on Termux

1. Create a GitHub repository named `HUYLAUNCHER`.
2. Upload the contents of this folder to the repository root (not the enclosing folder).
3. Open **Actions** and select **Build HUYLAUNCHER APK**.
4. Press **Run workflow** (or push to `main` to trigger it automatically).
5. Wait for the run to finish successfully.
6. Open the run and download the **HUYLAUNCHER-APK** artifact. Extract `HUYLAUNCHER.apk`.

The workflow installs Java 17, Android SDK API 36, NDK 29.0.14206865 and CMake 3.22.1 on the GitHub-hosted runner, fetches the native source dependencies, generates a temporary debug signing key, and builds `:app_mojo:assembleFullDebug`.

`CURSEFORGE_API_KEY` is optional; without it, CurseForge API integration is disabled by the app build configuration.

The APK is debug-signed and intended for testing. Keep the upstream license and attribution notices when redistributing. No original signing keystores are included in this archive.
