package com.example.trabill.data.model.dao


import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.trabill.data.model.GroupMember
import com.example.trabill.data.model.User

@Dao
interface GroupMemberDao {    @Insert(onConflict = OnConflictStrategy.IGNORE)
suspend fun insert(groupMember: GroupMember)

    @Query("""
        SELECT users.* FROM users 
        INNER JOIN group_members ON users.email = group_members.userEmail 
        WHERE group_members.groupId = :groupId
    """)
    suspend fun getMembersForGroup(groupId: Int): List<User>
}