package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ComplaintEntity
import com.example.data.model.NotificationEntity
import com.example.data.model.TimelineEventEntity
import com.example.data.model.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun getUserByIdFlow(userId: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: String): UserEntity?

    @Query("SELECT * FROM users ORDER BY points DESC")
    fun getLeaderboardFlow(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("UPDATE users SET points = points + :pointsToCollect WHERE id = :userId")
    suspend fun addPoints(userId: String, pointsToCollect: Int)

    @Query("UPDATE users SET badges = :badgeList WHERE id = :userId")
    suspend fun updateBadges(userId: String, badgeList: String)

    @Query("UPDATE users SET accountStatus = :status WHERE id = :userId")
    suspend fun updateStatus(userId: String, status: String)
}

@Dao
interface ComplaintDao {
    @Query("SELECT * FROM complaints ORDER BY createdAt DESC")
    fun getAllComplaintsFlow(): Flow<List<ComplaintEntity>>

    @Query("SELECT * FROM complaints WHERE id = :id LIMIT 1")
    fun getComplaintByIdFlow(id: Int): Flow<ComplaintEntity?>

    @Query("SELECT * FROM complaints WHERE id = :id LIMIT 1")
    suspend fun getComplaintById(id: Int): ComplaintEntity?

    @Query("SELECT * FROM complaints WHERE reporterId = :reporterId ORDER BY createdAt DESC")
    fun getComplaintsByReporterFlow(reporterId: String): Flow<List<ComplaintEntity>>

    @Query("SELECT * FROM complaints WHERE assignedToId = :volunteerId ORDER BY createdAt DESC")
    fun getComplaintsByVolunteerFlow(volunteerId: String): Flow<List<ComplaintEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComplaint(complaint: ComplaintEntity): Long

    @Update
    suspend fun updateComplaint(complaint: ComplaintEntity)

    @Delete
    suspend fun deleteComplaint(complaint: ComplaintEntity)
}

@Dao
interface TimelineDao {
    @Query("SELECT * FROM timeline_events WHERE complaintId = :complaintId ORDER BY updatedAt ASC")
    fun getEventsByComplaintFlow(complaintId: Int): Flow<List<TimelineEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: TimelineEventEntity)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY createdAt DESC")
    fun getAllNotificationsFlow(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE isRead = 0")
    suspend fun markAllAsRead()
}
