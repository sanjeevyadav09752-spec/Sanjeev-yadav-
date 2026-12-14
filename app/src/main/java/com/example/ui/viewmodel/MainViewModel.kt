package com.example.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ChannelConfigEntity
import com.example.data.local.CommentEntity
import com.example.data.local.UploadHistoryEntity
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.data.local.VideoEntity
import com.example.data.repository.StreamingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: StreamingRepository
) : ViewModel() {

    val categories = listOf(
        "सभी", "भक्ति", "लाइव", "कथा", "संगीत", "समाचार", "शिक्षा", "मनोरंजन"
    )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("सभी")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _downloadProgress = MutableStateFlow<Map<String, Int>>(emptyMap())
    val downloadProgress: StateFlow<Map<String, Int>> = _downloadProgress.asStateFlow()

    private val _uiMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val uiMessage: SharedFlow<String> = _uiMessage.asSharedFlow()

    val currentUser: StateFlow<UserEntity?> = repository.currentUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val adminExists: StateFlow<Boolean> = repository.adminExists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val channelConfig: StateFlow<ChannelConfigEntity?> = repository.channelConfig
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allVideos: StateFlow<List<VideoEntity>> = repository.allVideos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredVideos: StateFlow<List<VideoEntity>> = combine(
        repository.allVideos,
        _searchQuery,
        _selectedCategory
    ) { videos, query, category ->
        val q = query.trim().lowercase()
        videos.filter { video ->
            val categoryMatch = when (category) {
                "सभी" -> true
                "लाइव" -> video.isLive || video.category == "लाइव"
                else -> video.category == category
            }
            val searchMatch = if (q.isEmpty()) {
                true
            } else {
                video.title.lowercase().contains(q) ||
                    video.description.lowercase().contains(q) ||
                    video.hashtags.lowercase().contains(q) ||
                    video.category.lowercase().contains(q)
            }
            categoryMatch && searchMatch
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloadedVideos: StateFlow<List<VideoEntity>> = repository.downloadedVideos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val likedVideos: StateFlow<List<VideoEntity>> = combine(
        currentUser.flatMapLatest { user ->
            if (user == null) flowOf(emptyList()) else repository.observeLikedVideoIds(user.id)
        },
        repository.allVideos
    ) { likedIds, videos ->
        val set = likedIds.toSet()
        videos.filter { it.id in set }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val uploadHistory: StateFlow<List<UploadHistoryEntity>> = repository.uploadHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureSeedData()
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun observeVideo(videoId: String): Flow<VideoEntity?> = repository.observeVideo(videoId)

    fun observeComments(videoId: String): Flow<List<CommentEntity>> = repository.observeComments(videoId)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    fun observeIsLiked(videoId: String): Flow<Boolean> = currentUser.flatMapLatest { user ->
        repository.observeIsLiked(videoId, user?.id)
    }

    fun recordView(videoId: String) {
        viewModelScope.launch {
            repository.recordView(videoId)
        }
    }

    fun registerAdminOwner(
        name: String,
        email: String,
        channelName: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.registerAdminOwner(name, email, channelName, password)
            _isBusy.value = false
            result.onSuccess {
                _uiMessage.tryEmit("स्वागत है! एडमिन और चैनल मालिक खाता सफलतापूर्वक बन गया।")
                onSuccess()
            }.onFailure { err ->
                _uiMessage.tryEmit(err.message ?: "एडमिन सेटअप विफल रहा।")
            }
        }
    }

    fun registerViewer(name: String, email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.registerViewer(name, email, password)
            _isBusy.value = false
            result.onSuccess {
                _uiMessage.tryEmit("खाता सफलतापूर्वक बन गया!")
                onSuccess()
            }.onFailure { err ->
                _uiMessage.tryEmit(err.message ?: "रजिस्ट्रेशन विफल रहा।")
            }
        }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.login(email, password)
            _isBusy.value = false
            result.onSuccess { user ->
                val roleLabel = if (user.role == UserRole.ADMIN) "चैनल मालिक (एडमिन)" else "दर्शक"
                _uiMessage.tryEmit("${user.name} ($roleLabel) के रूप में लॉगिन सफल।")
                onSuccess()
            }.onFailure { err ->
                _uiMessage.tryEmit(err.message ?: "लॉगिन विफल रहा।")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _uiMessage.tryEmit("आप सफलतापूर्वक लॉगआउट हो गए हैं।")
        }
    }

    fun uploadVideo(
        videoUri: Uri,
        thumbnailUri: Uri?,
        title: String,
        description: String,
        category: String,
        hashtags: String,
        allowDownload: Boolean,
        isLive: Boolean,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val uid = currentUser.value?.id
            val result = repository.uploadVideoFromPicker(
                adminUserId = uid,
                videoUri = videoUri,
                thumbnailUri = thumbnailUri,
                title = title,
                description = description,
                category = category,
                hashtags = hashtags,
                allowDownload = allowDownload,
                isLive = isLive
            )
            _isBusy.value = false
            result.onSuccess {
                _uiMessage.tryEmit("वीडियो सफलतापूर्वक अपलोड और प्रकाशित हो गया!")
                onComplete()
            }.onFailure { err ->
                _uiMessage.tryEmit(err.message ?: "वीडियो अपलोड विफल रहा।")
            }
        }
    }

    fun toggleDownloadPermission(videoId: String, allow: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleDownloadPermission(currentUser.value?.id, videoId, allow)
            result.onSuccess {
                _uiMessage.tryEmit(
                    if (allow) "इस वीडियो के लिए डाउनलोड अनुमति चालू की गई।"
                    else "इस वीडियो के लिए डाउनलोड अनुमति बंद की गई।"
                )
            }.onFailure { err ->
                _uiMessage.tryEmit(err.message ?: "अनुमति बदलने में त्रुटि।")
            }
        }
    }

    fun deleteVideo(videoId: String) {
        viewModelScope.launch {
            val result = repository.deleteVideo(currentUser.value?.id, videoId)
            result.onSuccess {
                _uiMessage.tryEmit("वीडियो चैनल से हटाया गया।")
            }.onFailure { err ->
                _uiMessage.tryEmit(err.message ?: "वीडियो हटाने में त्रुटि।")
            }
        }
    }

    fun updateLiveStream(
        isLiveActive: Boolean,
        liveTitle: String,
        liveStreamUrl: String,
        liveDescription: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updateLiveStream(
                adminUserId = currentUser.value?.id,
                isLiveActive = isLiveActive,
                liveTitle = liveTitle,
                liveStreamUrl = liveStreamUrl,
                liveDescription = liveDescription
            )
            _isBusy.value = false
            result.onSuccess {
                _uiMessage.tryEmit(
                    if (isLiveActive) "लाइव स्ट्रीमिंग शुरू हो गई है!"
                    else "लाइव स्ट्रीमिंग बंद कर दी गई है।"
                )
            }.onFailure { err ->
                _uiMessage.tryEmit(err.message ?: "लाइव स्ट्रीम अपडेट विफल।")
            }
        }
    }

    fun toggleLike(videoId: String) {
        viewModelScope.launch {
            val result = repository.toggleLike(videoId, currentUser.value?.id)
            result.onFailure { err ->
                _uiMessage.tryEmit(err.message ?: "कृपया पहले लॉगिन करें।")
            }
        }
    }

    fun postComment(videoId: String, text: String, onPosted: () -> Unit) {
        viewModelScope.launch {
            val result = repository.postComment(videoId, currentUser.value?.id, text)
            result.onSuccess {
                onPosted()
                _uiMessage.tryEmit("कमेंट जोड़ा गया।")
            }.onFailure { err ->
                _uiMessage.tryEmit(err.message ?: "कमेंट नहीं जोड़ा जा सका।")
            }
        }
    }

    fun toggleSubscribe() {
        viewModelScope.launch {
            val result = repository.toggleSubscribe(currentUser.value?.id)
            result.onSuccess { subscribed ->
                _uiMessage.tryEmit(
                    if (subscribed) "Sanjeev Video TV को सब्सक्राइब किया गया!"
                    else "सब्सक्रिप्शन हटाया गया।"
                )
            }.onFailure { err ->
                _uiMessage.tryEmit(err.message ?: "सब्सक्राइब करने के लिए कृपया लॉगिन करें।")
            }
        }
    }

    fun downloadVideo(videoId: String) {
        viewModelScope.launch {
            _downloadProgress.value = _downloadProgress.value + (videoId to 1)
            val result = repository.downloadVideo(videoId) { pct ->
                _downloadProgress.value = _downloadProgress.value + (videoId to pct)
            }
            _downloadProgress.value = _downloadProgress.value - videoId
            result.onSuccess {
                _uiMessage.tryEmit("वीडियो ऑफ़लाइन देखने के लिए डाउनलोड हो गया!")
            }.onFailure { err ->
                _uiMessage.tryEmit(err.message ?: "डाउनलोड विफल रहा।")
            }
        }
    }
}
