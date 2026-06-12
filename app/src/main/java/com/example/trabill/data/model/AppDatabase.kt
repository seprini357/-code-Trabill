package com.example.trabill.data.model

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.trabill.data.model.dao.ExpenseDao
import com.example.trabill.data.model.dao.GroupMemberDao
import com.example.trabill.data.model.dao.NotificationDao
import com.example.trabill.data.model.dao.PendingInvitationDao
import com.example.trabill.data.model.dao.TravelGroupDao
import com.example.trabill.data.model.dao.UserDao

@Database(entities = [User::class, TravelGroup::class, Expense::class, GroupMember::class, PendingInvitation::class, Notification::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun travelGroupDao(): TravelGroupDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun groupMemberDao(): GroupMemberDao
    abstract fun pendingInvitationDao(): PendingInvitationDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "trabill_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}