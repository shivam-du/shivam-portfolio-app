# Shivam Chaurasiya · Android Portfolio

[![Build Android APK](https://github.com/shivam-du/shivam-portfolio-app/actions/workflows/android.yml/badge.svg?branch=main)](https://github.com/shivam-du/shivam-portfolio-app/actions/workflows/android.yml)

[Explore my portfolio](https://shivam-du.github.io/) · [Download my CV](https://shivam-du.github.io/assets/Shivam-Chaurasiya-CV.pdf) · [Connect on LinkedIn](https://www.linkedin.com/in/shivamchaurasiyadu/)

I'm a final-year Electronics and Communication Engineering student at the Faculty of Technology, University of Delhi, specialising in VLSI design. I built this Kotlin app to make it easy to explore my projects, inspect circuit diagrams and simulation results, and save my CV on an Android phone.

## App screenshots

| Home | Projects | Certificates | Dark mode |
| :---: | :---: | :---: | :---: |
| [![Home in light mode](https://github.com/user-attachments/assets/400e8b49-746a-480b-9341-763fcec71653)](https://github.com/user-attachments/assets/400e8b49-746a-480b-9341-763fcec71653) | [![Project filters and UART chip layout](https://github.com/user-attachments/assets/2c7b456b-1fea-4d4f-9218-f5cffeff0a2a)](https://github.com/user-attachments/assets/2c7b456b-1fea-4d4f-9218-f5cffeff0a2a) | [![ISWDP and VLSI training certificates](https://github.com/user-attachments/assets/1ea8e028-6241-42e7-8a56-81fa7c551a8d)](https://github.com/user-attachments/assets/1ea8e028-6241-42e7-8a56-81fa7c551a8d) | [![Home in dark mode](https://github.com/user-attachments/assets/4200f273-092c-4a36-9302-1cd60507cdf2)](https://github.com/user-attachments/assets/4200f273-092c-4a36-9302-1cd60507cdf2) |

## Selected engineering work

Three of the [nine project case studies](https://shivam-du.github.io/index.html#work) show how I approach design and verification at different scales.

| Project | What I worked on |
| --- | --- |
| [UART transceiver · RTL to GDSII](https://shivam-du.github.io/projects/01-uart-rtl-to-gdsii.html) | Designed a modular UART in Verilog and took it through synthesis, placement and routing to a verified GDSII layout using OpenLane 2 and SKY130A. |
| [Chaotic systems for secure communication](https://shivam-du.github.io/projects/02-chaotic-secure-communication.html) | Simulated a CMOS current feedback operational amplifier, Chua’s oscillator and binary modulation in LTspice. |
| [Wide-bandgap semiconductor characterisation](https://shivam-du.github.io/projects/03-wide-bandgap-semiconductors.html) | Analysed the optical and structural properties of semiconductor samples using photoluminescence, X-ray diffraction and Raman spectroscopy. |

## How the app works

I keep the [website](https://github.com/shivam-du/shivam-du.github.io) and Android app in separate repositories. Android WebView loads the live site, so I can publish a new project or update my CV without rebuilding the APK. **An internet connection is required** to load the portfolio.

- **Navigation** — The bottom bar opens projects and certificates. Android Back follows browsing history, and the More menu includes sharing and browser shortcuts.
- **Downloads** — Android DownloadManager saves the CV and other portfolio PDFs in the phone’s Downloads folder.
- **Link handling** — Only HTTPS pages on `shivam-du.github.io` open inside the app. GitHub, LinkedIn and email links go to external apps.
- **Recovery** — A failed page load offers a retry. If app startup fails, a recovery screen shows the failing step and a shortcut to the website.

## Build and test

Open the repository root in Android Studio. Use JDK 17, Android SDK Platform 35 and Build Tools 35.0.0. The app supports Android 10 (API 29) and above.

**Windows PowerShell**

```powershell
.\gradlew.bat lintDebug testDebugUnitTest assembleDebug
```

**macOS or Linux**

```bash
bash gradlew lintDebug testDebugUnitTest assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

[GitHub Actions](https://github.com/shivam-du/shivam-portfolio-app/actions/workflows/android.yml) runs the same checks on pushes to `main`. Open a successful run and download **Shivam-Portfolio-debug-APK** from **Artifacts** to try a test build. Debug builds signed with different keys cannot update each other in place.

## Inside the code

| File | Responsibility |
| --- | --- |
| [MainActivity.kt](app/src/main/java/com/shivamdu/portfolio/MainActivity.kt) | Screen layout, WebView lifecycle, navigation, sharing and downloads |
| [PortfolioLinks.kt](app/src/main/java/com/shivamdu/portfolio/PortfolioLinks.kt) | URL classification and active tab selection |
| [PortfolioLinksTest.kt](app/src/test/java/com/shivamdu/portfolio/PortfolioLinksTest.kt) | Five tests for page routing, PDF downloads, external links, blocked URLs and tab selection |

### Version 1.0.1

The first build crashed on my Samsung Galaxy during startup. I moved system bar setup until after the activity had created its screen and added a recovery screen. I confirmed that the updated app launched successfully on the same phone.
