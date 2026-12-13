# Unani360AI Android MVP

This is a research prototype, not a clinical decision-support or prescribing app.

## Build APK on GitHub
1. Upload the **contents** of this folder to the root of a GitHub repository.
2. Open the repository's Actions tab.
3. Run **Build Unani360AI APK** (or push to the main branch).
4. Open the completed workflow run and download the `Unani360AI-debug-apk` artifact.
5. Extract the artifact ZIP and install `app-debug.apk`.

The workflow uses GitHub-hosted runners, JDK 17 and Gradle 8.9.

## MVP features
- Hinglish and English UI toggle
- Search medicine/research terms using Europe PMC public REST API
- Displays research titles, years, journals, abstracts and source links
- Optional Gemini evidence summary; user supplies their own API key in Settings

## Important
- Europe PMC is a research literature index, not a complete Unani pharmacopoeia.
- Verify ingredients and formulations against authoritative monographs (UPI/NFUM/CCRUM).
- AI summaries can be incomplete or wrong. Do not use this prototype for diagnosis, prescribing, or emergency decisions.
- Gemini API availability, model names, limits and terms can change.
App credit shown on the home screen: **Created by Dr.Azhar and Dr.Adil**.
