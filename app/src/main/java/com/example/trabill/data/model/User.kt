package com.example.trabill.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val email: String,
    val nickname: String,
    val password: String,
    val accountNumber: String
)