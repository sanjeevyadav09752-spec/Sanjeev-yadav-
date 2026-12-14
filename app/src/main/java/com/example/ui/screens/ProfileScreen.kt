package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ChannelConfigEntity
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.data.local.VideoEntity
import com.example.ui.components.ThumbnailImage
import com.example.ui.components.formatIndianCount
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
fun ProfileScreen(
    currentUser: UserEntity?,
    adminExists: Boolean,
    channelConfig: ChannelConfigEntity?,
    downloadedVideos: List<VideoEntity>,
    likedVideos: List<VideoEntity>,
    isBusy: Boolean,
    onLogin: (email: String, password: String) -> Unit,
    onRegisterViewer: (name: String, email: String, password: String) -> Unit,
    onLogout: () -> Unit,
    onToggleSubscribe: () -> Unit,
    onOpenAdminSetup: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onOpenVideo: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var authTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Login, 1 = Register
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }

    var libraryTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Downloaded, 1 = Liked
    var showFirebaseGuide by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CinemaSurface)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Person, contentDescription = null, tint = CrimsonRed)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "उपयोगकर्ता प्रोफ़ाइल और खाता",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (currentUser == null) {
                if (!adminExists) {
                    item(key = "owner_setup_cta") {
                        Surface(
                            color = DeepCrimsonContainer,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, CrimsonRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenAdminSetup)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = GoldAmber,
                                    modifier = Modifier.size(30.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "चैनल मालिक / एडमिन सेटअप",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "यदि आप ऐप के मालिक हैं तो यहां अपना सुरक्षित एडमिन खाता बनाएं।",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimary.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "auth_card") {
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
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AuthTabButton("लॉगिन करें", authTab == 0, Modifier.weight(1f)) { authTab = 0 }
                                AuthTabButton("नया रजिस्ट्रेशन", authTab == 1, Modifier.weight(1f)) { authTab = 1 }
                            }

                            if (authTab == 1) {
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = { Text("आपका नाम", color = TextSecondary) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = profileFieldColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("register_name_input")
                                )
                            }

                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("ईमेल पता", color = TextSecondary) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = profileFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_email_input")
                            )

                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("पासवर्ड", color = TextSecondary) },
                                singleLine = true,
                                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { showPassword = !showPassword }) {
                                        Icon(
                                            imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                            contentDescription = "पासवर्ड देखें",
                                            tint = TextSecondary
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = profileFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_password_input")
                            )

                            Button(
                                onClick = {
                                    if (authTab == 0) {
                                        onLogin(email, password)
                                    } else {
                                        onRegisterViewer(name, email, password)
                                    }
                                },
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("auth_submit_button")
                            ) {
                                Text(
                                    text = if (authTab == 0) "लॉगिन करें" else "दर्शक खाता बनाएं",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }
            } else {
                // Logged-in User Card
                item(key = "user_profile_card") {
                    Surface(
                        color = CinemaSurfaceElevated,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.dp,
                            if (currentUser.role == UserRole.ADMIN) GoldAmber.copy(alpha = 0.6f) else DividerSubtle
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (currentUser.role == UserRole.ADMIN) CrimsonRed else CinemaSurfaceHighlight
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = currentUser.name.take(1).uppercase(),
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = currentUser.name,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = TextPrimary
                                        )
                                        if (currentUser.role == UserRole.ADMIN) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(
                                                imageVector = Icons.Filled.Verified,
                                                contentDescription = "मालिक",
                                                tint = GoldAmber,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = currentUser.email,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Surface(
                                        color = if (currentUser.role == UserRole.ADMIN) DeepCrimsonContainer else CinemaSurfaceHighlight,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = if (currentUser.role == UserRole.ADMIN) "चैनल मालिक (Admin)" else "पंजीकृत दर्शक",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (currentUser.role == UserRole.ADMIN) GoldAmber else TextPrimary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = onToggleSubscribe,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (currentUser.isSubscribed) CinemaSurfaceHighlight else CrimsonRed
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.NotificationsActive, null, Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        if (currentUser.isSubscribed) "सब्सक्राइब्ड" else "चैनल सब्सक्राइब करें",
                                        maxLines = 1
                                    )
                                }
                                OutlinedButton(
                                    onClick = onLogout,
                                    border = BorderStroke(1.dp, DividerSubtle),
                                    modifier = Modifier.testTag("profile_logout_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Logout,
                                        contentDescription = "लॉगआउट",
                                        tint = CrimsonGlow,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("लॉगआउट", color = CrimsonGlow)
                                }
                            }

                            if (currentUser.role == UserRole.ADMIN) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = onOpenAdminDashboard,
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldAmber, contentColor = ObsidianBlack),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("एडमिन डैशबोर्ड खोलें", style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        }
                    }
                }

                // Downloaded & Liked tabs
                item(key = "library_tabs") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AuthTabButton(
                            "डाउनलोड (${downloadedVideos.size})",
                            libraryTab == 0,
                            Modifier.weight(1f)
                        ) { libraryTab = 0 }
                        AuthTabButton(
                            "पसंद किए गए (${likedVideos.size})",
                            libraryTab == 1,
                            Modifier.weight(1f)
                        ) { libraryTab = 1 }
                    }
                }

                val list = if (libraryTab == 0) downloadedVideos else likedVideos
                if (list.isEmpty()) {
                    item(key = "empty_library") {
                        Text(
                            text = if (libraryTab == 0) "कोई ऑफ़लाइन डाउनलोड वीडियो नहीं है।" else "आपने अभी कोई वीडियो पसंद (Like) नहीं किया है।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                } else {
                    items(list, key = { "lib_${libraryTab}_${it.id}" }) { video ->
                        Surface(
                            color = CinemaSurfaceElevated,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenVideo(video.id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ThumbnailImage(
                                    thumbnailUrl = video.thumbnailUrl,
                                    contentDescription = video.title,
                                    modifier = Modifier
                                        .size(width = 112.dp, height = 64.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = video.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (libraryTab == 0) Icons.Filled.DownloadDone else Icons.Filled.ThumbUp,
                                            contentDescription = null,
                                            tint = if (libraryTab == 0) EmeraldLive else CrimsonGlow,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${formatIndianCount(video.viewsCount)} बार देखा गया",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Channel summary & Firebase status guide
            item(key = "firebase_status_card") {
                Surface(
                    color = CinemaSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, DividerSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showFirebaseGuide = !showFirebaseGuide }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CloudOff, null, tint = GoldAmber, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "बैकएंड स्थिति: स्थानीय मोड + Firebase गाइड",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                            }
                            Icon(
                                imageVector = if (showFirebaseGuide) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                tint = TextSecondary
                            )
                        }
                        AnimatedVisibility(visible = showFirebaseGuide) {
                            Column(modifier = Modifier.padding(top = 10.dp)) {
                                Text(
                                    text = "• चूंकि Firebase सेटअप अस्वीकार किया गया था, ऐप सुरक्षित स्थानीय डेटाबेस (Room + DataStore) पर काम कर रहा है।\n" +
                                        "• क्लाउड सिंक के लिए Firebase Console में प्रोजेक्ट बनाएं, पैकेज नाम com.aistudio.sanjeevvideotv.krqmwx जोड़ें और google-services.json को app/ फ़ोल्डर में रखें।\n" +
                                        "• प्रोजेक्ट रूट में firestore.rules और storage.rules फ़ाइलें पहले से तैयार हैं (FIREBASE_SETUP_GUIDE.md देखें)।",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                                channelConfig?.let {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "चैनल: ${it.channelName} • ${formatIndianCount(it.subscriberCount)} सब्सक्राइबर्स",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldAmber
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
private fun AuthTabButton(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) CrimsonRed else CinemaSurfaceHighlight,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun profileFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = CrimsonRed,
    unfocusedBorderColor = DividerSubtle,
    focusedContainerColor = CinemaSurface,
    unfocusedContainerColor = CinemaSurface,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary
)
