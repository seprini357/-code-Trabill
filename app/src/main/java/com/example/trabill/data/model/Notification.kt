package com.example.trabill.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notifications")
data class Notification(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userEmail: String,      // 수신자 이메일
    val message: String,        // 알림 메시지 ("그룹 초대 알림이 왔습니다" 등)
    val type: String,           // 알림 타입 ("INVITE", "SETTLEMENT" 등)
    val timestamp: Long = System.currentTimeMillis()
)