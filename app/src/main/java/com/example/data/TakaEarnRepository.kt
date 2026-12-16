package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import kotlin.random.Random

class TakaEarnRepository(
    private val prefs: TakaEarnPreferences,
    private val dao: TakaEarnDao
) {
    private val _userPrefs = MutableStateFlow(prefs.ensureInitialized())
    val userPrefs: StateFlow<UserPreferencesSnapshot> = _userPrefs.asStateFlow()

    val earningHistory: Flow<List<EarningHistoryEntity>> = dao.observeEarningHistory()
    val totalCoinsGiven: Flow<Int> = dao.observeTotalCoinsGiven()
    val withdrawRequests: Flow<List<WithdrawRequestEntity>> = dao.observeWithdrawRequests()
    val adminNotices: Flow<List<AdminNoticeEntity>> = dao.observeAdminNotices()
    val appUsers: Flow<List<AppUserEntity>> = dao.observeUsers()

    suspend fun ensureSeededNotices() {
        if (dao.getNoticeCount() == 0) {
            val now = System.currentTimeMillis()
            val notices = listOf(
                AdminNoticeEntity(
                    title = "স্বাগতম Taka Earn BD-তে! (Earning Rules)",
                    message = "প্রতিদিন সর্বোচ্চ ১৫টি Ad (150 Coins = ৳1.50), Spin Wheel (5-20 Coins) এবং Daily Tasks করে দিনে সর্বোচ্চ 300 Coins (৳3.00) আয় করুন। 1000 Coins = 10 Taka.",
                    tag = "Important",
                    isPinned = true,
                    timestamp = now - 3600_000L
                ),
                AdminNoticeEntity(
                    title = "Payment & Withdraw Update (পেমেন্ট নিয়ম)",
                    message = "সর্বনিম্ন Withdraw: 100 Taka = 10,000 Coins (Mobile Recharge: GP, Banglalink, Robi, Airtel অথবা Cash: bKash, Nagad, Rocket)।",
                    tag = "Payment",
                    isPinned = true,
                    timestamp = now - 7200_000L
                ),
                AdminNoticeEntity(
                    title = "Income Update & Payment Proof (পেমেন্ট প্রুফ)",
                    message = "লাইভ পেমেন্ট প্রুফ এবং নতুন অফারের জন্য আমাদের অফিসিয়াল টেলিগ্রাম গ্রুপে (t.me/takaearnbd) জয়েন করুন।",
                    tag = "Update",
                    isPinned = false,
                    timestamp = now - 86_400_000L
                ),
                AdminNoticeEntity(
                    title = "Refer & Earn Big Bonus (রেফার বোনাস)",
                    message = "বন্ধুদের আপনার রেফার কোড শেয়ার করুন! রেফার করলে আপনি পাবেন +100 Coins এবং আপনার বন্ধু পাবে +50 Coins।",
                    tag = "Bonus",
                    isPinned = false,
                    timestamp = now - 172_800_000L
                )
            )
            dao.insertNotices(notices)
        }
        syncCurrentUserRecord()
    }

    suspend fun syncCurrentUserRecord() {
        val snap = prefs.getSnapshot()
        val existing = dao.getCurrentDeviceUser()
        if (existing == null) {
            dao.insertUser(
                AppUserEntity(
                    name = snap.userName,
                    phone = snap.userPhone,
                    email = snap.userEmail,
                    coins = snap.coins,
                    isBlocked = false,
                    isCurrentDeviceUser = true
                )
            )
        } else {
            dao.updateUser(
                existing.copy(
                    name = snap.userName,
                    phone = snap.userPhone,
                    email = snap.userEmail,
                    coins = snap.coins
                )
            )
        }
    }

    private suspend fun checkNotBlocked(): Result<Unit> {
        val current = dao.getCurrentDeviceUser()
        return if (current?.isBlocked == true) {
            Result.failure(IllegalStateException("আপনার অ্যাকাউন্টটি ব্লক করা হয়েছে। Admin-এর সাথে যোগাযোগ করুন।"))
        } else {
            Result.success(Unit)
        }
    }

    fun refreshSnapshot() {
        _userPrefs.value = prefs.getSnapshot()
    }

    suspend fun performDailyCheckIn(): Result<Int> {
        checkNotBlocked().onFailure { return Result.failure(it) }
        val result = prefs.markCheckedInToday()
        result.onSuccess { awarded ->
            dao.insertEarningHistory(
                EarningHistoryEntity(
                    title = "Daily Check-in Bonus",
                    sourceType = "CHECK_IN",
                    coinsEarned = awarded
                )
            )
            refreshSnapshot()
            syncCurrentUserRecord()
        }
        return result
    }

    suspend fun claimWatchAdReward(): Result<Int> {
        checkNotBlocked().onFailure { return Result.failure(it) }
        // ADMIN PROFIT LOGIC: 50% ad revenue to users, 50% admin profit from every ad
        val result = prefs.recordWatchAd()
        result.onSuccess { awarded ->
            dao.insertEarningHistory(
                EarningHistoryEntity(
                    title = "Rewarded Ad Watched",
                    sourceType = "WATCH_AD",
                    coinsEarned = awarded
                )
            )
            refreshSnapshot()
            syncCurrentUserRecord()
        }
        return result
    }

    suspend fun claimSpinPrize(prizeCoins: Int): Result<Int> {
        checkNotBlocked().onFailure { return Result.failure(it) }
        val result = prefs.recordSpin(prizeCoins)
        result.onSuccess { awarded ->
            dao.insertEarningHistory(
                EarningHistoryEntity(
                    title = "Spin Wheel Winner (+$awarded)",
                    sourceType = "SPIN",
                    coinsEarned = awarded
                )
            )
            refreshSnapshot()
            syncCurrentUserRecord()
        }
        return result
    }

    suspend fun completeFacebookTask(): Result<Int> {
        checkNotBlocked().onFailure { return Result.failure(it) }
        val result = prefs.markFacebookTaskDoneToday()
        result.onSuccess { awarded ->
            dao.insertEarningHistory(
                EarningHistoryEntity(
                    title = "Visited Facebook Page",
                    sourceType = "TASK_FB",
                    coinsEarned = awarded
                )
            )
            refreshSnapshot()
            syncCurrentUserRecord()
        }
        return result
    }

    suspend fun completeTelegramTask(): Result<Int> {
        checkNotBlocked().onFailure { return Result.failure(it) }
        val result = prefs.markTelegramTaskDoneToday()
        result.onSuccess { awarded ->
            dao.insertEarningHistory(
                EarningHistoryEntity(
                    title = "Joined Telegram Group",
                    sourceType = "TASK_TG",
                    coinsEarned = awarded
                )
            )
            refreshSnapshot()
            syncCurrentUserRecord()
        }
        return result
    }

    suspend fun applyReferCode(code: String): Result<Int> {
        checkNotBlocked().onFailure { return Result.failure(it) }
        val result = prefs.applyReferCode(code)
        if (result.isSuccess) {
            dao.insertEarningHistory(
                EarningHistoryEntity(
                    title = "New User Refer Bonus (${code.trim().uppercase(Locale.US)})",
                    sourceType = "REFER",
                    coinsEarned = EarningConstants.NEW_USER_REFER_BONUS_COINS
                )
            )
            refreshSnapshot()
            syncCurrentUserRecord()
        }
        return result
    }

    suspend fun submitWithdrawRequest(
        category: String,
        method: String,
        accountNumber: String,
        amountTaka: Int
    ): Result<WithdrawRequestEntity> {
        checkNotBlocked().onFailure { return Result.failure(it) }
        val minTaka = if (category == "MOBILE_RECHARGE") {
            EarningConstants.MIN_MOBILE_RECHARGE_TAKA
        } else {
            EarningConstants.MIN_CASH_WITHDRAW_TAKA
        }
        if (amountTaka < minTaka) {
            return Result.failure(IllegalArgumentException("Minimum withdraw is ৳$minTaka (${EarningConstants.takaToCoins(minTaka)} Coins)"))
        }
        val cleanNumber = accountNumber.trim().replace("-", "").replace(" ", "")
        if (!cleanNumber.matches(Regex("^01[3-9]\\d{8}$"))) {
            return Result.failure(IllegalArgumentException("সঠিক ১১ ডিজিটের মোবাইল নাম্বার দিন (01XXXXXXXXX)"))
        }
        val coinsRequired = EarningConstants.takaToCoins(amountTaka)
        val deducted = prefs.deductCoins(coinsRequired)
        if (!deducted) {
            return Result.failure(IllegalStateException("পর্যাপ্ত ব্যালেন্স নেই! প্রয়োজন $coinsRequired কয়েন (৳$amountTaka)"))
        }

        val currentSnap = prefs.getSnapshot()
        val refId = "TEB" + System.currentTimeMillis().toString().takeLast(6) + Random.nextInt(10, 99)
        val entity = WithdrawRequestEntity(
            userName = currentSnap.userName,
            category = category,
            method = method,
            accountNumber = cleanNumber,
            amountTaka = amountTaka,
            coinsDeducted = coinsRequired,
            status = "Pending",
            referenceId = refId
        )
        val insertedId = dao.insertWithdrawRequest(entity)
        refreshSnapshot()
        syncCurrentUserRecord()
        return Result.success(entity.copy(id = insertedId))
    }

    suspend fun refreshPendingWithdrawals() {
        // Withdraw request status is controlled by Admin (Approve / Reject)
        refreshSnapshot()
        syncCurrentUserRecord()
    }

    // ==================== ADMIN PANEL OPERATIONS ====================

    suspend fun approveWithdrawRequest(requestId: Long): Result<Unit> {
        val req = dao.getWithdrawRequestById(requestId)
            ?: return Result.failure(IllegalArgumentException("Withdraw request not found"))
        if (req.status == "Approved" || req.status == "Success") {
            return Result.failure(IllegalStateException("Request already approved"))
        }
        dao.updateWithdrawStatus(requestId, "Approved")
        return Result.success(Unit)
    }

    suspend fun rejectWithdrawRequest(requestId: Long): Result<Unit> {
        val req = dao.getWithdrawRequestById(requestId)
            ?: return Result.failure(IllegalArgumentException("Withdraw request not found"))
        if (req.status == "Rejected") {
            return Result.failure(IllegalStateException("Request already rejected"))
        }
        // Refund coins back to user if rejecting a pending request
        if (req.status == "Pending") {
            prefs.addCoins(req.coinsDeducted)
            refreshSnapshot()
            syncCurrentUserRecord()
        }
        dao.updateWithdrawStatus(requestId, "Rejected")
        return Result.success(Unit)
    }

    suspend fun sendAdminNotice(title: String, message: String): Result<Unit> {
        val cleanTitle = title.trim()
        val cleanMessage = message.trim()
        if (cleanTitle.isEmpty() || cleanMessage.isEmpty()) {
            return Result.failure(IllegalArgumentException("Title এবং Message উভয়ই লিখুন"))
        }
        dao.insertNotice(
            AdminNoticeEntity(
                title = cleanTitle,
                message = cleanMessage,
                tag = "Admin Notice",
                isPinned = true,
                timestamp = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    suspend fun toggleUserBlocked(userId: Long): Result<Boolean> {
        val user = dao.getUserById(userId)
            ?: return Result.failure(IllegalArgumentException("User not found"))
        val nextBlocked = !user.isBlocked
        dao.updateUserBlocked(userId, nextBlocked)
        return Result.success(nextBlocked)
    }

    suspend fun loginUser(name: String, phone: String, email: String, referCode: String) {
        val prevApplied = _userPrefs.value.appliedReferCode
        val snapshot = prefs.login(name, phone, email, referCode)
        if (prevApplied.isEmpty() && snapshot.appliedReferCode.isNotEmpty()) {
            dao.insertEarningHistory(
                EarningHistoryEntity(
                    title = "Welcome Refer Bonus (${snapshot.appliedReferCode})",
                    sourceType = "REFER",
                    coinsEarned = EarningConstants.NEW_USER_REFER_BONUS_COINS
                )
            )
        }
        refreshSnapshot()
        syncCurrentUserRecord()
    }

    fun logoutUser() {
        prefs.logout()
        refreshSnapshot()
    }
}
