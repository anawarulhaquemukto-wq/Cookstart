# CookStart (v1.1.0)

[![Build & Publish Android APK](../../actions/workflows/build-apk.yml/badge.svg)](../../actions/workflows/build-apk.yml)

A beginner-friendly Android cooking guide built with Kotlin and Jetpack Compose using the **Natural Tones** Material 3 design.

---

## Download the APK (GitHub Releases → Assets)

This repository includes an automated GitHub Actions workflow (`.github/workflows/build-apk.yml`) that builds the latest signed debug APK (`CookStart-debug.apk`) and attaches it directly to **GitHub Releases → Assets** on every push or manual workflow run.

### Option 1: Download from GitHub Releases Assets
1. Open the **Releases** section on the right sidebar of this GitHub repository (or visit `https://github.com/<your-username>/<your-repo>/releases/latest`).
2. Under **CookStart Latest APK (v1.1.0)**, expand **Assets**.
3. Click **`CookStart-debug.apk`** to download the Android installer (plus `CookStart-debug.apk.sha256` to verify the checksum).
4. On your Android device, open the downloaded `CookStart-debug.apk` file and allow installation from unknown sources if prompted.

> **Direct Latest Asset URL format:**
> `https://github.com/<your-username>/<your-repo>/releases/latest/download/CookStart-debug.apk`

### Option 2: Download from GitHub Actions Artifacts
1. Open the **Actions** tab in your GitHub repository.
2. Select the latest **Build & Publish Android APK** run (or click **Run workflow** to trigger a fresh build anytime).
3. Scroll to **Artifacts** and download **`CookStart-APK`**.

### Option 3: Download Directly from AI Studio
1. Open the **Settings** menu in AI Studio.
2. Select **Generate APK / AAB** to build and download the APK directly, or use **Push to GitHub** to publish the project so GitHub generates the Release Assets automatically.

> **GitHub Setup Tip:** Ensure GitHub Actions has write permission in your repository (**Settings → Actions → General → Workflow permissions → Read and write permissions**) so the workflow can attach `CookStart-debug.apk` to Releases → Assets.

---

## What's Included in v1.1.0
- **Natural Tones Material 3 Theme**: Warm, approachable UI designed for beginner cooks.
- **All-Recipe & Make Anything Search**: Searches built-in lessons, worldwide recipes via TheMealDB, and custom from-scratch recipes (such as homemade peanut butter, smoothies, sauces, and cookies).
- **Dietary Preference Filters**: Toggle **Vegan**, **Vegetarian**, **Gluten-Free**, **Low-Carb**, **Dairy-Free**, and **High-Protein** filters when searching.
- **Serving Size Scaler**: Automatically recalculates all ingredient quantities for any number of servings.
- **Guided Cooking Mode & Quick Tips**: Step-by-step timers, visual cues, and expandable beginner cooking tips.
- **Structured Shopping List**: Export scaled or missing ingredients organized by grocery aisle and check them off while shopping in-store.
