package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StreamingDao {
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun observeUserById(userId: String): Flow<UserEntity?>

    @Query("SELECT COUNT(*) FROM users WHERE role = 'ADMIN'")
    fun observeAdminCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM users WHERE role = 'ADMIN'")
    suspend fun getAdminCount(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("SELECT * FROM channel_config WHERE id = 'main_channel' LIMIT 1")
    fun observeChannelConfig(): Flow<ChannelConfigEntity?>

    @Query("SELECT * FROM channel_config WHERE id = 'main_channel' LIMIT 1")
    suspend fun getChannelConfig(): ChannelConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChannelConfig(config: ChannelConfigEntity)

    @Query("SELECT * FROM videos ORDER BY isLive DESC, createdAt DESC")
    fun observeAllVideos(): Flow<List<VideoEntity>>

    @Query("SELECT * FROM videos WHERE id = :videoId LIMIT 1")
    fun observeVideoById(videoId: String): Flow<VideoEntity?>

    @Query("SELECT * FROM videos WHERE id = :videoId LIMIT 1")
    suspend fun getVideoById(videoId: String): VideoEntity?

    @Query("SELECT * FROM videos WHERE isDownloaded = 1 ORDER BY createdAt DESC")
    fun observeDownloadedVideos(): Flow<List<VideoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideos(videos: List<VideoEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVideo(video: VideoEntity)

    @Query("DELETE FROM videos WHERE id = :videoId")
    suspend fun deleteVideoById(videoId: String)

    @Query("UPDATE videos SET viewsCount = viewsCount + 1 WHERE id = :videoId")
    suspend fun incrementVideoViews(videoId: String)

    @Query("UPDATE videos SET allowDownload = :allow WHERE id = :videoId")
    suspend fun updateAllowDownload(videoId: String, allow: Boolean)

    @Query("UPDATE videos SET isDownloaded = :downloaded, localDownloadPath = :localPath WHERE id = :videoId")
    suspend fun updateDownloadStatus(videoId: String, downloaded: Boolean, localPath: String?)

    @Query("SELECT EXISTS(SELECT 1 FROM video_likes WHERE videoId = :videoId AND userId = :userId)")
    fun observeIsVideoLiked(videoId: String, userId: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM video_likes WHERE videoId = :videoId AND userId = :userId)")
    suspend fun isVideoLiked(videoId: String, userId: String): Boolean

    @Query("SELECT videoId FROM video_likes WHERE userId = :userId")
    fun observeLikedVideoIds(userId: String): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLike(like: VideoLikeEntity)

    @Query("DELETE FROM video_likes WHERE videoId = :videoId AND userId = :userId")
    suspend fun deleteLike(videoId: String, userId: String)

    @Query("UPDATE videos SET likesCount = likesCount + :delta WHERE id = :videoId")
    suspend fun updateLikesCount(videoId: String, delta: Long)

    @Query("SELECT * FROM comments WHERE videoId = :videoId ORDER BY createdAt DESC")
    fun observeComments(videoId: String): Flow<List<CommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CommentEntity)

    @Query("SELECT * FROM upload_history ORDER BY createdAt DESC")
    fun observeUploadHistory(): Flow<List<UploadHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUploadHistory(item: UploadHistoryEntity)
}
