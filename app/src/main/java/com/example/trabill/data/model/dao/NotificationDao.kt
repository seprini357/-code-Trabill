package com.example.trabill.data.model.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.trabill.data.model.Notification

@Dao
interface NotificationDao {
    @Insert
    suspend fun insert(notification: Notification)

    // 특정 유저에게 온 알림 리스트를 최신순으로 가져오기
    @Query("SELECT * FROM notifications WHERE userEmail = :email ORDER BY timestamp DESC")
    suspend fun getNotificationsForUser(email: String): List<Notification>
}