# Thu Chi Mộc (Android)

An offline-first Vietnamese income and expense tracker starter app.

- Package: `vn.thuchi.moc`
- App label: `Thu Chi Mộc`
- Kotlin + Jetpack Compose + Material 3
- Room local database
- Minimum Android: 8.0 (API 26)
- Compile/target SDK: 35
- No login, VIP/subscription, ad SDK, analytics SDK, or Internet permission in the starter manifest

## Build APK automatically on GitHub

This repository includes GitHub Actions at `.github/workflows/android.yml`. It builds a **debug APK** when code is pushed to `main`/`master`, on pull requests, or manually.

1. Create a GitHub repository (Private is recommended).
2. Upload/push the contents of this project folder to the repository root. Do not upload the ZIP file as a single file.
3. Open the repository's **Actions** tab and select **Build Thu Chi Moc APK**.
4. For a manual build, click **Run workflow**.
5. When the run succeeds, open that run and download the artifact named **ThuChiMoc-debug-apk**. Unzip the artifact to find the APK.

The first build can take several minutes while Gradle and Android SDK packages are installed.


## Local build in Android Studio

Open the project folder in Android Studio with JDK 17 configured. Sync Gradle, then choose **Build > Build APK(s)**. This project currently uses the Gradle command installed by CI and does not include the Gradle Wrapper scripts/JAR.


## Signing

The CI artifact is a **debug-signed APK**, intended for testing. For release distribution, create your own release keystore and configure signing locally or through protected GitHub Actions secrets. Never commit keystore files, signing passwords, or private keys.


## Project status

This is an early starter project, not a feature-complete recreation. The current UI/data layer includes a dashboard, add-transaction dialog, transaction list, and basic totals/category summary. Editing/deleting individual transactions, wallet management, budget rules, robust date/month filters, charts, and backup/restore still need implementation and testing.


## Assets

Selected images, category data, localization snippets, and font assets are retained in `app/src/main/assets/original/` as reference/reuse assets. Review rights and licenses for any asset before distributing a public build.
