package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ChannelConfigEntity
import com.example.data.local.CommentEntity
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.data.local.VideoEntity
import com.example.ui.components.LiveBadge
import com.example.ui.components.VideoFeedCard
import com.example.ui.components.YoutubeStylePlayer
import com.example.ui.components.formatIndianCount
import com.example.ui.components.formatRelativeHindiTime
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.CinemaSurfaceElevated
import com.example.ui.theme.CinemaSurfaceHighlight
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.DeepCrimsonContainer
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun VideoPlayerScreen(
    video: VideoEntity?,
    relatedVideos: List<VideoEntity>,
    comments: List<CommentEntity>,
    isLiked: Boolean,
    downloadProgress: Int?,
    currentUser: UserEntity?,
    channelConfig: ChannelConfigEntity?,
    onBack: () -> Unit,
    onRecordView: (String) -> Unit,
    onToggleLike: (String) -> Unit,
    onToggleSubscribe: () -> Unit,
    onDownload: (String) -> Unit,
    onPostComment: (String, String, () -> Unit) -> Unit,
    onSelectVideo: (String) -> Unit,
    onRequireLogin: () -> Unit,
    onHashtagClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showDescription by rememberSaveable { mutableStateOf(false) }
    var commentDraft by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(video?.id) {
        video?.id?.let { onRecordView(it) }
    }

    if (video == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(ObsidianBlack),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = CrimsonRed)
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .statusBarsPadding()
    ) {
        // Top back bar + video player
        Box(modifier = Modifier.fillMaxWidth()) {
            YoutubeStylePlayer(
                videoUrl = video.videoUrl,
                localDownloadedPath = video.localDownloadPath,
                isLive = video.isLive,
                title = video.title
            )
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .padding(8.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(ObsidianBlack.copy(alpha = 0.55f))
                    .testTag("player_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "वापस जाएं",
                    tint = Color.White
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            item(key = "video_details") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    if (video.isLive) {
                        LiveBadge(text = "लाइव स्ट्रीमिंग")
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showDescription = !showDescription },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${formatIndianCount(video.viewsCount)} बार देखा गया • ${formatRelativeHindiTime(video.createdAt)} • ${video.category}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (showDescription) "कम दिखाएं" else "विवरण",
                                style = MaterialTheme.typography.labelLarge,
                                color = CrimsonGlow
                            )
                            Icon(
                                imageVector = if (showDescription) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                tint = CrimsonGlow
                            )
                        }
                    }

                    AnimatedVisibility(visible = showDescription) {
                        Surface(
                            color = CinemaSurfaceElevated,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = video.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                                if (video.hashtags.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        video.hashtags.split(" ", ",").filter { it.isNotBlank() }.forEach { tag ->
                                            val clean = if (tag.startsWith("#")) tag else "#$tag"
                                            Surface(
                                                color = DeepCrimsonContainer,
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.clickable { onHashtagClick(clean) }
                                            ) {
                                                Text(
                                                    text = clean,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = CrimsonGlow,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Channel Row + Subscribe Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(CrimsonRed),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = channelConfig?.channelName ?: video.uploaderName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Filled.Verified,
                                        contentDescription = null,
                                        tint = GoldAmber,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = "${formatIndianCount(channelConfig?.subscriberCount ?: 0L)} सब्सक्राइबर्स",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }

                        val isSubscribed = currentUser?.isSubscribed == true
                        Button(
                            onClick = {
                                if (currentUser == null) onRequireLogin() else onToggleSubscribe()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSubscribed) CinemaSurfaceHighlight else CrimsonRed,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier.testTag("player_subscribe_button")
                        ) {
                            if (isSubscribed) {
                                Icon(
                                    imageVector = Icons.Filled.NotificationsActive,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("सब्सक्राइब्ड", style = MaterialTheme.typography.labelLarge)
                            } else {
                                Text("सब्सक्राइब करें", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Action Pills: Like, Download (with Owner Permission), Share
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Like button
                        Surface(
                            color = if (isLiked) DeepCrimsonContainer else CinemaSurfaceElevated,
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(1.dp, if (isLiked) CrimsonRed else DividerSubtle),
                            modifier = Modifier
                                .clip(RoundedCornerShape(22.dp))
                                .clickable {
                                    if (currentUser == null) onRequireLogin() else onToggleLike(video.id)
                                }
                                .testTag("player_like_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isLiked) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                                    contentDescription = "लाइक",
                                    tint = if (isLiked) CrimsonGlow else TextPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${formatIndianCount(video.likesCount)} पसंद",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isLiked) CrimsonGlow else TextPrimary
                                )
                            }
                        }

                        // Download button (subject to owner permission!)
                        val dlContainerColor = when {
                            video.isDownloaded -> EmeraldLive.copy(alpha = 0.16f)
                            !video.allowDownload -> CinemaSurface
                            else -> CinemaSurfaceElevated
                        }
                        Surface(
                            color = dlContainerColor,
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(
                                1.dp,
                                if (video.isDownloaded) EmeraldLive else DividerSubtle
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(22.dp))
                                .clickable(enabled = downloadProgress == null) {
                                    onDownload(video.id)
                                }
                                .testTag("player_download_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val icon = when {
                                    video.isDownloaded -> Icons.Filled.DownloadDone
                                    !video.allowDownload -> Icons.Filled.Lock
                                    else -> Icons.Filled.Download
                                }
                                val label = when {
                                    downloadProgress != null -> "डाउनलोड $downloadProgress%"
                                    video.isDownloaded -> "ऑफ़लाइन उपलब्ध"
                                    !video.allowDownload -> "डाउनलोड बंद"
                                    else -> "डाउनलोड करें"
                                }
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = if (video.isDownloaded) EmeraldLive else TextPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (video.isDownloaded) EmeraldLive else TextPrimary
                                )
                            }
                        }

                        // Share button
                        Surface(
                            color = CinemaSurfaceElevated,
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(1.dp, DividerSubtle),
                            modifier = Modifier
                                .clip(RoundedCornerShape(22.dp))
                                .clickable {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "Sanjeev Video TV पर देखें: ${video.title}\n${video.hashtags}"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "वीडियो शेयर करें"))
                                }
                                .testTag("player_share_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Share,
                                    contentDescription = "शेयर करें",
                                    tint = TextPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("शेयर करें", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                            }
                        }
                    }
                }
                HorizontalDivider(color = DividerSubtle)
            }

            // Comments Section
            item(key = "comments_header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "कमेंट्स (${comments.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (currentUser == null) {
                        OutlinedButton(
                            onClick = onRequireLogin,
                            border = BorderStroke(1.dp, CrimsonRed),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("कमेंट करने के लिए लॉगिन करें", color = CrimsonGlow)
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = commentDraft,
                                onValueChange = { commentDraft = it },
                                placeholder = {
                                    Text("अपना कमेंट लिखें...", color = TextSecondary)
                                },
                                maxLines = 3,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CrimsonRed,
                                    unfocusedBorderColor = DividerSubtle,
                                    focusedContainerColor = CinemaSurfaceElevated,
                                    unfocusedContainerColor = CinemaSurfaceElevated,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("comment_input_field")
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = {
                                    onPostComment(video.id, commentDraft) {
                                        commentDraft = ""
                                    }
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(CrimsonRed)
                                    .testTag("comment_send_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "कमेंट भेजें",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }

            if (comments.isEmpty()) {
                item(key = "no_comments") {
                    Text(
                        text = "अभी तक कोई कमेंट नहीं है — पहला कमेंट लिखें!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            } else {
                items(comments.take(15), key = { it.id }) { comment ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (comment.userRole == UserRole.ADMIN) CrimsonRed else CinemaSurfaceHighlight
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = comment.userName.take(1).uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = comment.userName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimary
                                )
                                if (comment.userRole == UserRole.ADMIN) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        color = DeepCrimsonContainer,
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = "चैनल मालिक",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = GoldAmber,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = formatRelativeHindiTime(comment.createdAt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = comment.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            item(key = "related_header") {
                HorizontalDivider(color = DividerSubtle, modifier = Modifier.padding(vertical = 12.dp))
                Text(
                    text = "आगे देखें",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            items(relatedVideos.filter { it.id != video.id }, key = { "rel_${it.id}" }) { rel ->
                VideoFeedCard(
                    video = rel,
                    onClick = { onSelectVideo(rel.id) },
                    onHashtagClick = onHashtagClick
                )
            }
        }
    }
}
