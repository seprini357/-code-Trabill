package com.example.trabill.repository

import com.example.trabill.data.model.dao.UserDao
import com.example.trabill.data.model.User

class AuthRepository(private val userDao: UserDao) {

    // 회원가입: 성공 시 true, 이메일 중복 시 false
    suspend fun signUp(user: User): Boolean {
        val existingUser = userDao.getUserByEmail(user.email)
        return if (existingUser == null) {
            userDao.insertUser(user)
            true
        } else {
            false
        }
    }

    // 로그인: 성공 시 User 객체 반환, 실패 시 null
    suspend fun login(email: String, password: String): User? {
        val user = userDao.getUserByEmail(email)
        return if (user != null && user.password == password) {
            user
        } else {
            null
        }
    }
}
