# CookStart (v1.1.0)

A beginner-friendly Android cooking guide built with Kotlin and Jetpack Compose using the **Natural Tones** Material 3 design.

---

## Download CookStart APK (GitHub Releases → Assets)

> **[Download CookStart APK (Direct Link)](../../releases/latest/download/CookStart.apk)** • **[Open CookStart Release Assets](../../releases/tag/cook-start)** • **[All Releases](../../releases)**

This repository includes an automated GitHub Actions workflow (`.github/workflows/build-apk.yml`) that builds the Android installer and packages all project files under a GitHub Release named **`CookStart`** (tag `cook-start`).

### Option 1: One-Click Download Link or GitHub Releases → Assets
1. Click **[Download CookStart APK (Direct Link)](../../releases/latest/download/CookStart.apk)** above, or open the **Releases** section on the right sidebar of your GitHub repository.
2. Open the **`CookStart`** release.
3. Expand the **Assets** section at the bottom of the release to access all files:
   - **`CookStart.apk`** (and `CookStart-v1.1.0.apk` / `CookStart-debug.apk`) — Android installer
   - **`CookStart-v1.1.0.aab`** — Android App Bundle
   - **`CookStart-all-files-v1.1.0.zip`** — Complete repository source & project files archive
   - **`README.md`**, **`CookStart.apk.sha256`**, and **`CookStart-SHA256SUMS.txt`** — Documentation & verification checksums
4. On your Android device, open the downloaded `CookStart.apk` file and allow installation from unknown sources if prompted.
5. Once installed, you can also open the app directly to the download dialog using the app link **`cookstart://download`**.

> **Direct Latest Asset URL format:**
> `https://github.com/<your-username>/<your-repo>/releases/latest/download/CookStart.apk`

### Option 2: Download from GitHub Actions Artifacts
1. Open the **Actions** tab in your GitHub repository.
2. Select the latest **Build & Publish CookStart Release** workflow run (or click **Run workflow** to trigger a build manually).
3. Scroll down to **Artifacts** and download **`CookStart-Release-Files`**.

### Option 3: Generate APK Directly in AI Studio
1. Open the **Settings** menu in AI Studio.
2. Select **Generate APK / AAB** to download the APK immediately, or **Push to GitHub** so GitHub Actions publishes **`CookStart.apk`** to **Releases → Assets** automatically.

> **GitHub Permission Note:** In your GitHub repository, verify **Settings → Actions → General → Workflow permissions** is set to **Read and write permissions** so the workflow can create releases and attach `CookStart.apk` under **Assets**.

---

## What's Included in v1.1.0
- **Natural Tones Material 3 Theme**: Warm, approachable UI designed for beginner cooks.
- **All-Recipe & Make Anything Search**: Searches built-in lessons, worldwide recipes via TheMealDB, and custom from-scratch recipes (such as homemade peanut butter, smoothies, sauces, and cookies).
- **Dietary Preference Filters**: Toggle **Vegan**, **Vegetarian**, **Gluten-Free**, **Low-Carb**, **Dairy-Free**, and **High-Protein** filters when searching.
- **Serving Size Scaler**: Automatically recalculates all ingredient quantities for any number of servings.
- **Guided Cooking Mode & Quick Tips**: Step-by-step timers, visual cues, and expandable beginner cooking tips.
- **Structured Shopping List**: Export scaled or missing ingredients organized by grocery aisle and check them off while shopping in-store.
- **In-App APK Download & Share**: Tap the Download icon in the app header to save `CookStart.apk` to your phone's Downloads folder, share the APK file, or open your GitHub Releases Assets page.
