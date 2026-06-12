package com.example.trabill.data.model.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.trabill.data.model.TravelGroup

@Dao
interface TravelGroupDao {
    @Insert
    suspend fun insert(group: TravelGroup): Long

    // 내가 멤버로 포함된 모든 그룹을 가져오는 쿼리
    @Query("""
        SELECT * FROM travel_groups 
        WHERE groupId IN (SELECT groupId FROM group_members WHERE userEmail = :email)
    """)
    suspend fun getGroupsByEmail(email: String): List<TravelGroup>
}