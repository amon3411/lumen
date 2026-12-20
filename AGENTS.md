# Android development (project guidance)

Apply this when working on this Android project (Gradle/Kotlin/Java Android app).

## Environment (Windows)
- Default Android SDK location: `%LOCALAPPDATA%\Android\Sdk` (or `ANDROID_HOME` / `ANDROID_SDK_ROOT`).
- Use the Gradle wrapper from the project root: `.\gradlew.bat` (not system `gradle`).
- Common tools: `adb`, `emulator`, `sdkmanager`, `avdmanager` (under SDK `platform-tools/` and `emulator/`).
- If the SDK/JDK is missing, say what is missing and give the exact install/check steps; do not guess paths.

## Project checks before changes
- Read `settings.gradle*`, top-level `build.gradle*`, `gradle/libs.versions.toml` (version catalog), and `app/build.gradle*` to understand modules, SDK versions, and dependencies.
- Confirm `local.properties` points to a valid `sdk.dir` (do not commit machine-specific secrets).
- Match the project's existing language/build style (Kotlin vs Java, Groovy DSL vs Kotlin DSL, Views/XML vs Jetpack Compose).

## Build & test commands (run from the Android project root)
- Build debug APK: `.\gradlew.bat :app:assembleDebug`
- Unit tests: `.\gradlew.bat test` (or `:app:testDebugUnitTest`)
- Instrumented tests (device/emulator required): `.\gradlew.bat connectedAndroidTest`
- Lint: `.\gradlew.bat lint`
- List tasks: `.\gradlew.bat tasks`

Report the exact command you ran and the key result/error.

## Implementation conventions
- Follow existing architecture/patterns (MVVM, Compose patterns, package structure, DI) rather than introducing a new one.
- Keep changes minimal and compatible with the project's `minSdk`/`targetSdk`/compile SDK.
- Add dependencies through the project's existing mechanism (version catalog / `buildSrc` / constants) when present.
- For UI changes, consider accessibility (content descriptions, touch targets) and configuration changes.
- For manifest/resources changes, keep names and resource qualifiers consistent with the project.

## Verification
- After code changes, run the narrowest relevant check first (unit tests/lint for touched module), then a broader build if needed.
- If you cannot run Android SDK/emulator commands in this environment, state that clearly and give the exact command for the user to run.
