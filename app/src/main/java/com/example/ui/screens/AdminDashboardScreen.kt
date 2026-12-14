package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ChannelConfigEntity
import com.example.data.local.UploadHistoryEntity
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.data.local.VideoEntity
import com.example.ui.components.ThumbnailImage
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
fun AdminDashboardScreen(
    currentUser: UserEntity?,
    adminExists: Boolean,
    channelConfig: ChannelConfigEntity?,
    allVideos: List<VideoEntity>,
    uploadHistory: List<UploadHistoryEntity>,
    isBusy: Boolean,
    onUploadVideo: (
        videoUri: Uri,
        thumbnailUri: Uri?,
        title: String,
        description: String,
        category: String,
        hashtags: String,
        allowDownload: Boolean,
        isLive: Boolean,
        onComplete: () -> Unit
    ) -> Unit,
    onToggleDownloadPermission: (String, Boolean) -> Unit,
    onDeleteVideo: (String) -> Unit,
    onUpdateLiveStream: (Boolean, String, String, String) -> Unit,
    onOpenAdminSetup: () -> Unit,
    onOpenLogin: () -> Unit,
    onOpenVideo: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isAuthorizedAdmin = currentUser?.role == UserRole.ADMIN &&
        channelConfig?.ownerUserId == currentUser.id

    if (!isAuthorizedAdmin) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(ObsidianBlack)
                .statusBarsPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = DeepCrimsonContainer,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = GoldAmber,
                        modifier = Modifier.size(52.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "एडमिन डैशबोर्ड सुरक्षित है",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (!adminExists) {
                            "वीडियो अपलोड करने और चैनल नियंत्रित करने के लिए पहले चैनल मालिक (एडमिन) खाता सेटअप करें।"
                        } else {
                            "केवल अधिकृत ऐप मालिक/एडमिन ही वीडियो अपलोड कर सकते हैं। साधारण दर्शक केवल वीडियो देख, लाइक और कमेंट कर सकते हैं।"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    if (!adminExists) {
                        Button(
                            onClick = onOpenAdminSetup,
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_locked_setup_btn")
                        ) {
                            Text("एडमिन सेटअप करें")
                        }
                    } else {
                        Button(
                            onClick = onOpenLogin,
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_locked_login_btn")
                        ) {
                            Text("मालिक खाते से लॉगिन करें")
                        }
                    }
                }
            }
        }
        return
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0: अपलोड, 1: लाइव, 2: वीडियो प्रबंध
    var pickedVideoUri by remember { mutableStateOf<Uri?>(null) }
    var pickedThumbnailUri by remember { mutableStateOf<Uri?>(null) }
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("भक्ति") }
    var hashtags by rememberSaveable { mutableStateOf("#भक्ति #SanjeevVideoTV") }
    var allowDownload by rememberSaveable { mutableStateOf(true) }
    var markAsLive by rememberSaveable { mutableStateOf(false) }

    var liveActive by rememberSaveable(channelConfig?.isLiveActive) {
        mutableStateOf(channelConfig?.isLiveActive == true)
    }
    var liveTitle by rememberSaveable(channelConfig?.liveTitle) {
        mutableStateOf(channelConfig?.liveTitle.orEmpty())
    }
    var liveUrl by rememberSaveable(channelConfig?.liveStreamUrl) {
        mutableStateOf(channelConfig?.liveStreamUrl.orEmpty())
    }
    var liveDescription by rememberSaveable(channelConfig?.liveDescription) {
        mutableStateOf(channelConfig?.liveDescription.orEmpty())
    }

    var pendingDeleteVideo by remember { mutableStateOf<VideoEntity?>(null) }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pickedVideoUri = uri
    }

    val thumbnailPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pickedThumbnailUri = uri
    }

    val totalViews = remember(allVideos) { allVideos.sumOf { it.viewsCount } }
    val totalLikes = remember(allVideos) { allVideos.sumOf { it.likesCount } }
    val uploadCategories = listOf("भक्ति", "कथा", "संगीत", "समाचार", "शिक्षा", "मनोरंजन")

    if (pendingDeleteVideo != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteVideo = null },
            containerColor = CinemaSurfaceElevated,
            title = { Text("वीडियो हटाएं?", color = TextPrimary) },
            text = {
                Text(
                    "क्या आप \"${pendingDeleteVideo?.title}\" को हमेशा के लिए हटाना चाहते हैं?",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingDeleteVideo?.let { onDeleteVideo(it.id) }
                        pendingDeleteVideo = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
                ) {
                    Text("हटाएं")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteVideo = null }) {
                    Text("रद्द करें", color = TextPrimary)
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        // Admin Header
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
                    imageVector = Icons.Filled.AdminPanelSettings,
                    contentDescription = null,
                    tint = GoldAmber,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "एडमिन डैशबोर्ड",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "चैनल मालिक: ${currentUser.name}",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldAmber
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Stats Overview Banner
            item(key = "stats_banner") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_channel_banner_1797243000067),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(ObsidianBlack.copy(alpha = 0.65f), ObsidianBlack.copy(alpha = 0.9f))
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                            .align(Alignment.Center),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatTile("वीडियो", "${allVideos.size}")
                        StatTile("कुल व्यूज़", formatIndianCount(totalViews))
                        StatTile("कुल लाइक्स", formatIndianCount(totalLikes))
                        StatTile("सब्सक्राइबर्स", formatIndianCount(channelConfig?.subscriberCount ?: 0L))
                    }
                }
            }

            // Section Switcher Tabs
            item(key = "admin_tabs") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdminTabPill("अपलोड", selectedTab == 0, Modifier.weight(1f)) { selectedTab = 0 }
                    AdminTabPill("लाइव टीवी", selectedTab == 1, Modifier.weight(1f)) { selectedTab = 1 }
                    AdminTabPill("प्रबंधन (${allVideos.size})", selectedTab == 2, Modifier.weight(1f)) {
                        selectedTab = 2
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    item(key = "upload_form") {
                        Surface(
                            color = CinemaSurfaceElevated,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, DividerSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "नया वीडियो अपलोड करें",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            videoPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                            )
                                        },
                                        border = BorderStroke(
                                            1.dp,
                                            if (pickedVideoUri != null) EmeraldLive else CrimsonRed
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("admin_pick_video_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.VideoFile,
                                            contentDescription = null,
                                            tint = if (pickedVideoUri != null) EmeraldLive else CrimsonGlow,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (pickedVideoUri != null) "वीडियो चयनित ✓" else "वीडियो चुनें",
                                            color = TextPrimary,
                                            maxLines = 1
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            thumbnailPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        border = BorderStroke(
                                            1.dp,
                                            if (pickedThumbnailUri != null) EmeraldLive else DividerSubtle
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("admin_pick_thumb_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Image,
                                            contentDescription = null,
                                            tint = if (pickedThumbnailUri != null) EmeraldLive else GoldAmber,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (pickedThumbnailUri != null) "थंबनेल चयनित ✓" else "थंबनेल चुनें",
                                            color = TextPrimary,
                                            maxLines = 1
                                        )
                                    }
                                }

                                AdminField(
                                    value = title,
                                    onValueChange = { title = it },
                                    label = "वीडियो शीर्षक *",
                                    modifier = Modifier.testTag("admin_title_input")
                                )
                                AdminField(
                                    value = description,
                                    onValueChange = { description = it },
                                    label = "विवरण",
                                    singleLine = false,
                                    modifier = Modifier.testTag("admin_desc_input")
                                )

                                Text(
                                    text = "श्रेणी चुनें",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextSecondary
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    uploadCategories.forEach { cat ->
                                        val isSel = cat == category
                                        Surface(
                                            color = if (isSel) CrimsonRed else CinemaSurfaceHighlight,
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { category = cat }
                                        ) {
                                            Text(
                                                text = cat,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                }

                                AdminField(
                                    value = hashtags,
                                    onValueChange = { hashtags = it },
                                    label = "हैशटैग (जैसे #भक्ति #सत्संग)"
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "दर्शकों को डाउनलोड अनुमति दें",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "बंद रखने पर कोई भी उपयोगकर्ता वीडियो डाउनलोड नहीं कर पाएगा",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary
                                        )
                                    }
                                    Switch(
                                        checked = allowDownload,
                                        onCheckedChange = { allowDownload = it },
                                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = CrimsonRed)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "लाइव वीडियो के रूप में प्रकाशित करें",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = TextPrimary
                                    )
                                    Switch(
                                        checked = markAsLive,
                                        onCheckedChange = { markAsLive = it },
                                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = CrimsonRed)
                                    )
                                }

                                Button(
                                    onClick = {
                                        val vidUri = pickedVideoUri ?: return@Button
                                        onUploadVideo(
                                            vidUri,
                                            pickedThumbnailUri,
                                            title,
                                            description,
                                            category,
                                            hashtags,
                                            allowDownload,
                                            markAsLive
                                        ) {
                                            pickedVideoUri = null
                                            pickedThumbnailUri = null
                                            title = ""
                                            description = ""
                                        }
                                    },
                                    enabled = pickedVideoUri != null && title.isNotBlank() && !isBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("admin_upload_submit_button")
                                ) {
                                    Icon(Icons.Filled.CloudUpload, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        if (isBusy) "अपलोड हो रहा है..." else "वीडियो अपलोड करें",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                        }
                    }

                    // Upload Progress & History
                    item(key = "upload_history_header") {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.History, contentDescription = null, tint = GoldAmber)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "अपलोड प्रगति और इतिहास (${uploadHistory.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }
                    }

                    if (uploadHistory.isEmpty()) {
                        item(key = "no_uploads_yet") {
                            Text(
                                text = "अभी तक कोई वीडियो अपलोड इतिहास नहीं है।",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    } else {
                        items(uploadHistory, key = { it.id }) { item ->
                            Surface(
                                color = CinemaSurfaceElevated,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, DividerSubtle),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "${item.status} (${item.progressPercent}%)",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = when (item.status) {
                                                "पूर्ण" -> EmeraldLive
                                                "विफल" -> CrimsonGlow
                                                else -> GoldAmber
                                            }
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    LinearProgressIndicator(
                                        progress = { (item.progressPercent / 100f).coerceIn(0f, 1f) },
                                        color = if (item.status == "पूर्ण") EmeraldLive else CrimsonRed,
                                        trackColor = CinemaSurfaceHighlight,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "फ़ाइल आकार: ${item.fileSizeLabel} • ${formatRelativeHindiTime(item.createdAt)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    item(key = "live_control_panel") {
                        Surface(
                            color = CinemaSurfaceElevated,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, DividerSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.LiveTv, null, tint = CrimsonRed)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "लाइव प्रसारण स्थिति",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimary
                                        )
                                    }
                                    Switch(
                                        checked = liveActive,
                                        onCheckedChange = { liveActive = it },
                                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = CrimsonRed)
                                    )
                                }
                                AdminField(
                                    value = liveTitle,
                                    onValueChange = { liveTitle = it },
                                    label = "लाइव कार्यक्रम का शीर्षक"
                                )
                                AdminField(
                                    value = liveUrl,
                                    onValueChange = { liveUrl = it },
                                    label = "लाइव स्ट्रीम URL (HLS .m3u8 या MP4)"
                                )
                                AdminField(
                                    value = liveDescription,
                                    onValueChange = { liveDescription = it },
                                    label = "लाइव विवरण",
                                    singleLine = false
                                )
                                Button(
                                    onClick = {
                                        onUpdateLiveStream(liveActive, liveTitle, liveUrl, liveDescription)
                                    },
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("admin_save_live_button")
                                ) {
                                    Text(
                                        if (liveActive) "लाइव स्ट्रीम चालू / अपडेट करें" else "लाइव स्ट्रीम बंद / सहेजें",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                        }
                    }
                }

                else -> {
                    items(allVideos, key = { "adm_${it.id}" }) { vid ->
                        Surface(
                            color = CinemaSurfaceElevated,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, DividerSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenVideo(vid.id) },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ThumbnailImage(
                                        thumbnailUrl = vid.thumbnailUrl,
                                        contentDescription = vid.title,
                                        modifier = Modifier
                                            .size(width = 110.dp, height = 64.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = vid.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${formatIndianCount(vid.viewsCount)} व्यूज़ • ${formatIndianCount(vid.likesCount)} लाइक्स",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary
                                        )
                                    }
                                    IconButton(onClick = { pendingDeleteVideo = vid }) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "वीडियो हटाएं",
                                            tint = CrimsonGlow
                                        )
                                    }
                                }
                                HorizontalDivider(
                                    color = DividerSubtle,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.Download,
                                            contentDescription = null,
                                            tint = if (vid.allowDownload) EmeraldLive else TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (vid.allowDownload) "डाउनलोड अनुमति: चालू" else "डाउनलोड अनुमति: बंद",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextPrimary
                                        )
                                    }
                                    Switch(
                                        checked = vid.allowDownload,
                                        onCheckedChange = { allowed ->
                                            onToggleDownloadPermission(vid.id, allowed)
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color.White,
                                            checkedTrackColor = EmeraldLive
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = Color.White
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = GoldAmber
        )
    }
}

@Composable
private fun AdminTabPill(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) CrimsonRed else CinemaSurfaceElevated,
        shape = RoundedCornerShape(10.dp),
        border = if (selected) null else BorderStroke(1.dp, DividerSubtle),
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AdminField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    singleLine: Boolean = true,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = TextSecondary) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CrimsonRed,
            unfocusedBorderColor = DividerSubtle,
            focusedContainerColor = CinemaSurface,
            unfocusedContainerColor = CinemaSurface,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary
        ),
        modifier = modifier.fillMaxWidth()
    )
}
