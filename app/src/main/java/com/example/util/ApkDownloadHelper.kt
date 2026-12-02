package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.core.content.edit
import androidx.core.net.toUri
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object ApkDownloadHelper {

  const val APP_DOWNLOAD_DEEP_LINK = "cookstart://download"
  const val APP_OPEN_DEEP_LINK = "cookstart://open"

  private const val PREFS_NAME = "cookstart_download_prefs"
  private const val KEY_GITHUB_REPO = "github_repo_slug"

  val apkFileName: String
    get() = "CookStart-v${BuildConfig.VERSION_NAME}.apk"

  fun getSavedGitHubRepo(context: Context): String {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return prefs.getString(KEY_GITHUB_REPO, "").orEmpty()
  }

  fun saveGitHubRepo(context: Context, repoInput: String) {
    val normalized = normalizeGitHubRepoInput(repoInput) ?: repoInput.trim()
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
      putString(KEY_GITHUB_REPO, normalized)
    }
  }

  fun normalizeGitHubRepoInput(raw: String): String? {
    val trimmed = raw.trim()
      .removePrefix("https://")
      .removePrefix("http://")
      .removePrefix("www.")
      .removePrefix("github.com/")
      .trim('/')

    if (trimmed.isBlank()) return null
    val parts = trimmed.split('/').filter { it.isNotBlank() }
    if (parts.size < 2) return null

    val owner = parts[0].trim()
    val repo = parts[1].trim().removeSuffix(".git")
    val validSlugRegex = Regex("^[A-Za-z0-9_.-]+$")
    if (!validSlugRegex.matches(owner) || !validSlugRegex.matches(repo)) {
      return null
    }
    return "$owner/$repo"
  }

  fun buildGitHubReleaseApkUrl(repoSlug: String): String {
    return "https://github.com/$repoSlug/releases/latest/download/CookStart.apk"
  }

  fun buildGitHubReleasesPageUrl(repoSlug: String): String {
    return "https://github.com/$repoSlug/releases/latest"
  }

  fun buildGitHubCookStartTagUrl(repoSlug: String): String {
    return "https://github.com/$repoSlug/releases/tag/cook-start"
  }

  fun buildShareDownloadMessage(repoSlug: String?): String {
    val cleanSlug = repoSlug?.let { normalizeGitHubRepoInput(it) }
    return if (cleanSlug != null) {
      val directApk = buildGitHubReleaseApkUrl(cleanSlug)
      val releasePage = buildGitHubCookStartTagUrl(cleanSlug)
      "Download CookStart for Android:\n" +
        "Direct APK: $directApk\n" +
        "GitHub Release (CookStart): $releasePage\n" +
        "Open in CookStart App: $APP_DOWNLOAD_DEEP_LINK"
    } else {
      "Open CookStart for Android APK download:\n$APP_DOWNLOAD_DEEP_LINK"
    }
  }

  fun createShareDownloadLinkIntent(repoSlug: String?): Intent {
    return Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_SUBJECT, "Download CookStart Android App (APK)")
      putExtra(Intent.EXTRA_TEXT, buildShareDownloadMessage(repoSlug))
    }
  }

  fun isAppDownloadIntent(intent: Intent?): Boolean {
    val data = intent?.data ?: return false
    if (intent.action != Intent.ACTION_VIEW) return false
    if (!data.scheme.equals("cookstart", ignoreCase = true)) return false
    return data.host.equals("download", ignoreCase = true) ||
      data.host.equals("open", ignoreCase = true)
  }

  suspend fun saveApkToDownloads(context: Context): Result<String> = withContext(Dispatchers.IO) {
    runCatching {
      val sourceApk = File(context.applicationInfo.sourceDir)
      require(sourceApk.exists() && sourceApk.length() > 0L) {
        "Installed APK file could not be located on this device."
      }

      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
          put(MediaStore.Downloads.DISPLAY_NAME, apkFileName)
          put(MediaStore.Downloads.MIME_TYPE, "application/vnd.android.package-archive")
          put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
          put(MediaStore.Downloads.IS_PENDING, 1)
        }

        val itemUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
          ?: error("Unable to create file in Downloads folder.")

        try {
          resolver.openOutputStream(itemUri)?.use { output ->
            sourceApk.inputStream().use { input ->
              input.copyTo(output)
            }
          } ?: error("Unable to open Downloads output stream.")

          val publishValues = ContentValues().apply {
            put(MediaStore.Downloads.IS_PENDING, 0)
          }
          resolver.update(itemUri, publishValues, null, null)
        } catch (e: Exception) {
          resolver.delete(itemUri, null, null)
          throw e
        }

        "Saved $apkFileName to your Downloads folder."
      } else {
        exportApkToCacheFile(context, sourceApk)
        "Prepared $apkFileName for sharing."
      }
    }
  }

  suspend fun createShareApkIntent(context: Context): Result<Intent> = withContext(Dispatchers.IO) {
    runCatching {
      val sourceApk = File(context.applicationInfo.sourceDir)
      require(sourceApk.exists() && sourceApk.length() > 0L) {
        "Installed APK file could not be located on this device."
      }
      val exportedFile = exportApkToCacheFile(context, sourceApk)
      val contentUri = FileProvider.getUriForFile(
        context,
        "${BuildConfig.APPLICATION_ID}.fileprovider",
        exportedFile
      )
      Intent(Intent.ACTION_SEND).apply {
        type = "application/vnd.android.package-archive"
        putExtra(Intent.EXTRA_STREAM, contentUri)
        putExtra(Intent.EXTRA_SUBJECT, "CookStart Android App ($apkFileName)")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
    }
  }

  private fun exportApkToCacheFile(context: Context, sourceApk: File): File {
    val exportDir = File(context.cacheDir, "apk_exports").apply { mkdirs() }
    val targetFile = File(exportDir, apkFileName)
    sourceApk.inputStream().use { input ->
      targetFile.outputStream().use { output ->
        input.copyTo(output)
      }
    }
    return targetFile
  }

  fun openBrowserUrl(context: Context, url: String): Boolean {
    return runCatching {
      val intent = Intent(Intent.ACTION_VIEW, url.toUri()).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
    }.isSuccess
  }

  fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
  }
}
