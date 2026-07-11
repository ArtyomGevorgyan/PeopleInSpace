# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project overview

Kotlin Multiplatform project showing the current people in space and the ISS's live position, with clients on
Android (Jetpack Compose), Wear OS, iOS (SwiftUI), Desktop (Compose for Desktop), Web (Compose Wasm), a Ktor JVM
backend, and an MCP server — all sharing the same KMP code in `common`. It intentionally errs on the side of
minimalism as a KMP reference sample, so keep changes minimal/idiomatic rather than adding abstraction.

Data sources: [The Space Devs API](https://thespacedevs.com/llapi) and the [Open Notify PeopleInSpace API](http://open-notify.org/Open-Notify-API/People-In-Space/).

## Module map

- `common` — the shared KMP module. Contains almost all business logic: Ktor API clients (`remote/`), the
  SQLDelight-backed repository (`repository/`), Koin DI setup (`di/`), shared `ViewModel`s (`viewmodel/`), and
  shared Compose UI (`ui/`), including `expect`/`actual` map views per platform (android/iOS/jvm/wasmJs source sets).
- `app` — Android app (Jetpack Compose), plus a Glance-based home screen widget (`glance/`) and a RemoteViews-based
  widget experiment (`remotecompose/`).
- `wearApp` — Wear OS app (Compose for Wear OS), including a Wear tile (`tile/`).
- `PeopleInSpaceSwiftUI` — iOS app (SwiftUI), consumes `common` as a compiled framework via SKIE/CocoaPods.
- `SwiftExecutablePackage` — Swift command-line executable consuming `common` via Swift Package Manager.
- `compose-desktop` — Compose for Desktop client.
- `compose-web` — Compose for Web client (Kotlin/Wasm).
- `backend` — small Ktor JVM server (`Server.kt`) that proxies/serves the astros and ISS-position endpoints;
  deployable to Google App Engine via shadowJar.
- `mcp-server` — Model Context Protocol server (Kotlin MCP SDK) exposing a `get-people-in-space` tool, reusing the
  same `common` KMP code (Ktor, SQLDelight, Koin) — runnable over stdio or SSE.

## Architecture

- **DI**: Koin with KSP annotation processing (`@Single`, `@Module`, `@ComponentScan`) defined in
  `common/src/commonMain/kotlin/dev/johnoreilly/common/di/Koin.kt`. `CommonModule` scans `dev.johnoreilly.common`
  for singletons; each platform provides an `actual NativeModule` (HTTP engine, SQLDelight driver, context wrapper).
  `initKoin()` is the shared entry point called from every platform's app startup / `main`.
- **Networking**: `PeopleInSpaceApi` and `AstroviewerApi` (`common/.../remote/`) wrap a shared Ktor `HttpClient`
  (JSON content negotiation, optional logging) built in `Koin.kt`.
- **Persistence**: SQLDelight (`PeopleInSpaceDatabase`, schema in `common/src/commonMain/sqldelight`) is the source
  of truth for the UI; `PeopleInSpaceRepository.fetchAndStorePeople()` fetches from the API and replaces DB rows in
  a transaction, while `fetchPeopleAsFlow()` exposes the DB as a `Flow` that the UI observes. ISS position is
  polled directly from the API on a 10s interval (`pollISSPosition()`), not persisted.
- **ViewModels**: shared `androidx.lifecycle.ViewModel`s in `common/.../viewmodel/` (`PersonListViewModel`,
  `ISSPositionViewModel`) are `KoinComponent`s that inject the repository and expose `StateFlow<UiState>` sealed
  classes (Loading/Error/Success) — used directly by Compose clients (Android/Wear/Desktop/Web) and via SKIE by
  SwiftUI.
- **Platform UI**: shared Compose screens live in `common/.../ui/`; anything needing a native API (e.g. the ISS map)
  is declared `expect` in commonMain and implemented `actual` per source set (`androidMain`, `iOSMain`, `jvmMain`,
  `wasmJsMain`) — follow this pattern when adding new platform-specific shared UI.
- **Typesafe project accessors** are enabled in `settings.gradle.kts`, so module deps are referenced as
  `projects.common` etc., and versions come from `gradle/libs.versions.toml` (version catalog) via `libs.*`.

## Common commands

Build/test from the repo root; iOS is driven from Xcode/xcodebuild against `PeopleInSpaceSwiftUI`.

```bash
# Android app
./gradlew :app:assembleDebug
./gradlew :app:test                       # JVM unit tests
./gradlew app:connectedAndroidTest         # instrumentation tests (needs emulator/device)

# Shared/common module
./gradlew :common:compileDebugSources      # fast sanity build of shared KMP code (used by Junie guidelines)
./gradlew :common:jvmTest --tests "*Ui*"   # Compose Multiplatform UI tests (commonTest, run on JVM)

# Backend (Ktor)
./gradlew :backend:run                     # or run Server.kt directly from Android Studio
# then e.g. open http://localhost:9090/astros_local.json
./gradlew :backend:shadowJar               # build deployable uber jar
gcloud app deploy backend/build/libs/backend-all.jar --appyaml=backend/src/jvmMain/appengine/app.yaml

# Compose Desktop
./gradlew :compose-desktop:run

# Compose Web (Wasm)
./gradlew :compose-web:wasmBrowserDevelopmentRun
./gradlew :compose-web:assemble

# iOS
open PeopleInSpaceSwiftUI     # open the Xcode project/workspace directly
xcodebuild -workspace PeopleInSpaceSwiftUI/PeopleInSpaceSwiftUI.xcodeproj/project.xcworkspace \
  -configuration Debug -scheme PeopleInSpaceSwiftUI -sdk iphonesimulator ARCHS=arm64 EXCLUDED_ARCHS=x86_64

# Maestro UI flow (Android, requires app-debug.apk installed on device/emulator)
maestro test maestro/PeopleInSpace.flow

# MCP server (after :mcp-server:shadowJar) — wire into Claude Desktop config as:
# java -jar mcp-server/build/libs/serverAll.jar --stdio
```

Notes:
- If the web/wasm target's npm deps changed, CI first runs `./gradlew kotlinUpgradeYarnLock`.
- Wear OS CI currently only checks out/sets up JDK; there is no active `wearApp` test task in CI.
