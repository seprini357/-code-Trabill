package com.example.trabill.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val expenseId: Int = 0,
    val groupId: Int,           // 어떤 여행 그룹의 지출인지
    val payerId: String,        // 결제자
    val amount: Long,           // 결제 금액
    val memo: String,           // 메모
    val imageUri: String?,      // 증빙 자료(이미지 경로)
    val createdAt: Long = System.currentTimeMillis() // 생성 시간
)
