# CookStart

Beginner-friendly Android cooking app built with Kotlin and Jetpack Compose.

## Download the APK from GitHub Releases (Assets)

Once this project is pushed to GitHub, `.github/workflows/build-apk.yml` automatically builds the APK and attaches it to the **Assets** section of your **Latest** GitHub Release:

1. Push this project to GitHub (via AI Studio's **Push to GitHub** option).
2. In your GitHub repository, open **Releases** (on the right sidebar) → **CookStart Latest APK** → **Assets** → click **`CookStart-debug.apk`** to download and install on Android.
3. You can also share or bookmark the direct download URL for your repository:
   `https://github.com/<your-username>/<your-repo>/releases/latest/download/CookStart-debug.apk`
4. To trigger a fresh build anytime, go to **Actions → Build & Publish Android APK → Run workflow**.

> **Note:** Make sure GitHub Actions has write permission in your repository (**Settings → Actions → General → Workflow permissions → Read and write permissions**) so the workflow can attach the APK to Releases.

## Download Directly from AI Studio

You can also open the **Settings** menu in AI Studio and choose **Generate APK / AAB** to build and download the APK directly without GitHub.
