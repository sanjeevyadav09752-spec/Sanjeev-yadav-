package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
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
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LiveScreen(
    channelConfig: ChannelConfigEntity?,
    liveVideos: List<VideoEntity>,
    liveComments: List<CommentEntity>,
    currentUser: UserEntity?,
    onToggleSubscribe: () -> Unit,
    onPostLiveComment: (String, () -> Unit) -> Unit,
    onVideoClick: (String) -> Unit,
    onRequireLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var chatDraft by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CinemaSurface)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.LiveTv,
                    contentDescription = null,
                    tint = CrimsonRed,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "लाइव टीवी स्ट्रीमिंग",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }
            if (channelConfig?.isLiveActive == true) {
                LiveBadge(text = "सीधा प्रसारण")
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            if (channelConfig?.isLiveActive == true) {
                item(key = "live_player") {
                    YoutubeStylePlayer(
                        videoUrl = channelConfig.liveStreamUrl,
                        localDownloadedPath = null,
                        isLive = true,
                        title = channelConfig.liveTitle
                    )
                }
                item(key = "live_info") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            LiveBadge(text = "लाइव प्रसारण जारी")
                            Text(
                                text = "${formatIndianCount(channelConfig.subscriberCount)} सब्सक्राइबर्स",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = channelConfig.liveTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = channelConfig.liveDescription,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = channelConfig.channelName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = null,
                                    tint = GoldAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            val subscribed = currentUser?.isSubscribed == true
                            Button(
                                onClick = {
                                    if (currentUser == null) onRequireLogin() else onToggleSubscribe()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (subscribed) CinemaSurfaceHighlight else CrimsonRed
                                ),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                if (subscribed) {
                                    Icon(Icons.Filled.NotificationsActive, null, Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                Text(if (subscribed) "सब्सक्राइब्ड" else "सब्सक्राइब करें")
                            }
                        }
                    }
                    HorizontalDivider(color = DividerSubtle)
                }

                // Live Chat
                item(key = "live_chat_input") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "लाइव चैट (${liveComments.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        if (currentUser == null) {
                            OutlinedButton(
                                onClick = onRequireLogin,
                                border = BorderStroke(1.dp, CrimsonRed),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("लाइव चैट में जुड़ने के लिए लॉगिन करें", color = CrimsonGlow)
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = chatDraft,
                                    onValueChange = { chatDraft = it },
                                    placeholder = { Text("लाइव संदेश लिखें...", color = TextSecondary) },
                                    singleLine = true,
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
                                        .testTag("live_chat_input")
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(
                                    onClick = {
                                        onPostLiveComment(chatDraft) { chatDraft = "" }
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(CrimsonRed)
                                        .testTag("live_chat_send")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = "संदेश भेजें",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                items(liveComments.take(12), key = { "lc_${it.id}" }) { c ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = if (c.userRole == UserRole.ADMIN) DeepCrimsonContainer else CinemaSurfaceElevated,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${c.userName}: ",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (c.userRole == UserRole.ADMIN) GoldAmber else CrimsonGlow
                                )
                                Text(
                                    text = c.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = formatRelativeHindiTime(c.createdAt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            } else {
                item(key = "offline_live_banner") {
                    Surface(
                        color = CinemaSurfaceElevated,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Image(
                                painter = painterResource(id = R.drawable.img_channel_banner_1797243000067),
                                contentDescription = "स्टूडियो ऑफ़लाइन",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                            )
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "अभी कोई लाइव प्रसारण चालू नहीं है",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "चैनल मालिक एडमिन डैशबोर्ड से कभी भी नया लाइव टीवी शुरू कर सकते हैं।",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            if (liveVideos.isNotEmpty()) {
                item(key = "live_list_title") {
                    Text(
                        text = "लाइव एवं विशेष प्रसारण",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
                items(liveVideos, key = { "lv_${it.id}" }) { vid ->
                    VideoFeedCard(
                        video = vid,
                        onClick = { onVideoClick(vid.id) },
                        onHashtagClick = {}
                    )
                }
            }
        }
    }
}
