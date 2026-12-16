package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TakaEarnDao {
    @Query("SELECT * FROM earning_history ORDER BY timestamp DESC LIMIT 50")
    fun observeEarningHistory(): Flow<List<EarningHistoryEntity>>

    @Query("SELECT COALESCE(SUM(coinsEarned), 0) FROM earning_history")
    fun observeTotalCoinsGiven(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEarningHistory(entry: EarningHistoryEntity)

    @Query("SELECT * FROM withdraw_requests ORDER BY timestamp DESC")
    fun observeWithdrawRequests(): Flow<List<WithdrawRequestEntity>>

    @Query("SELECT * FROM withdraw_requests WHERE id = :id LIMIT 1")
    suspend fun getWithdrawRequestById(id: Long): WithdrawRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWithdrawRequest(request: WithdrawRequestEntity): Long

    @Query("SELECT * FROM withdraw_requests WHERE status = 'Pending'")
    suspend fun getPendingWithdrawRequests(): List<WithdrawRequestEntity>

    @Query("UPDATE withdraw_requests SET status = :newStatus WHERE id = :id")
    suspend fun updateWithdrawStatus(id: Long, newStatus: String)

    @Query("SELECT * FROM admin_notices ORDER BY isPinned DESC, timestamp DESC")
    fun observeAdminNotices(): Flow<List<AdminNoticeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotices(notices: List<AdminNoticeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotice(notice: AdminNoticeEntity)

    @Query("SELECT COUNT(*) FROM admin_notices")
    suspend fun getNoticeCount(): Int

    @Query("SELECT * FROM app_users ORDER BY isCurrentDeviceUser DESC, createdAt DESC")
    fun observeUsers(): Flow<List<AppUserEntity>>

    @Query("SELECT * FROM app_users WHERE isCurrentDeviceUser = 1 LIMIT 1")
    suspend fun getCurrentDeviceUser(): AppUserEntity?

    @Query("SELECT * FROM app_users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Long): AppUserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: AppUserEntity): Long

    @Update
    suspend fun updateUser(user: AppUserEntity)

    @Query("UPDATE app_users SET isBlocked = :blocked WHERE id = :id")
    suspend fun updateUserBlocked(id: Long, blocked: Boolean)
}
