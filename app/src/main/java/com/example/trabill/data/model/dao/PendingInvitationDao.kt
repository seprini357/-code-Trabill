package com.example.trabill.data.model.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.trabill.data.model.PendingInvitation

@Dao
interface PendingInvitationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(invitation: PendingInvitation)

    @Query("SELECT * FROM pending_invitations WHERE inviteeEmail = :email AND inviteCode = :code LIMIT 1")
    suspend fun getInvitation(email: String, code: String): PendingInvitation?

    @Delete
    suspend fun delete(invitation: PendingInvitation)
}