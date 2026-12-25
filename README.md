## Android 1.0.1 · Startup update

Install this test APK over the 1.0.0 test build by tapping Update. The window controls now initialize after the content view. A recovery screen displays the failing stage and offers a browser shortcut if initialization throws an exception. This update has not been tested on a physical phone. The original website is unchanged.

# Shivam Portfolio · Android

A separate native Kotlin Android application for [Shivam Chaurasiya's engineering portfolio](https://shivam-du.github.io/). The original website is loaded live using Android WebView. This project does not require edits to the public portfolio or its repository.

## Features

- Cream-and-forest brand palette based on the existing website, with an adaptive SC launcher icon and Android 12+ launch splash.
- Native bottom navigation: Home, Projects, Certificates, CV, More.
- In-app portfolio pages, project case studies, credentials and existing website interactions.
- About, Experience, Contact, refresh, native share and open-in-browser actions.
- Direct PDF download via Android DownloadManager to the device's Downloads folder.
- External GitHub, LinkedIn, email and phone links handled by appropriate external apps.
- Loading indicator, offline/error message and retry; Android back navigates in WebView history.
- HTTPS-only embedded portfolio, restricted local file access, no custom native JavaScript bridge, no extra app analytics. The website's existing consent and analytics logic still runs in the WebView.

## Install the APK

1. Transfer the provided APK to an Android 10 (API 29) or newer device.
2. Open it in **Files** or your file manager. Android may request permission for that particular app to install unknown apps. Enable it only if you trust this APK, then install.
3. Open **Shivam Portfolio** and allow the site to load with an internet connection.
4. Turn the unknown-app installation permission back off after installation if it was enabled.

The debug build is for personal testing, not Play Store distribution. It is signed with a development key. A public release should use your own securely stored release signing key. An APK built later with a different key cannot update this installation directly; uninstall the old build first (app-local preferences will be lost).

## Open the project on Windows

1. Install Android Studio: https://developer.android.com/studio
2. Extract this ZIP to a permanent folder such as `D:\\Projects\\ShivamPortfolioApp`.
3. Open Android Studio, select **Open**, and select the folder with `settings.gradle.kts`.
4. Complete Gradle sync. Install **Android SDK Platform 35** and **Build-Tools 35.0.0** in SDK Manager if prompted. Select JDK 17 (or a compatible bundled JDK) as the Gradle JDK.
5. Connect your phone with USB debugging enabled, or create an emulator, and click **Run**.
6. To compile an APK, open Android Studio Terminal and run:

   ```powershell
   .\gradlew.bat :app:assembleDebug
   ```

   The result is `app/build/outputs/apk/debug/app-debug.apk`.

## Build and check from a terminal

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

Gradle 8.9, Android Gradle Plugin 8.7.3, Kotlin 2.1.10, Android SDK 35. Minimum Android version: 10.

## Source map

| File | Purpose |
|---|---|
| `app/src/main/java/com/shivamdu/portfolio/MainActivity.kt` | Native UI, WebView, navigation, PDF downloads, external links, error handling |
| `PortfolioLinks.kt` | Website URL, exact section links and origin-based routing |
| `AndroidManifest.xml` | App identity, launcher, internet permission |
| `app/src/main/res/` | App icon, colors, vectors, splash theme |
| `app/build.gradle.kts` | Android SDK levels and application version |
| `app/src/test/` | URL routing and navigation unit tests |
| `.github/workflows/android.yml` | Optional GitHub Actions debug build and artifact |

## Separate GitHub repository

Create a new empty **shivam-portfolio-app** repository on GitHub, not the existing website repo. In PowerShell, open the extracted project directory:

```powershell
git init
git add .
git commit -m "Initial Android portfolio app"
git branch -M main
git remote add origin https://github.com/shivam-du/shivam-portfolio-app.git
git push -u origin main
```

The included GitHub Actions workflow builds a debug APK on pushes to main or by manual dispatch. Find the artifact in the completed Actions run. If the new repository already has initial files, clone it first and copy this project into the clone rather than forcing a push.

Do not add release signing keys, `local.properties`, or compiled build directories to Git.

## Device test checklist

- Launch on Android, check app icon/splash, status bar, and bottom navigation.
- Open Projects and a case study; press Android Back.
- Open Certificates and use the website's credential interactions.
- Tap CV; confirm Android Downloads contains a readable PDF.
- Check GitHub, LinkedIn, and Contact; external links should open the corresponding app/browser.
- Check Share and refresh, existing website theme toggle and analytics consent.
- Switch to airplane mode, refresh; the app should offer a retry if loading fails.
- Rotate the device and check layout and restored navigation.
- Confirm website content updates after refresh; the app has no separate portfolio content to maintain.

Internet is required for live content. The app does not guarantee offline viewing. The native navigation uses the existing site's current section IDs; if those are renamed in future website updates, update PortfolioLinks.kt accordingly.

## Optional standalone Linux build

If Gradle dependency resolution is unavailable, the included `tools/build-with-sdk.sh`
can build a debug APK directly with Android SDK build-tools 35.0.0, Android platform 35,
the standalone Kotlin 2.1.10 compiler, a JDK (or an Eclipse ECJ compiler JAR with a Java runtime),
and `zip`. Set `ANDROID_HOME` and `KOTLIN_HOME` and run the script. For Kotlin 2.1 metadata compatibility, set `R8_JAR` to Google's R8 8.7.18 JAR (which includes D8). No release keys are included.

The supplied debug APK was assembled with these official SDK and Kotlin tools rather than Gradle,
because Gradle's remote plugin resolution failed in the build environment. The project includes
the normal Gradle wrapper and build files for use with Android Studio. All five URL-routing unit
tests passed. On-device UI, PDF-download behavior, and device installation still need a smoke test.
