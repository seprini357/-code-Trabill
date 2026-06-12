package com.example.trabill.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "travel_groups")
data class TravelGroup(
    @PrimaryKey(autoGenerate = true) val groupId: Int = 0,
    val creatorId: String,
    val groupName: String,
    val inviteCode: String,
    val createdAt: Long = System.currentTimeMillis()
)