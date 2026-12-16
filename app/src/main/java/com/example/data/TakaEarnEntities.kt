package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "earning_history")
data class EarningHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val sourceType: String, // "WATCH_AD", "SPIN", "CHECK_IN", "TASK_FB", "TASK_TG", "REFER"
    val coinsEarned: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "withdraw_requests")
data class WithdrawRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userName: String = "Rahim Uddin",
    val category: String, // "MOBILE_RECHARGE" or "CASH_WITHDRAW"
    val method: String, // Grameenphone, Banglalink, Robi, Airtel, bKash, Nagad, Rocket
    val accountNumber: String,
    val amountTaka: Int,
    val coinsDeducted: Int,
    val status: String, // "Pending", "Approved", "Success", "Rejected"
    val referenceId: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "admin_notices")
data class AdminNoticeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val tag: String, // "Important", "Payment", "Bonus", "Update", "Admin Notice"
    val isPinned: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_users")
data class AppUserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val email: String,
    val coins: Int,
    val isBlocked: Boolean = false,
    val isCurrentDeviceUser: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
