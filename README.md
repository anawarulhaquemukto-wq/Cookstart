# CookStart (v1.1.0)

A beginner-friendly Android cooking guide built with Kotlin and Jetpack Compose using the **Natural Tones** Material 3 design.

---

## Download CookStart APK (GitHub Releases → Assets)

> **[Download CookStart.apk (Latest)](../../releases/latest/download/CookStart.apk)** • **[Download CookStart.apk (`cook-start` Release)](../../releases/download/cook-start/CookStart.apk)** • **[Open CookStart Release Assets](../../releases/tag/cook-start)** • **[All Releases](../../releases)**

This repository includes an automated GitHub Actions workflow (`.github/workflows/build-apk.yml`) that builds the Android installer and attaches **`CookStart.apk`** plus all project files to the **`CookStart`** GitHub Release (`cook-start` tag).

### Option 1: One-Click Download from GitHub Releases → Assets
1. Click **[Download CookStart.apk (Latest)](../../releases/latest/download/CookStart.apk)** (or **[Download CookStart.apk (`cook-start` Release)](../../releases/download/cook-start/CookStart.apk)**) above.
2. Or open **[Releases](../../releases)** on the right sidebar of your GitHub repository, open **`CookStart`**, and expand **Assets** at the bottom:
   - **`CookStart.apk`** (and `CookStart-v1.1.0.apk` / `CookStart-debug.apk`) — Android installer
   - **`CookStart-v1.1.0.aab`** — Android App Bundle
   - **`CookStart-all-files-v1.1.0.zip`** — Complete repository source & project files archive
   - **`README.md`**, **`CookStart.apk.sha256`**, and **`CookStart-SHA256SUMS.txt`** — Documentation & verification checksums
3. On your Android device, open the downloaded `CookStart.apk` file and enable **Install unknown apps** if prompted.
4. Once installed, you can also open the app straight to the download sheet via **`cookstart://download`**.

### Option 2: Download from GitHub Actions Artifacts
1. Open the **[Actions](../../actions/workflows/build-apk.yml)** tab in your GitHub repository.
2. Select the latest **Build & Publish CookStart Release** run (or click **Run workflow** to trigger a build manually).
3. Scroll down to **Artifacts** and download **`CookStart-Release-Files`**.

### Troubleshooting GitHub Download Issues (404 / Empty Releases)
If clicking the download link shows **404 Not Found** or **Releases** is empty:
1. Open **Settings → Actions → General → Workflow permissions** in your GitHub repository.
2. Select **Read and write permissions** and click **Save**.
3. Open **[Actions → Build & Publish CookStart Release](../../actions/workflows/build-apk.yml)** and click **Run workflow**. Once finished, **`CookStart.apk`** will appear under **Releases → CookStart → Assets**.

### Option 3: Generate APK Directly in AI Studio
1. Open the **Settings** menu in AI Studio.
2. Select **Generate APK / AAB** to download the APK immediately, or **Push to GitHub** so GitHub Actions publishes **`CookStart.apk`** to **Releases → Assets** automatically.

---

## What's Included in v1.1.0
- **Natural Tones Material 3 Theme**: Warm, approachable UI designed for beginner cooks.
- **All-Recipe & Make Anything Search**: Searches built-in lessons, worldwide recipes via TheMealDB, and custom from-scratch recipes (such as homemade peanut butter, smoothies, sauces, and cookies).
- **Dietary Preference Filters**: Toggle **Vegan**, **Vegetarian**, **Gluten-Free**, **Low-Carb**, **Dairy-Free**, and **High-Protein** filters when searching.
- **Serving Size Scaler**: Automatically recalculates all ingredient quantities for any number of servings.
- **Guided Cooking Mode & Quick Tips**: Step-by-step timers, visual cues, and expandable beginner cooking tips.
- **Structured Shopping List**: Export scaled or missing ingredients organized by grocery aisle and check them off while shopping in-store.
- **In-App APK Download & Share**: Tap the Download icon in the app header to save `CookStart.apk` to your phone's Downloads folder, share the APK file, or open verified GitHub Release APK assets.
