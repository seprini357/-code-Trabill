package com.example.trabill.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
@Entity(
    tableName = "group_members",
    primaryKeys = ["groupId", "userEmail"],
    foreignKeys = [
        ForeignKey(
            entity = TravelGroup::class,
            parentColumns = ["groupId"],
            childColumns = ["groupId"],
            onDelete = ForeignKey.CASCADE // 방이 삭제되면 멤버 명단도 자동으로 삭제됨
        )
    ]
)
data class GroupMember(
    val groupId: Int,
    val userEmail: String
)