package com.example.data.repository

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.local.ChannelConfigEntity
import com.example.data.local.CommentEntity
import com.example.data.local.SessionPreferences
import com.example.data.local.StreamingDao
import com.example.data.local.UploadHistoryEntity
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.data.local.VideoEntity
import com.example.data.local.VideoLikeEntity
import com.example.data.security.PasswordHasher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import kotlin.coroutines.cancellation.CancellationException

class StreamingRepository(
    private val context: Context,
    private val dao: StreamingDao,
    private val sessionPrefs: SessionPreferences
) {
    val currentUserId: Flow<String?> = sessionPrefs.currentUserIdFlow

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val currentUser: Flow<UserEntity?> = sessionPrefs.currentUserIdFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) flowOf(null) else dao.observeUserById(uid)
    }

    val adminExists: Flow<Boolean> = dao.observeAdminCount().let { flow ->
        kotlinx.coroutines.flow.flow {
            flow.collect { emit(it > 0) }
        }
    }

    val channelConfig: Flow<ChannelConfigEntity?> = dao.observeChannelConfig()
    val allVideos: Flow<List<VideoEntity>> = dao.observeAllVideos()
    val downloadedVideos: Flow<List<VideoEntity>> = dao.observeDownloadedVideos()
    val uploadHistory: Flow<List<UploadHistoryEntity>> = dao.observeUploadHistory()

    fun observeVideo(videoId: String): Flow<VideoEntity?> = dao.observeVideoById(videoId)

    fun observeComments(videoId: String): Flow<List<CommentEntity>> = dao.observeComments(videoId)

    fun observeIsLiked(videoId: String, userId: String?): Flow<Boolean> =
        if (userId.isNullOrBlank()) flowOf(false) else dao.observeIsVideoLiked(videoId, userId)

    fun observeLikedVideoIds(userId: String?): Flow<List<String>> =
        if (userId.isNullOrBlank()) flowOf(emptyList()) else dao.observeLikedVideoIds(userId)

    suspend fun ensureSeedData() = withContext(Dispatchers.IO) {
        if (dao.getChannelConfig() == null) {
            dao.upsertChannelConfig(
                ChannelConfigEntity(
                    id = "main_channel",
                    channelName = "Sanjeev Video TV",
                    ownerUserId = null,
                    subscriberCount = 12480L,
                    isLiveActive = true,
                    liveTitle = "संजीव वीडियो टीवी लाइव — संध्या विशेष भक्ति व सांस्कृतिक कार्यक्रम",
                    liveStreamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
                    liveDescription = "संजीव वीडियो टीवी के आधिकारिक लाइव प्रसारण में आपका स्वागत है। चैनल को सब्सक्राइब करें और लाइव चैट में जुड़ें।",
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
        val existing = dao.observeAllVideos().firstOrNull().orEmpty()
        if (existing.isEmpty()) {
            val now = System.currentTimeMillis()
            val sampleVideos = listOf(
                VideoEntity(
                    id = "vid_live_special",
                    title = "लाइव प्रसारण: संध्या आरती एवं भजन संध्या — विशेष सीधा प्रसारण",
                    description = "संजीव वीडियो टीवी पर आज की पावन संध्या आरती और भक्ति संगीत का सीधा प्रसारण। वीडियो को लाइक करें और परिवार के साथ शेयर करें।",
                    category = "लाइव",
                    hashtags = "#लाइव #भक्ति #संजीवटीवी #आरती",
                    videoUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
                    thumbnailUrl = "res://img_thumb_live_studio",
                    durationLabel = "लाइव",
                    isLive = true,
                    allowDownload = false,
                    isDownloaded = false,
                    localDownloadPath = null,
                    viewsCount = 8420L,
                    likesCount = 1290L,
                    uploaderId = "system_channel",
                    uploaderName = "Sanjeev Video TV",
                    createdAt = now - 300_000L
                ),
                VideoEntity(
                    id = "vid_bhakti_1",
                    title = "प्राचीन मंदिर संध्या दर्शन और मधुर भजन — संपूर्ण कार्यक्रम",
                    description = "हज़ारों दीपकों की जगमगाहट के बीच आध्यात्मिक भजन और शांतिपूर्ण दर्शन। ऑफ़लाइन देखने के लिए डाउनलोड विकल्प उपलब्ध है।",
                    category = "भक्ति",
                    hashtags = "#भक्ति #भजन #दर्शन #SanjeevVideoTV",
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                    thumbnailUrl = "res://img_thumb_bhakti",
                    durationLabel = "04:15",
                    isLive = false,
                    allowDownload = true,
                    isDownloaded = false,
                    localDownloadPath = null,
                    viewsCount = 24600L,
                    likesCount = 3410L,
                    uploaderId = "system_channel",
                    uploaderName = "Sanjeev Video TV",
                    createdAt = now - 3_600_000L * 4
                ),
                VideoEntity(
                    id = "vid_katha_1",
                    title = "ग्रामीण लोक संस्कृति और भजन कथा महोत्सव — भाग 1",
                    description = "पारंपरिक हारमोनियम व तबले की संगत के साथ सांस्कृतिक कथा एवं लोक भजन संध्या।",
                    category = "कथा",
                    hashtags = "#कथा #लोकसंगीत #संस्कृति #भजन",
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
                    thumbnailUrl = "res://img_thumb_katha",
                    durationLabel = "06:30",
                    isLive = false,
                    allowDownload = true,
                    isDownloaded = false,
                    localDownloadPath = null,
                    viewsCount = 15840L,
                    likesCount = 2150L,
                    uploaderId = "system_channel",
                    uploaderName = "Sanjeev Video TV",
                    createdAt = now - 3_600_000L * 18
                ),
                VideoEntity(
                    id = "vid_samachar_1",
                    title = "संजीव वीडियो टीवी स्टूडियो स्पेशल — नई डिजिटल सेवा और मुख्य समाचार",
                    description = "चैनल की नवीनतम घोषणाएँ, आने वाले कार्यक्रमों की जानकारी और दर्शकों के सवालों के जवाब।",
                    category = "समाचार",
                    hashtags = "#समाचार #SanjeevVideoTV #स्टूडियो",
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
                    thumbnailUrl = "res://img_channel_banner",
                    durationLabel = "05:10",
                    isLive = false,
                    allowDownload = false,
                    isDownloaded = false,
                    localDownloadPath = null,
                    viewsCount = 9120L,
                    likesCount = 980L,
                    uploaderId = "system_channel",
                    uploaderName = "Sanjeev Video TV",
                    createdAt = now - 3_600_000L * 40
                )
            )
            dao.insertVideos(sampleVideos)
        }
    }

    suspend fun registerAdminOwner(
        name: String,
        email: String,
        channelName: String,
        password: String
    ): Result<UserEntity> = withContext(Dispatchers.IO) {
        try {
            val cleanName = name.trim()
            val cleanEmail = email.trim().lowercase()
            val cleanChannel = channelName.trim()
            if (cleanName.length < 2) return@withContext Result.failure(IllegalArgumentException("कृपया सही नाम दर्ज करें।"))
            if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
                return@withContext Result.failure(IllegalArgumentException("कृपया मान्य ईमेल पता दर्ज करें।"))
            }
            if (cleanChannel.length < 3) return@withContext Result.failure(IllegalArgumentException("कृपया चैनल का नाम दर्ज करें।"))
            if (password.length < 8) {
                return@withContext Result.failure(IllegalArgumentException("एडमिन पासवर्ड कम से कम 8 अक्षरों का होना चाहिए।"))
            }
            if (dao.getAdminCount() > 0) {
                return@withContext Result.failure(
                    IllegalStateException("चैनल मालिक (Admin) पहले से पंजीकृत है। सुरक्षा कारणों से दूसरा एडमिन नहीं बनाया जा सकता।")
                )
            }
            if (dao.getUserByEmail(cleanEmail) != null) {
                return@withContext Result.failure(IllegalArgumentException("यह ईमेल पहले से पंजीकृत है।"))
            }

            val salt = PasswordHasher.generateSalt()
            val hash = PasswordHasher.hashPassword(password, salt)
            val userId = "owner_${UUID.randomUUID().toString().take(8)}"
            val owner = UserEntity(
                id = userId,
                name = cleanName,
                email = cleanEmail,
                passwordHash = hash,
                salt = salt,
                role = UserRole.ADMIN,
                channelName = cleanChannel,
                isSubscribed = true,
                createdAt = System.currentTimeMillis()
            )
            dao.insertUser(owner)

            val existingConfig = dao.getChannelConfig()
            val updatedConfig = (existingConfig ?: ChannelConfigEntity(
                id = "main_channel",
                channelName = cleanChannel,
                ownerUserId = userId,
                subscriberCount = 12480L,
                isLiveActive = true,
                liveTitle = "$cleanChannel लाइव प्रसारण",
                liveStreamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
                liveDescription = "$cleanChannel का आधिकारिक लाइव टीवी स्ट्रीम।",
                updatedAt = System.currentTimeMillis()
            )).copy(
                channelName = cleanChannel,
                ownerUserId = userId,
                updatedAt = System.currentTimeMillis()
            )
            dao.upsertChannelConfig(updatedConfig)
            sessionPrefs.setCurrentUserId(userId)
            Result.success(owner)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun registerViewer(
        name: String,
        email: String,
        password: String
    ): Result<UserEntity> = withContext(Dispatchers.IO) {
        try {
            val cleanName = name.trim()
            val cleanEmail = email.trim().lowercase()
            if (cleanName.length < 2) return@withContext Result.failure(IllegalArgumentException("कृपया पूरा नाम दर्ज करें।"))
            if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
                return@withContext Result.failure(IllegalArgumentException("कृपया मान्य ईमेल पता दर्ज करें।"))
            }
            if (password.length < 6) {
                return@withContext Result.failure(IllegalArgumentException("पासवर्ड कम से कम 6 अक्षरों का होना चाहिए।"))
            }
            if (dao.getUserByEmail(cleanEmail) != null) {
                return@withContext Result.failure(IllegalArgumentException("यह ईमेल पहले से पंजीकृत है। कृपया लॉगिन करें।"))
            }
            val salt = PasswordHasher.generateSalt()
            val hash = PasswordHasher.hashPassword(password, salt)
            val userId = "user_${UUID.randomUUID().toString().take(8)}"
            val viewer = UserEntity(
                id = userId,
                name = cleanName,
                email = cleanEmail,
                passwordHash = hash,
                salt = salt,
                role = UserRole.USER, // Strictly forced to USER
                channelName = "",
                isSubscribed = false,
                createdAt = System.currentTimeMillis()
            )
            dao.insertUser(viewer)
            sessionPrefs.setCurrentUserId(userId)
            Result.success(viewer)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<UserEntity> = withContext(Dispatchers.IO) {
        try {
            val cleanEmail = email.trim().lowercase()
            val user = dao.getUserByEmail(cleanEmail)
                ?: return@withContext Result.failure(IllegalArgumentException("ईमेल या पासवर्ड गलत है।"))
            val verified = PasswordHasher.verifyPassword(password, user.salt, user.passwordHash)
            if (!verified) {
                return@withContext Result.failure(IllegalArgumentException("ईमेल या पासवर्ड गलत है।"))
            }
            sessionPrefs.setCurrentUserId(user.id)
            Result.success(user)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout() {
        sessionPrefs.setCurrentUserId(null)
    }

    private suspend fun requireAdmin(userId: String?): UserEntity {
        if (userId.isNullOrBlank()) {
            throw SecurityException("एडमिन अनुमति आवश्यक है। कृपया मालिक खाते से लॉगिन करें।")
        }
        val user = dao.getUserById(userId)
            ?: throw SecurityException("अमान्य उपयोगकर्ता सत्र।")
        val config = dao.getChannelConfig()
        if (user.role != UserRole.ADMIN || config?.ownerUserId != user.id) {
            throw SecurityException("केवल अधिकृत चैनल मालिक/एडमिन ही यह कार्य कर सकते हैं।")
        }
        return user
    }

    suspend fun uploadVideoFromPicker(
        adminUserId: String?,
        videoUri: Uri,
        thumbnailUri: Uri?,
        title: String,
        description: String,
        category: String,
        hashtags: String,
        allowDownload: Boolean,
        isLive: Boolean = false
    ): Result<VideoEntity> = withContext(Dispatchers.IO) {
        val uploadId = "up_${UUID.randomUUID().toString().take(8)}"
        val videoId = "vid_${UUID.randomUUID().toString().take(8)}"
        val cleanTitle = title.trim()
        try {
            val admin = requireAdmin(adminUserId)
            if (cleanTitle.length < 3) {
                return@withContext Result.failure(IllegalArgumentException("कृपया वीडियो का शीर्षक लिखें।"))
            }

            val sizeBytes = queryFileSize(videoUri)
            val sizeLabel = formatBytes(sizeBytes)
            val now = System.currentTimeMillis()
            dao.upsertUploadHistory(
                UploadHistoryEntity(
                    id = uploadId,
                    videoId = videoId,
                    title = cleanTitle,
                    status = "प्रगति पर",
                    progressPercent = 2,
                    fileSizeLabel = sizeLabel,
                    createdAt = now
                )
            )

            // Copy thumbnail to app internal storage if picked
            val thumbDir = File(context.filesDir, "thumbnails").apply { mkdirs() }
            val savedThumbPath = if (thumbnailUri != null) {
                val thumbFile = File(thumbDir, "$videoId.jpg")
                context.contentResolver.openInputStream(thumbnailUri)?.use { input ->
                    FileOutputStream(thumbFile).use { output -> input.copyTo(output) }
                }
                Uri.fromFile(thumbFile).toString()
            } else {
                "res://img_thumb_bhakti"
            }

            // Copy video chunk-by-chunk with real progress tracking
            val uploadDir = File(context.filesDir, "uploads").apply { mkdirs() }
            val videoFile = File(uploadDir, "$videoId.mp4")
            var copied = 0L
            var lastReportedPct = 2
            context.contentResolver.openInputStream(videoUri)?.use { input ->
                FileOutputStream(videoFile).use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        copied += read
                        val pct = if (sizeBytes > 0) {
                            ((copied * 98) / sizeBytes).toInt().coerceIn(5, 99)
                        } else {
                            (lastReportedPct + 10).coerceAtMost(95)
                        }
                        if (pct >= lastReportedPct + 5) {
                            lastReportedPct = pct
                            dao.upsertUploadHistory(
                                UploadHistoryEntity(
                                    id = uploadId,
                                    videoId = videoId,
                                    title = cleanTitle,
                                    status = "प्रगति पर",
                                    progressPercent = pct,
                                    fileSizeLabel = sizeLabel,
                                    createdAt = now
                                )
                            )
                        }
                    }
                }
            } ?: throw IllegalStateException("चयनित वीडियो फ़ाइल खोली नहीं जा सकी।")

            val durationLabel = if (isLive) "लाइव" else extractDurationLabel(videoFile)
            val newVideo = VideoEntity(
                id = videoId,
                title = cleanTitle,
                description = description.trim().ifBlank { "Sanjeev Video TV पर प्रस्तुत नया वीडियो।" },
                category = category.ifBlank { "भक्ति" },
                hashtags = hashtags.trim().ifBlank { "#SanjeevVideoTV #$category" },
                videoUrl = Uri.fromFile(videoFile).toString(),
                thumbnailUrl = savedThumbPath,
                durationLabel = durationLabel,
                isLive = isLive,
                allowDownload = allowDownload,
                isDownloaded = false,
                localDownloadPath = null,
                viewsCount = 1L,
                likesCount = 0L,
                uploaderId = admin.id,
                uploaderName = admin.channelName.ifBlank { admin.name },
                createdAt = System.currentTimeMillis()
            )
            dao.upsertVideo(newVideo)
            dao.upsertUploadHistory(
                UploadHistoryEntity(
                    id = uploadId,
                    videoId = videoId,
                    title = cleanTitle,
                    status = "पूर्ण",
                    progressPercent = 100,
                    fileSizeLabel = formatBytes(videoFile.length()),
                    createdAt = now
                )
            )
            Result.success(newVideo)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            dao.upsertUploadHistory(
                UploadHistoryEntity(
                    id = uploadId,
                    videoId = videoId,
                    title = cleanTitle.ifBlank { "वीडियो अपलोड" },
                    status = "विफल",
                    progressPercent = 0,
                    fileSizeLabel = "-",
                    createdAt = System.currentTimeMillis()
                )
            )
            Result.failure(e)
        }
    }

    suspend fun toggleDownloadPermission(adminUserId: String?, videoId: String, allow: Boolean): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                requireAdmin(adminUserId)
                dao.updateAllowDownload(videoId, allow)
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun deleteVideo(adminUserId: String?, videoId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                requireAdmin(adminUserId)
                dao.deleteVideoById(videoId)
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun updateLiveStream(
        adminUserId: String?,
        isLiveActive: Boolean,
        liveTitle: String,
        liveStreamUrl: String,
        liveDescription: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            requireAdmin(adminUserId)
            val current = dao.getChannelConfig() ?: return@withContext Result.failure(
                IllegalStateException("चैनल कॉन्फ़िगरेशन नहीं मिला।")
            )
            val cleanUrl = liveStreamUrl.trim()
            if (isLiveActive && cleanUrl.isBlank()) {
                return@withContext Result.failure(IllegalArgumentException("कृपया मान्य लाइव स्ट्रीम URL (HLS/MP4) दर्ज करें।"))
            }
            dao.upsertChannelConfig(
                current.copy(
                    isLiveActive = isLiveActive,
                    liveTitle = liveTitle.trim().ifBlank { current.liveTitle },
                    liveStreamUrl = cleanUrl.ifBlank { current.liveStreamUrl },
                    liveDescription = liveDescription.trim().ifBlank { current.liveDescription },
                    updatedAt = System.currentTimeMillis()
                )
            )
            // Also keep the live video card in sync
            val liveVid = dao.getVideoById("vid_live_special")
            if (liveVid != null) {
                dao.upsertVideo(
                    liveVid.copy(
                        title = liveTitle.trim().ifBlank { liveVid.title },
                        description = liveDescription.trim().ifBlank { liveVid.description },
                        videoUrl = cleanUrl.ifBlank { liveVid.videoUrl },
                        isLive = isLiveActive,
                        durationLabel = if (isLiveActive) "लाइव" else "रिकॉर्डेड"
                    )
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun recordView(videoId: String) = withContext(Dispatchers.IO) {
        dao.incrementVideoViews(videoId)
    }

    suspend fun toggleLike(videoId: String, userId: String?): Result<Boolean> = withContext(Dispatchers.IO) {
        if (userId.isNullOrBlank()) {
            return@withContext Result.failure(IllegalStateException("लाइक करने के लिए कृपया लॉगिन करें।"))
        }
        try {
            val alreadyLiked = dao.isVideoLiked(videoId, userId)
            if (alreadyLiked) {
                dao.deleteLike(videoId, userId)
                dao.updateLikesCount(videoId, -1L)
                Result.success(false)
            } else {
                dao.insertLike(VideoLikeEntity(videoId, userId, System.currentTimeMillis()))
                dao.updateLikesCount(videoId, 1L)
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun postComment(videoId: String, userId: String?, text: String): Result<Unit> = withContext(Dispatchers.IO) {
        if (userId.isNullOrBlank()) {
            return@withContext Result.failure(IllegalStateException("कमेंट करने के लिए कृपया लॉगिन करें।"))
        }
        val cleanText = text.trim()
        if (cleanText.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("कृपया अपना कमेंट लिखें।"))
        }
        if (cleanText.length > 500) {
            return@withContext Result.failure(IllegalArgumentException("कमेंट 500 अक्षरों से कम होना चाहिए।"))
        }
        try {
            val user = dao.getUserById(userId)
                ?: return@withContext Result.failure(IllegalStateException("उपयोगकर्ता नहीं मिला।"))
            dao.insertComment(
                CommentEntity(
                    id = "cmt_${UUID.randomUUID().toString().take(8)}",
                    videoId = videoId,
                    userId = user.id,
                    userName = user.name,
                    userRole = user.role,
                    text = cleanText,
                    createdAt = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleSubscribe(userId: String?): Result<Boolean> = withContext(Dispatchers.IO) {
        if (userId.isNullOrBlank()) {
            return@withContext Result.failure(IllegalStateException("सब्सक्राइब करने के लिए कृपया लॉगिन करें।"))
        }
        try {
            val user = dao.getUserById(userId)
                ?: return@withContext Result.failure(IllegalStateException("उपयोगकर्ता नहीं मिला।"))
            val config = dao.getChannelConfig()
                ?: return@withContext Result.failure(IllegalStateException("चैनल नहीं मिला।"))
            val nextState = !user.isSubscribed
            dao.updateUser(user.copy(isSubscribed = nextState))
            val delta = if (nextState) 1L else -1L
            dao.upsertChannelConfig(
                config.copy(subscriberCount = (config.subscriberCount + delta).coerceAtLeast(0L))
            )
            Result.success(nextState)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun downloadVideo(
        videoId: String,
        onProgress: (Int) -> Unit
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val video = dao.getVideoById(videoId)
                ?: return@withContext Result.failure(IllegalArgumentException("वीडियो नहीं मिला।"))
            if (!video.allowDownload) {
                return@withContext Result.failure(
                    SecurityException("चैनल मालिक ने इस वीडियो को डाउनलोड करने की अनुमति नहीं दी है।")
                )
            }
            if (video.isDownloaded && !video.localDownloadPath.isNullOrBlank() && File(video.localDownloadPath).exists()) {
                onProgress(100)
                return@withContext Result.success(video.localDownloadPath)
            }

            val downloadDir = File(context.filesDir, "downloads").apply { mkdirs() }
            val outFile = File(downloadDir, "${video.id}.mp4")

            if (video.videoUrl.startsWith("https://")) {
                val url = URL(video.videoUrl)
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15_000
                    readTimeout = 20_000
                    instanceFollowRedirects = true
                }
                conn.connect()
                if (conn.responseCode !in 200..299) {
                    return@withContext Result.failure(IllegalStateException("डाउनलोड त्रुटि (${conn.responseCode})"))
                }
                val total = conn.contentLengthLong
                var downloaded = 0L
                conn.inputStream.use { input ->
                    FileOutputStream(outFile).use { output ->
                        val buffer = ByteArray(32 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            if (total > 0) {
                                onProgress(((downloaded * 100) / total).toInt().coerceIn(1, 99))
                            }
                        }
                    }
                }
                conn.disconnect()
            } else if (video.videoUrl.startsWith("file://")) {
                val src = File(Uri.parse(video.videoUrl).path.orEmpty())
                if (!src.exists()) {
                    return@withContext Result.failure(IllegalStateException("स्रोत फ़ाइल उपलब्ध नहीं है।"))
                }
                src.copyTo(outFile, overwrite = true)
            } else {
                return@withContext Result.failure(IllegalArgumentException("यह स्ट्रीम फ़ॉर्मेट डाउनलोड के लिए समर्थित नहीं है।"))
            }

            dao.updateDownloadStatus(videoId, true, outFile.absolutePath)
            onProgress(100)
            Result.success(outFile.absolutePath)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun queryFileSize(uri: Uri): Long {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (idx >= 0) cursor.getLong(idx) else -1L
                } else -1L
            } ?: -1L
        } catch (_: Exception) {
            -1L
        }
    }

    private fun extractDurationLabel(file: File): String {
        return try {
            val retriever = MediaMetadataRetriever()
            retriever.setDataSource(file.absolutePath)
            val ms = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            retriever.release()
            if (ms <= 0L) return "01:00"
            val totalSeconds = ms / 1000
            val mins = totalSeconds / 60
            val secs = totalSeconds % 60
            "%02d:%02d".format(mins, secs)
        } catch (_: Exception) {
            "01:00"
        }
    }

    private fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "अज्ञात आकार"
        val mb = bytes / (1024.0 * 1024.0)
        return if (mb >= 1.0) "%.1f MB".format(mb) else "${bytes / 1024} KB"
    }
}
