# Vulmo — Native Android app

A **native Kotlin + Jetpack Compose** app for Vulmo, talking to the same Spring backend
(`https://api.vulmo.org`) as the web app — but with its own mobile-first experience
(login-first, KYC, account linking, remittance, FX chart). This is a separate codebase
from `vulmo-front` (the React/Capacitor web app); they share only the REST API.

> The previous Capacitor overlay that lived here has been moved to `_capacitor-overlay/`
> (it belongs to the React app, not this native project).

## Stack

- Kotlin 2.0 · Jetpack Compose (Material 3) · Navigation-Compose
- Hilt (DI) · Retrofit + OkHttp + Gson · Coroutines
- EncryptedSharedPreferences for token storage
- AGP 8.7 · Gradle 8.9 · compileSdk 35 · minSdk 26 · JDK 17

## Build & run

You need **Android Studio (Ladybug or newer)** with JDK 17+ (Android Studio's bundled
JBR is fine).

1. Open `C:\Users\veeni\workspaces\android\vulmo-android` in Android Studio.
2. Let it sync (it downloads Gradle 8.9 + dependencies on first run).
3. Pick an emulator or a connected device and press **Run**.

Command line (wrapper is included):

```bash
./gradlew assembleDebug
# -> app/build/outputs/apk/debug/app-debug.apk
```

### Pointing at a local backend

The API base URL is a `buildConfigField` in `app/build.gradle.kts`
(`API_BASE_URL`, default `https://api.vulmo.org/`). To hit a backend running on your
machine from the emulator, uncomment the `debug` override there — `10.0.2.2` is the
emulator's alias for your host's `localhost`. (Cleartext http to `10.0.2.2` already
works on the emulator; a real device needs the prod https URL.)

## What works today (Phase 0 + 1)

- Branded splash/theme (navy + white V), adaptive launcher icon
- **Login** (email/username + password) and **Signup** (worker/employer) wired to
  `/api/auth/login` and `/api/auth/register`
- Encrypted token persistence + auto-skip to the dashboard for returning users
- A dashboard shell that greets the logged-in user
- Retrofit client already wired for `/api/fx/history` (the new backend endpoint)

> **Backend note:** the FX endpoint (`/api/fx/history`) was added to the backend in this
> change. Rebuild + redeploy the backend jar so the app's FX chart has data once Phase 5
> lands.

## Google Sign-In

The button is present but disabled. Native Google sign-in needs a **Google OAuth Android
client** (with your debug + release SHA-1 fingerprints) registered under the existing
`314723781686-...apps.googleusercontent.com` project, then the Credential Manager flow
to obtain an ID token that we POST to `/api/auth/google`. Wired in a follow-up.

## Roadmap

| Phase | Scope | Status |
|-------|-------|--------|
| 0 | Project scaffold, theme, nav, DI, networking, secure storage | ✅ done |
| 1 | Login / Signup + session | ✅ done |
| 2 | KYC screen + backend (Sumsub) | next |
| 3 | Link bank account, skippable (TrueLayer) | next |
| 4 | Link crypto wallet, skippable (WalletConnect, non-custodial) | next |
| 5 | Dashboard (balance, score, transfers), money + crypto remittance, 1-month FX line chart | next |

Real KYC / bank / crypto integrations need third-party accounts + API keys; those phases
build the screens and a clean provider seam, with the live adapter dropped in once keys
exist.
