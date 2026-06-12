package com.example.trabill.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pending_invitations")
data class PendingInvitation(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val groupId: Int,
    val inviteeEmail: String, // 초대받은 사람 이메일
    val inviteCode: String    // 그 사람에게 부여된 고유 코드
)
