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
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.Locale
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GitHubAssetDto(
  @param:Json(name = "name") val name: String,
  @param:Json(name = "browser_download_url") val browserDownloadUrl: String,
  @param:Json(name = "size") val size: Long = 0L
)

@JsonClass(generateAdapter = true)
data class GitHubReleaseDto(
  @param:Json(name = "tag_name") val tagName: String,
  @param:Json(name = "name") val name: String? = null,
  @param:Json(name = "html_url") val htmlUrl: String,
  @param:Json(name = "draft") val draft: Boolean = false,
  @param:Json(name = "prerelease") val prerelease: Boolean = false,
  @param:Json(name = "assets") val assets: List<GitHubAssetDto> = emptyList()
)

sealed class GitHubReleaseLookupState {
  data object Idle : GitHubReleaseLookupState()
  data object Loading : GitHubReleaseLookupState()
  data class Found(
    val releaseTitle: String,
    val tagName: String,
    val releaseHtmlUrl: String,
    val apkAssetName: String,
    val apkDownloadUrl: String,
    val apkSizeBytes: Long,
    val totalAssetsCount: Int
  ) : GitHubReleaseLookupState()
  data class NeedsAction(val message: String) : GitHubReleaseLookupState()
}

object ApkDownloadHelper {

  const val APP_DOWNLOAD_DEEP_LINK = "cookstart://download"
  const val APP_OPEN_DEEP_LINK = "cookstart://open"

  private const val PREFS_NAME = "cookstart_download_prefs"
  private const val KEY_GITHUB_REPO = "github_repo_slug"

  private val okHttpClient: OkHttpClient by lazy {
    OkHttpClient.Builder()
      .connectTimeout(6, TimeUnit.SECONDS)
      .readTimeout(8, TimeUnit.SECONDS)
      .build()
  }

  private val moshi: Moshi by lazy {
    Moshi.Builder()
      .addLast(KotlinJsonAdapterFactory())
      .build()
  }

  private val releaseListAdapter by lazy {
    val listType = Types.newParameterizedType(List::class.java, GitHubReleaseDto::class.java)
    moshi.adapter<List<GitHubReleaseDto>>(listType)
  }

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
    var trimmed = raw.trim()
    if (trimmed.isBlank()) return null

    val lower = trimmed.lowercase(Locale.US)
    trimmed = when {
      lower.startsWith("https://") -> trimmed.substring(8)
      lower.startsWith("http://") -> trimmed.substring(7)
      else -> trimmed
    }

    if (trimmed.lowercase(Locale.US).startsWith("www.")) {
      trimmed = trimmed.substring(4)
    }
    if (trimmed.lowercase(Locale.US).startsWith("github.com/")) {
      trimmed = trimmed.substring(11)
    }

    trimmed = trimmed.trim('/')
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

  fun buildGitHubCookStartTagApkUrl(repoSlug: String): String {
    return "https://github.com/$repoSlug/releases/download/cook-start/CookStart.apk"
  }

  fun buildGitHubReleasesPageUrl(repoSlug: String): String {
    return "https://github.com/$repoSlug/releases"
  }

  fun buildGitHubCookStartTagUrl(repoSlug: String): String {
    return "https://github.com/$repoSlug/releases/tag/cook-start"
  }

  fun buildGitHubActionsUrl(repoSlug: String): String {
    return "https://github.com/$repoSlug/actions"
  }

  fun resolveBestApkRelease(releases: List<GitHubReleaseDto>): GitHubReleaseLookupState {
    val published = releases.filter { !it.draft }
    if (published.isEmpty()) {
      return GitHubReleaseLookupState.NeedsAction(
        "No GitHub Releases published yet. Open Actions in your repo and run 'Build & Publish CookStart Release' (with Read & write workflow permissions)."
      )
    }

    val prioritizedReleases = published.sortedByDescending { rel ->
      val normalizedTitle = rel.name.orEmpty().lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "")
      val hasApk = rel.assets.any { it.name.endsWith(".apk", ignoreCase = true) }
      (if (hasApk) 100 else 0) +
        (if (normalizedTitle.contains("cookstart")) 20 else 0) +
        (if (rel.tagName.equals("cook-start", ignoreCase = true)) 10 else 0)
    }

    for (release in prioritizedReleases) {
      val apkAsset = pickPreferredApkAsset(release.assets)
      if (apkAsset != null) {
        return GitHubReleaseLookupState.Found(
          releaseTitle = release.name?.takeIf { it.isNotBlank() } ?: release.tagName,
          tagName = release.tagName,
          releaseHtmlUrl = release.htmlUrl,
          apkAssetName = apkAsset.name,
          apkDownloadUrl = apkAsset.browserDownloadUrl,
          apkSizeBytes = apkAsset.size,
          totalAssetsCount = release.assets.size
        )
      }
    }

    val latest = published.first()
    val label = latest.name?.takeIf { it.isNotBlank() } ?: latest.tagName
    return GitHubReleaseLookupState.NeedsAction(
      "Release '$label' exists on GitHub, but has no .apk asset attached yet. Re-run the GitHub Actions workflow with Read & write permissions."
    )
  }

  internal fun pickPreferredApkAsset(assets: List<GitHubAssetDto>): GitHubAssetDto? {
    val apks = assets.filter { it.name.endsWith(".apk", ignoreCase = true) }
    if (apks.isEmpty()) return null
    return apks.firstOrNull { it.name.equals("CookStart.apk", ignoreCase = true) }
      ?: apks.firstOrNull { it.name.equals("CookStart-release.apk", ignoreCase = true) }
      ?: apks.firstOrNull {
        it.name.startsWith("CookStart-v", ignoreCase = true) && !it.name.contains("debug", ignoreCase = true)
      }
      ?: apks.firstOrNull { it.name.equals("CookStart-debug.apk", ignoreCase = true) }
      ?: apks.first()
  }

  suspend fun fetchGitHubApkRelease(repoSlug: String): GitHubReleaseLookupState = withContext(Dispatchers.IO) {
    val apiUrl = "https://api.github.com/repos/$repoSlug/releases?per_page=10"
    val request = Request.Builder()
      .url(apiUrl)
      .header("Accept", "application/vnd.github+json")
      .header("User-Agent", "CookStart-Android")
      .build()

    runCatching {
      okHttpClient.newCall(request).execute().use { response ->
        when (response.code) {
          200 -> {
            val body = response.body?.string().orEmpty()
            val releases = parseReleasesJson(body)
            resolveBestApkRelease(releases)
          }
          404 -> GitHubReleaseLookupState.NeedsAction(
            "Repository '$repoSlug' was not found or is private. Check the owner/repo name or download directly to your phone."
          )
          403 -> GitHubReleaseLookupState.NeedsAction(
            "GitHub API rate limit reached. Tap All Releases below to open GitHub directly in your browser."
          )
          else -> GitHubReleaseLookupState.NeedsAction(
            "Could not check GitHub Releases (HTTP ${response.code}). Open All Releases in your browser."
          )
        }
      }
    }.getOrElse { err ->
      GitHubReleaseLookupState.NeedsAction(
        err.localizedMessage ?: "Network unavailable while checking GitHub Releases."
      )
    }
  }

  internal fun parseReleasesJson(json: String): List<GitHubReleaseDto> {
    if (json.isBlank()) return emptyList()
    return releaseListAdapter.fromJson(json).orEmpty()
  }

  fun formatSizeMb(bytes: Long): String {
    if (bytes <= 0L) return ""
    val mb = bytes.toDouble() / (1024.0 * 1024.0)
    return String.format(Locale.US, "%.1f MB", mb)
  }

  fun buildShareDownloadMessage(repoSlug: String?, resolvedApkUrl: String? = null): String {
    val cleanSlug = repoSlug?.let { normalizeGitHubRepoInput(it) }
    return if (cleanSlug != null) {
      val directApk = resolvedApkUrl ?: buildGitHubCookStartTagApkUrl(cleanSlug)
      val releasesPage = buildGitHubReleasesPageUrl(cleanSlug)
      "Download CookStart for Android:\n" +
        "Direct APK: $directApk\n" +
        "GitHub Releases: $releasesPage\n" +
        "Open in CookStart App: $APP_DOWNLOAD_DEEP_LINK"
    } else {
      "Open CookStart for Android APK download:\n$APP_DOWNLOAD_DEEP_LINK"
    }
  }

  fun createShareDownloadLinkIntent(repoSlug: String?, resolvedApkUrl: String? = null): Intent {
    return Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_SUBJECT, "Download CookStart Android App (APK)")
      putExtra(Intent.EXTRA_TEXT, buildShareDownloadMessage(repoSlug, resolvedApkUrl))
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
