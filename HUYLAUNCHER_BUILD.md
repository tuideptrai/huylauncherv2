# HUYLAUNCHER

HUYLAUNCHER is a customized Android launcher build based on the supplied MojoLauncher source tree.

## Custom changes

- App name and Android application ID changed to `vn.huy.huylauncher`.
- Custom emerald H icon.
- Home-screen **HUY EZ MOD** shortcut.
- HUY EZ MOD opens Android's document picker for a local `.jar` mod and copies it into the `mods` folder of the currently selected Minecraft instance.
- Existing Minecraft runtime, account, renderer, and loader features are retained from the upstream source.

## EZ MOD notes

- Select a mod `.jar` file. The launcher copies it; it does not modify the original file.
- The selected Minecraft instance must already have a compatible mod loader (for example Fabric or Forge).
- The mod must match that Minecraft version and loader. This first HUY EZ MOD build does not automatically resolve mod dependencies or validate compatibility.
- For a shared-data instance, the mod is copied to the shared game directory's `mods` folder.

## Build APK

The GitHub Actions workflow `.github/workflows/android.yml` builds the `fullDebug` variant and publishes an artifact named **HUYLAUNCHER-APK** containing `HUYLAUNCHER.apk`.

For a local build from this ZIP, first fetch the native source dependencies (the uploaded ZIP does not contain Git submodule contents), install Android SDK/NDK components required by the Gradle project, then run:

```bash
git clone --depth 1 https://github.com/MojoLauncher/glfw.git glfw
git clone --depth 1 https://github.com/MojoLauncher/mojoexec.git mojoexec
git clone --depth 1 https://github.com/MojoLauncher/MojoSDL.git sdl
git clone --depth 1 https://github.com/MojoLauncher/NoBlocklist.git NoBlocklist
./gradlew :app_mojo:assembleFullDebug
```

The APK output is:

```text
app_mojo/build/outputs/apk/full/debug/app_mojo-full-debug.apk
```

The APK is a debug-signed build. It is not a Play Store release.

## License

This project retains the upstream license and notices. Keep the original attribution and license files when redistributing.
