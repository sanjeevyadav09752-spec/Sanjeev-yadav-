package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

object UserRole {
    const val ADMIN = "ADMIN"
    const val USER = "USER"
}

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val passwordHash: String,
    val salt: String,
    val role: String,
    val channelName: String,
    val isSubscribed: Boolean,
    val createdAt: Long
)

@Entity(tableName = "videos")
data class VideoEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String,
    val hashtags: String,
    val videoUrl: String,
    val thumbnailUrl: String,
    val durationLabel: String,
    val isLive: Boolean,
    val allowDownload: Boolean,
    val isDownloaded: Boolean,
    val localDownloadPath: String?,
    val viewsCount: Long,
    val likesCount: Long,
    val uploaderId: String,
    val uploaderName: String,
    val createdAt: Long
)

@Entity(tableName = "video_likes", primaryKeys = ["videoId", "userId"])
data class VideoLikeEntity(
    val videoId: String,
    val userId: String,
    val createdAt: Long
)

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey val id: String,
    val videoId: String,
    val userId: String,
    val userName: String,
    val userRole: String,
    val text: String,
    val createdAt: Long
)

@Entity(tableName = "upload_history")
data class UploadHistoryEntity(
    @PrimaryKey val id: String,
    val videoId: String,
    val title: String,
    val status: String,
    val progressPercent: Int,
    val fileSizeLabel: String,
    val createdAt: Long
)

@Entity(tableName = "channel_config")
data class ChannelConfigEntity(
    @PrimaryKey val id: String = "main_channel",
    val channelName: String,
    val ownerUserId: String?,
    val subscriberCount: Long,
    val isLiveActive: Boolean,
    val liveTitle: String,
    val liveStreamUrl: String,
    val liveDescription: String,
    val updatedAt: Long
)
