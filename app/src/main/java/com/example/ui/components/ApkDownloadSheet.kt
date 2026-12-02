package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.ui.theme.HerbSecondary
import com.example.util.ApkDownloadHelper
import com.example.util.GitHubReleaseLookupState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun DownloadApkIconButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
  contentColor: Color = MaterialTheme.colorScheme.primary,
  testTag: String = "download_apk_icon_btn"
) {
  Surface(
    onClick = onClick,
    shape = CircleShape,
    color = containerColor,
    tonalElevation = 4.dp,
    shadowElevation = 3.dp,
    modifier = modifier
      .minimumInteractiveComponentSize()
      .size(48.dp)
      .testTag(testTag)
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(
        imageVector = Icons.Default.Download,
        contentDescription = "Download CookStart APK",
        tint = contentColor,
        modifier = Modifier.size(22.dp)
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApkDownloadBottomSheet(
  onDismiss: () -> Unit
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var isExporting by remember { mutableStateOf(false) }
  var statusMessage by remember { mutableStateOf<String?>(null) }
  var isErrorStatus by remember { mutableStateOf(false) }
  var repoInput by remember { mutableStateOf(ApkDownloadHelper.getSavedGitHubRepo(context)) }
  var refreshTrigger by remember { mutableIntStateOf(0) }
  var releaseLookupState by remember { mutableStateOf<GitHubReleaseLookupState>(GitHubReleaseLookupState.Idle) }

  val normalizedRepo = remember(repoInput) { ApkDownloadHelper.normalizeGitHubRepoInput(repoInput) }

  LaunchedEffect(normalizedRepo, refreshTrigger) {
    if (normalizedRepo == null) {
      releaseLookupState = GitHubReleaseLookupState.Idle
    } else {
      releaseLookupState = GitHubReleaseLookupState.Loading
      delay(350)
      releaseLookupState = ApkDownloadHelper.fetchGitHubApkRelease(normalizedRepo)
    }
  }

  val resolvedRelease = releaseLookupState as? GitHubReleaseLookupState.Found
  val activeApkUrl = resolvedRelease?.apkDownloadUrl
    ?: normalizedRepo?.let { ApkDownloadHelper.buildGitHubCookStartTagApkUrl(it) }
  val activeReleasePageUrl = resolvedRelease?.releaseHtmlUrl
    ?: normalizedRepo?.let { ApkDownloadHelper.buildGitHubReleasesPageUrl(it) }
  val allReleasesUrl = normalizedRepo?.let { ApkDownloadHelper.buildGitHubReleasesPageUrl(it) }
  val actionsUrl = normalizedRepo?.let { ApkDownloadHelper.buildGitHubActionsUrl(it) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 24.dp)
        .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      // App Header
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_app_icon),
          contentDescription = "CookStart App Icon",
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .size(52.dp)
            .clip(RoundedCornerShape(14.dp))
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Download CookStart APK",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "Version ${BuildConfig.VERSION_NAME} • Android Installer (${ApkDownloadHelper.apkFileName})",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      if (statusMessage != null) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (isErrorStatus) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Icon(
              imageVector = Icons.Default.CheckCircle,
              contentDescription = null,
              tint = if (isErrorStatus) MaterialTheme.colorScheme.error else HerbSecondary,
              modifier = Modifier.size(18.dp)
            )
            Text(
              text = statusMessage.orEmpty(),
              fontSize = 13.sp,
              fontWeight = FontWeight.SemiBold,
              color = if (isErrorStatus) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
            )
          }
        }
      }

      // Direct Device APK Download / Save
      Button(
        onClick = {
          if (!isExporting) {
            scope.launch {
              isExporting = true
              statusMessage = null
              val result = ApkDownloadHelper.saveApkToDownloads(context)
              result.onSuccess { msg ->
                isErrorStatus = false
                statusMessage = msg
              }.onFailure { err ->
                isErrorStatus = true
                statusMessage = err.localizedMessage ?: "Could not save APK to Downloads."
              }
              isExporting = false
            }
          }
        },
        enabled = !isExporting,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("save_apk_downloads_btn")
      ) {
        if (isExporting) {
          CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            strokeWidth = 2.dp,
            color = MaterialTheme.colorScheme.onPrimary
          )
        } else {
          Icon(
            imageVector = Icons.Default.Download,
            contentDescription = null,
            modifier = Modifier.size(20.dp)
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = if (isExporting) "Saving APK..." else "Download APK to Phone",
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp
        )
      }

      // Share APK File & Share Download Link Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        OutlinedButton(
          onClick = {
            if (!isExporting) {
              scope.launch {
                isExporting = true
                val shareResult = ApkDownloadHelper.createShareApkIntent(context)
                shareResult.onSuccess { intent ->
                  context.startActivity(Intent.createChooser(intent, "Share CookStart APK"))
                }.onFailure { err ->
                  isErrorStatus = true
                  statusMessage = err.localizedMessage ?: "Could not prepare APK for sharing."
                }
                isExporting = false
              }
            }
          },
          enabled = !isExporting,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("share_apk_btn")
        ) {
          Icon(
            imageVector = Icons.Default.Share,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Share APK", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }

        OutlinedButton(
          onClick = {
            val linkIntent = ApkDownloadHelper.createShareDownloadLinkIntent(normalizedRepo, activeApkUrl)
            context.startActivity(Intent.createChooser(linkIntent, "Share CookStart Download Link"))
          },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("share_download_link_btn")
        ) {
          Icon(
            imageVector = Icons.Default.Link,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Share Link", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }
      }

      // Clickable App Link Card (cookstart://download)
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Text(
            text = "Open CookStart App for Download",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .clickable {
                  ApkDownloadHelper.openBrowserUrl(context, ApkDownloadHelper.APP_DOWNLOAD_DEEP_LINK)
                }
                .testTag("open_cookstart_app_link")
            ) {
              Icon(
                imageVector = Icons.Default.Link,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = ApkDownloadHelper.APP_DOWNLOAD_DEEP_LINK,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textDecoration = TextDecoration.Underline,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
            IconButton(
              onClick = {
                ApkDownloadHelper.copyToClipboard(
                  context,
                  "Open CookStart Download Link",
                  ApkDownloadHelper.APP_DOWNLOAD_DEEP_LINK
                )
                isErrorStatus = false
                statusMessage = "Copied app link: ${ApkDownloadHelper.APP_DOWNLOAD_DEEP_LINK}"
              },
              modifier = Modifier
                .size(48.dp)
                .testTag("copy_app_deep_link_btn")
            ) {
              Icon(
                imageVector = Icons.Default.ContentCopy,
                contentDescription = "Copy CookStart app download link",
                tint = MaterialTheme.colorScheme.primary
              )
            }
          }
        }
      }

      // GitHub Release Assets Card
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "GitHub Releases → CookStart Assets",
              fontSize = 14.sp,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.onSurface
            )
            if (normalizedRepo != null) {
              IconButton(
                onClick = { refreshTrigger++ },
                modifier = Modifier
                  .size(40.dp)
                  .testTag("refresh_github_release_btn")
              ) {
                Icon(
                  imageVector = Icons.Default.Refresh,
                  contentDescription = "Refresh GitHub Releases",
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp)
                )
              }
            }
          }

          Text(
            text = "Enter your GitHub repository (owner/repo or URL) to verify and open the live APK release asset.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )

          OutlinedTextField(
            value = repoInput,
            onValueChange = {
              repoInput = it
              ApkDownloadHelper.saveGitHubRepo(context, it)
            },
            label = { Text("GitHub repository (e.g. username/CookStart)") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedContainerColor = MaterialTheme.colorScheme.surface,
              unfocusedContainerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("github_repo_input")
          )

          // Live GitHub Releases API verification status
          when (val state = releaseLookupState) {
            is GitHubReleaseLookupState.Loading -> {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                Text(
                  text = "Checking GitHub Releases for APK assets...",
                  fontSize = 12.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
            is GitHubReleaseLookupState.Found -> {
              val sizeText = ApkDownloadHelper.formatSizeMb(state.apkSizeBytes)
              val details = if (sizeText.isNotBlank()) {
                "${state.releaseTitle} (${state.tagName}) • ${state.apkAssetName} ($sizeText)"
              } else {
                "${state.releaseTitle} (${state.tagName}) • ${state.apkAssetName}"
              }
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
              ) {
                Row(
                  modifier = Modifier.padding(10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = HerbSecondary,
                    modifier = Modifier.size(16.dp)
                  )
                  Text(
                    text = "Verified ready: $details",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                  )
                }
              }
            }
            is GitHubReleaseLookupState.NeedsAction -> {
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
              ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                  ) {
                    Icon(
                      imageVector = Icons.Default.Info,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.tertiary,
                      modifier = Modifier.size(16.dp)
                    )
                    Text(
                      text = state.message,
                      fontSize = 12.sp,
                      color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                  }
                  if (actionsUrl != null) {
                    TextButton(
                      onClick = { ApkDownloadHelper.openBrowserUrl(context, actionsUrl) },
                      modifier = Modifier.testTag("open_github_actions_btn")
                    ) {
                      Text("Open GitHub Actions", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                  }
                }
              }
            }
            GitHubReleaseLookupState.Idle -> Unit
          }

          if (activeApkUrl != null && activeReleasePageUrl != null && allReleasesUrl != null) {
            // Visible clickable URL link to download the verified APK
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.surface,
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  if (!ApkDownloadHelper.openBrowserUrl(context, activeApkUrl)) {
                    isErrorStatus = true
                    statusMessage = "No browser app found to open GitHub download."
                  }
                }
                .testTag("github_clickable_apk_url")
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(16.dp)
                )
                Text(
                  text = activeApkUrl,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.primary,
                  textDecoration = TextDecoration.Underline,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f)
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Button(
                onClick = {
                  val target = if (resolvedRelease != null) activeApkUrl else allReleasesUrl
                  if (!ApkDownloadHelper.openBrowserUrl(context, target)) {
                    isErrorStatus = true
                    statusMessage = "No browser app found to open GitHub download."
                  }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("github_direct_apk_btn")
              ) {
                Icon(
                  imageVector = Icons.Default.Download,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = resolvedRelease?.apkAssetName ?: "Get APK",
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }

              OutlinedButton(
                onClick = {
                  if (!ApkDownloadHelper.openBrowserUrl(context, allReleasesUrl)) {
                    isErrorStatus = true
                    statusMessage = "No browser app found to open GitHub Releases."
                  }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("github_releases_page_btn")
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("All Releases", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
              }

              IconButton(
                onClick = {
                  ApkDownloadHelper.copyToClipboard(context, "CookStart APK Link", activeApkUrl)
                  isErrorStatus = false
                  statusMessage = "Copied GitHub APK download link."
                },
                modifier = Modifier
                  .size(48.dp)
                  .testTag("copy_github_apk_link_btn")
              ) {
                Icon(
                  imageVector = Icons.Default.ContentCopy,
                  contentDescription = "Copy GitHub APK download link",
                  tint = MaterialTheme.colorScheme.primary
                )
              }
            }
          } else {
            Text(
              text = "Open GitHub to locate your CookStart repository or use 'Download APK to Phone' above.",
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
              text = "https://github.com/search?q=CookStart",
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.primary,
              textDecoration = TextDecoration.Underline,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable {
                  ApkDownloadHelper.openBrowserUrl(context, "https://github.com/search?q=CookStart")
                }
                .padding(vertical = 4.dp)
                .testTag("github_search_fallback_link")
            )
          }
        }
      }
    }
  }
}
