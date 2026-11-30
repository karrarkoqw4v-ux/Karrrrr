# karii Voi — Android Native

An Android-native Kotlin + Jetpack Compose starter implementing a dark social-app UI based on the supplied three-screen visual reference (Discover, Search, Profile).

## Requirements
- Android Studio (current stable)
- JDK 17
- Android SDK Platform 35
- Android Gradle Plugin 8.9.2 / Gradle 8.11.1

## Open and build
1. Extract this folder.
2. Open the `karii-voi` folder in Android Studio.
3. Allow Gradle sync and install any requested Android SDK components.
4. Choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. The debug APK will be created at `app/build/outputs/apk/debug/app-debug.apk`.

Or from a terminal with Gradle 8.11.1 installed:

```bash
gradle assembleDebug
```

## Current implementation status
- Native Android app using Kotlin and Jetpack Compose (no HTML, CSS, or JavaScript).
- Dark visual system with purple accents.
- Discover screen with stories and feed cards.
- Search screen with trending cards.
- Profile screen with stats and media tiles.
- Bottom navigation and create/messages entry screens.
- Local account registration/login using Room database.

## Important limitations
This is an initial UI + local-auth prototype, not a production social network. Real photo/video upload, live messaging, remote accounts, push notifications, moderation, and cloud synchronization require a deployed backend, storage, and service credentials. The displayed feed tiles and profile metrics are sample UI content, not real user content. Do not use real passwords for testing.

The current build environment used to prepare this source archive does not include Android SDK, Android Gradle Plugin caches, or a Gradle installation, so an APK could not be compiled or verified here. Build the APK using Android Studio and the steps above.
