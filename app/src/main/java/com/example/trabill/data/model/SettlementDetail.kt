package com.example.trabill.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "settlement_details")
data class SettlementDetail(
    @PrimaryKey val detailId: String,
    val settlementId: String,
    val senderId: String,
    val receiverId: String,
    val amount: Long,
    var sendStatus: Boolean = false,
    var receiveStatus: Boolean = false
)