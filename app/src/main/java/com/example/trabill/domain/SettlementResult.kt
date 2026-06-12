package com.example.trabill.domain

data class SettlementResult(
    val senderName: String,     // 보내는 사람
    val receiverName: String,   // 받는 사람
    val amount: Long,           // 금액
    val receiverAccount: String, // 받는 사람 계좌번호
    var isCompleted: Boolean = false
)