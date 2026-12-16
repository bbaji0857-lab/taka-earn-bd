package com.example

import android.content.SharedPreferences
import com.example.data.AdminNoticeEntity
import com.example.data.AppUserEntity
import com.example.data.EarningConstants
import com.example.data.EarningHistoryEntity
import com.example.data.TakaEarnDao
import com.example.data.TakaEarnPreferences
import com.example.data.TakaEarnRepository
import com.example.data.WithdrawRequestEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class InMemorySharedPreferences : SharedPreferences {
    private val data = mutableMapOf<String, Any?>()

    override fun getAll(): MutableMap<String, *> = data.toMutableMap()
    override fun getString(key: String?, defValue: String?): String? = (data[key] as? String) ?: defValue
    override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? = defValues
    override fun getInt(key: String?, defValue: Int): Int = (data[key] as? Int) ?: defValue
    override fun getLong(key: String?, defValue: Long): Long = (data[key] as? Long) ?: defValue
    override fun getFloat(key: String?, defValue: Float): Float = (data[key] as? Float) ?: defValue
    override fun getBoolean(key: String?, defValue: Boolean): Boolean = (data[key] as? Boolean) ?: defValue
    override fun contains(key: String?): Boolean = data.containsKey(key)
    override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
        private val pending = mutableMapOf<String, Any?>()
        private var clearRequested = false

        override fun putString(key: String?, value: String?) = apply { if (key != null) pending[key] = value }
        override fun putStringSet(key: String?, values: MutableSet<String>?) = apply { }
        override fun putInt(key: String?, value: Int) = apply { if (key != null) pending[key] = value }
        override fun putLong(key: String?, value: Long) = apply { if (key != null) pending[key] = value }
        override fun putFloat(key: String?, value: Float) = apply { if (key != null) pending[key] = value }
        override fun putBoolean(key: String?, value: Boolean) = apply { if (key != null) pending[key] = value }
        override fun remove(key: String?) = apply { if (key != null) pending[key] = null }
        override fun clear() = apply { clearRequested = true }
        override fun commit(): Boolean {
            apply()
            return true
        }
        override fun apply() {
            if (clearRequested) data.clear()
            for ((k, v) in pending) {
                if (v == null) data.remove(k) else data[k] = v
            }
        }
    }

    override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
    override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
}

private class FakeTakaEarnDao : TakaEarnDao {
    private val earningsFlow = MutableStateFlow<List<EarningHistoryEntity>>(emptyList())
    private val totalCoinsFlow = MutableStateFlow(0)
    private val withdrawsFlow = MutableStateFlow<List<WithdrawRequestEntity>>(emptyList())
    private val noticesFlow = MutableStateFlow<List<AdminNoticeEntity>>(emptyList())
    private val usersFlow = MutableStateFlow<List<AppUserEntity>>(emptyList())
    private var nextId = 1L

    override fun observeEarningHistory(): Flow<List<EarningHistoryEntity>> = earningsFlow
    override fun observeTotalCoinsGiven(): Flow<Int> = totalCoinsFlow
    override suspend fun insertEarningHistory(entry: EarningHistoryEntity) {
        val item = if (entry.id == 0L) entry.copy(id = nextId++) else entry
        earningsFlow.value = listOf(item) + earningsFlow.value
        totalCoinsFlow.value = earningsFlow.value.sumOf { it.coinsEarned }
    }

    override fun observeWithdrawRequests(): Flow<List<WithdrawRequestEntity>> = withdrawsFlow
    override suspend fun getWithdrawRequestById(id: Long): WithdrawRequestEntity? =
        withdrawsFlow.value.firstOrNull { it.id == id }

    override suspend fun insertWithdrawRequest(request: WithdrawRequestEntity): Long {
        val item = if (request.id == 0L) request.copy(id = nextId++) else request
        withdrawsFlow.value = listOf(item) + withdrawsFlow.value
        return item.id
    }

    override suspend fun getPendingWithdrawRequests(): List<WithdrawRequestEntity> =
        withdrawsFlow.value.filter { it.status == "Pending" }

    override suspend fun updateWithdrawStatus(id: Long, newStatus: String) {
        withdrawsFlow.value = withdrawsFlow.value.map {
            if (it.id == id) it.copy(status = newStatus) else it
        }
    }

    override fun observeAdminNotices(): Flow<List<AdminNoticeEntity>> = noticesFlow
    override suspend fun insertNotices(notices: List<AdminNoticeEntity>) {
        noticesFlow.value = notices
    }

    override suspend fun insertNotice(notice: AdminNoticeEntity) {
        val item = if (notice.id == 0L) notice.copy(id = nextId++) else notice
        noticesFlow.value = listOf(item) + noticesFlow.value
    }

    override suspend fun getNoticeCount(): Int = noticesFlow.value.size

    override fun observeUsers(): Flow<List<AppUserEntity>> = usersFlow
    override suspend fun getCurrentDeviceUser(): AppUserEntity? =
        usersFlow.value.firstOrNull { it.isCurrentDeviceUser }

    override suspend fun getUserById(id: Long): AppUserEntity? =
        usersFlow.value.firstOrNull { it.id == id }

    override suspend fun insertUser(user: AppUserEntity): Long {
        val id = if (user.id == 0L) nextId++ else user.id
        val item = user.copy(id = id)
        usersFlow.value = usersFlow.value + item
        return id
    }

    override suspend fun updateUser(user: AppUserEntity) {
        usersFlow.value = usersFlow.value.map { if (it.id == user.id) user else it }
    }

    override suspend fun updateUserBlocked(id: Long, blocked: Boolean) {
        usersFlow.value = usersFlow.value.map { if (it.id == id) it.copy(isBlocked = blocked) else it }
    }
}

class TakaEarnRepositoryTest {

    private lateinit var prefs: TakaEarnPreferences
    private lateinit var repository: TakaEarnRepository

    @Before
    fun setup() {
        prefs = TakaEarnPreferences(InMemorySharedPreferences())
        repository = TakaEarnRepository(prefs, FakeTakaEarnDao())
    }

    @Test
    fun constants_matchAdminProfitModel() {
        assertEquals(50, EarningConstants.ADMIN_PROFIT_SHARE_PERCENT)
        assertEquals(50, EarningConstants.USER_REVENUE_SHARE_PERCENT)
        assertEquals(10.0, EarningConstants.coinsToTaka(1000), 0.001)
        assertEquals(1.5, EarningConstants.coinsToTaka(150), 0.001)
        assertEquals(3.0, EarningConstants.coinsToTaka(300), 0.001)
        assertEquals(10_000, EarningConstants.takaToCoins(100))
        assertTrue(EarningConstants.SPIN_WHEEL_SEGMENTS.all { it in 5..20 })
    }

    @Test
    fun adsLimit15PerDay_andDailyMax300CoinsEnforced() = runTest {
        // Watch 15 rewarded ads = 150 coins = 1.50 Taka
        repeat(15) {
            assertTrue(repository.claimWatchAdReward().isSuccess)
        }
        assertEquals(150, repository.userPrefs.value.coins)
        assertEquals(0, repository.userPrefs.value.adsRemainingToday)
        assertEquals(1.5, EarningConstants.coinsToTaka(repository.userPrefs.value.coins), 0.001)

        // 16th ad on the same day fails
        assertTrue(repository.claimWatchAdReward().isFailure)

        // Spin 5 times at 20 coins = +100 coins (total 250)
        repeat(5) {
            assertTrue(repository.claimSpinPrize(20).isSuccess)
        }
        assertEquals(250, repository.userPrefs.value.coins)

        // Daily Check-in (+20 -> 270) and FB Task (+50 -> capped at 300 max/day)
        assertTrue(repository.performDailyCheckIn().isSuccess)
        assertEquals(270, repository.userPrefs.value.coins)

        val fb = repository.completeFacebookTask()
        assertTrue(fb.isSuccess)
        assertEquals(30, fb.getOrNull())
        assertEquals(300, repository.userPrefs.value.coins)
        assertEquals(0, repository.userPrefs.value.dailyCoinsRemaining)

        // Further earning on the same day is blocked
        assertTrue(repository.completeTelegramTask().isFailure)
    }

    @Test
    fun withdraw_requiresMinimum100Taka_10000Coins_andDecreasesBalance() = runTest {
        prefs.addCoins(12_000) // 120 Taka
        repository.refreshSnapshot()

        // Below 100 Taka fails for both Mobile Recharge and Cash Withdraw
        assertTrue(repository.submitWithdrawRequest("MOBILE_RECHARGE", "Grameenphone", "01712345678", 50).isFailure)
        assertTrue(repository.submitWithdrawRequest("CASH_WITHDRAW", "bKash", "01712345678", 90).isFailure)

        // Valid 100 Taka (10,000 coins) succeeds and deducts 10,000 coins
        val cash = repository.submitWithdrawRequest("CASH_WITHDRAW", "bKash", "01712345678", 100)
        assertTrue(cash.isSuccess)
        assertEquals(2000, repository.userPrefs.value.coins)
        assertEquals(20.0, EarningConstants.coinsToTaka(repository.userPrefs.value.coins), 0.001)

        val history = repository.withdrawRequests.first()
        assertEquals(1, history.size)
        assertEquals(10_000, history.first().coinsDeducted)
        assertEquals("Pending", history.first().status)
    }

    @Test
    fun adminPanel_approveRejectNoticeAndBlockUser() = runTest {
        repository.ensureSeededNotices()
        prefs.addCoins(25_000)
        repository.refreshSnapshot()
        repository.syncCurrentUserRecord()

        // Submit two withdraw requests
        val req1 = repository.submitWithdrawRequest("CASH_WITHDRAW", "bKash", "01712345678", 100).getOrThrow()
        val req2 = repository.submitWithdrawRequest("CASH_WITHDRAW", "Nagad", "01812345678", 100).getOrThrow()
        assertEquals(5000, repository.userPrefs.value.coins)

        // Approve req1 -> Approved
        assertTrue(repository.approveWithdrawRequest(req1.id).isSuccess)
        // Reject req2 -> Rejected & refunds 10,000 coins
        assertTrue(repository.rejectWithdrawRequest(req2.id).isSuccess)
        assertEquals(15_000, repository.userPrefs.value.coins)

        val requests = repository.withdrawRequests.first()
        assertEquals("Approved", requests.first { it.id == req1.id }.status)
        assertEquals("Rejected", requests.first { it.id == req2.id }.status)

        // Send Admin Notice -> appears at top of notices
        assertTrue(repository.sendAdminNotice("Live Notice", "Payment sent!").isSuccess)
        val notices = repository.adminNotices.first()
        assertEquals("Live Notice", notices.first().title)

        // Block user -> blocks earning actions; Unblock -> restores earning
        val user = repository.appUsers.first().first()
        assertTrue(repository.toggleUserBlocked(user.id).getOrThrow())
        assertTrue(repository.performDailyCheckIn().isFailure)

        assertEquals(false, repository.toggleUserBlocked(user.id).getOrThrow())
        assertTrue(repository.performDailyCheckIn().isSuccess)
    }
}
