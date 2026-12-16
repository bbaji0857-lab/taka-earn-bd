package com.example.ui

import android.app.Activity
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminNoticeEntity
import com.example.data.AppUserEntity
import com.example.data.EarningConstants
import com.example.data.EarningHistoryEntity
import com.example.data.TakaEarnDatabase
import com.example.data.TakaEarnPreferences
import com.example.data.TakaEarnRepository
import com.example.data.UserPreferencesSnapshot
import com.example.data.WithdrawRequestEntity
import com.example.ui.ads.AdMobManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TakaEarnUiState(
    val user: UserPreferencesSnapshot,
    val takaBalance: Double = 0.0,
    val earningHistory: List<EarningHistoryEntity> = emptyList(),
    val withdrawRequests: List<WithdrawRequestEntity> = emptyList(),
    val adminNotices: List<AdminNoticeEntity> = emptyList(),
    val appUsers: List<AppUserEntity> = emptyList(),
    val totalCoinsGiven: Int = 0
) {
    val latestPinnedNotice: AdminNoticeEntity?
        get() = adminNotices.firstOrNull { it.isPinned } ?: adminNotices.firstOrNull()
}

sealed interface WithdrawSubmitState {
    data object Idle : WithdrawSubmitState
    data object Submitting : WithdrawSubmitState
    data class Success(val request: WithdrawRequestEntity) : WithdrawSubmitState
    data class Error(val message: String) : WithdrawSubmitState
}

class TakaEarnViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = TakaEarnPreferences(application)
    private val dao = TakaEarnDatabase.getInstance(application).takaEarnDao()
    private val repository = TakaEarnRepository(prefs, dao)
    val adMobManager = AdMobManager(application.applicationContext)

    val uiState: StateFlow<TakaEarnUiState> = combine(
        repository.userPrefs,
        repository.earningHistory,
        repository.withdrawRequests,
        repository.adminNotices,
        repository.appUsers,
        repository.totalCoinsGiven
    ) { values ->
        val user = values[0] as UserPreferencesSnapshot
        @Suppress("UNCHECKED_CAST")
        val earnings = values[1] as List<EarningHistoryEntity>
        @Suppress("UNCHECKED_CAST")
        val withdraws = values[2] as List<WithdrawRequestEntity>
        @Suppress("UNCHECKED_CAST")
        val notices = values[3] as List<AdminNoticeEntity>
        @Suppress("UNCHECKED_CAST")
        val users = values[4] as List<AppUserEntity>
        val coinsGiven = values[5] as Int

        TakaEarnUiState(
            user = user,
            takaBalance = EarningConstants.coinsToTaka(user.coins),
            earningHistory = earnings,
            withdrawRequests = withdraws,
            adminNotices = notices,
            appUsers = users,
            totalCoinsGiven = maxOf(coinsGiven, users.sumOf { it.coins })
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TakaEarnUiState(user = prefs.ensureInitialized())
    )

    private val _withdrawState = MutableStateFlow<WithdrawSubmitState>(WithdrawSubmitState.Idle)
    val withdrawState: StateFlow<WithdrawSubmitState> = _withdrawState.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _showSponsoredAdFallback = MutableStateFlow(false)
    val showSponsoredAdFallback: StateFlow<Boolean> = _showSponsoredAdFallback.asStateFlow()

    private val _isLoadingAd = MutableStateFlow(false)
    val isLoadingAd: StateFlow<Boolean> = _isLoadingAd.asStateFlow()

    private val _isAdminLoggedIn = MutableStateFlow(false)
    val isAdminLoggedIn: StateFlow<Boolean> = _isAdminLoggedIn.asStateFlow()

    init {
        adMobManager.initialize()
        viewModelScope.launch {
            repository.ensureSeededNotices()
            repository.refreshPendingWithdrawals()
        }
    }

    fun clearToastMessage() {
        _toastMessage.value = null
    }

    fun showMessage(message: String) {
        _toastMessage.value = message
    }

    fun performDailyCheckIn() {
        viewModelScope.launch {
            repository.performDailyCheckIn()
                .onSuccess { coins ->
                    _toastMessage.value = "Daily Check-in সফল! +$coins Coins যোগ হয়েছে।"
                }
                .onFailure { err ->
                    _toastMessage.value = err.message ?: "Already checked in today"
                }
        }
    }

    fun watchRewardedAd(activity: Activity?) {
        val user = uiState.value.user
        val currentUserEntity = uiState.value.appUsers.firstOrNull { it.isCurrentDeviceUser }
        if (currentUserEntity?.isBlocked == true) {
            _toastMessage.value = "আপনার অ্যাকাউন্টটি ব্লক করা হয়েছে। Admin-এর সাথে যোগাযোগ করুন।"
            return
        }
        if (user.adsRemainingToday <= 0) {
            _toastMessage.value = "আজকের ১৫টি বিজ্ঞাপন দেখা সম্পন্ন (15/15 Ads = 150 Coins)!"
            return
        }
        if (user.dailyCoinsRemaining <= 0) {
            _toastMessage.value = "আজকের সর্বোচ্চ আয় 300 Coins (৳3.00) পূর্ণ হয়েছে!"
            return
        }
        _isLoadingAd.value = true
        adMobManager.showRewarded(
            activity = activity,
            onUserEarnedReward = {
                _isLoadingAd.value = false
                grantWatchAdCoins()
            },
            onAdUnavailable = {
                _isLoadingAd.value = false
                _showSponsoredAdFallback.value = true
            }
        )
    }

    fun dismissSponsoredAdFallback(rewardEarned: Boolean) {
        _showSponsoredAdFallback.value = false
        if (rewardEarned) {
            grantWatchAdCoins()
        }
    }

    private fun grantWatchAdCoins() {
        viewModelScope.launch {
            repository.claimWatchAdReward()
                .onSuccess { coins ->
                    val taka = EarningConstants.coinsToTaka(coins)
                    _toastMessage.value = "Ad দেখা সম্পন্ন! +$coins Coins (৳${String.format(java.util.Locale.US, "%.2f", taka)}) যোগ হয়েছে।"
                }
                .onFailure { err ->
                    _toastMessage.value = err.message ?: "Daily ad limit reached"
                }
        }
    }

    fun claimSpinPrize(prizeCoins: Int, activity: Activity?) {
        viewModelScope.launch {
            repository.claimSpinPrize(prizeCoins)
                .onSuccess { awarded ->
                    if (awarded < prizeCoins) {
                        _toastMessage.value = "Daily max 300 Coins limit! +$awarded Coins যোগ হয়েছে।"
                    }
                    adMobManager.showInterstitial(activity)
                }
                .onFailure { err ->
                    _toastMessage.value = err.message ?: "Daily limit reached"
                }
        }
    }

    fun completeFacebookTask(activity: Activity?) {
        viewModelScope.launch {
            repository.completeFacebookTask()
                .onSuccess { coins ->
                    _toastMessage.value = "Facebook Page টাস্ক সম্পন্ন! +$coins Coins পেয়েছেন।"
                    adMobManager.showInterstitial(activity)
                }
                .onFailure { err ->
                    _toastMessage.value = err.message ?: "Task already completed today"
                }
        }
    }

    fun completeTelegramTask(activity: Activity?) {
        viewModelScope.launch {
            repository.completeTelegramTask()
                .onSuccess { coins ->
                    _toastMessage.value = "Telegram Group টাস্ক সম্পন্ন! +$coins Coins পেয়েছেন।"
                    adMobManager.showInterstitial(activity)
                }
                .onFailure { err ->
                    _toastMessage.value = err.message ?: "Task already completed today"
                }
        }
    }

    fun applyFriendReferCode(code: String) {
        viewModelScope.launch {
            repository.applyReferCode(code)
                .onSuccess { bonus ->
                    _toastMessage.value = "Refer Bonus সফল! +$bonus Coins যোগ হয়েছে।"
                }
                .onFailure { err ->
                    _toastMessage.value = err.message ?: "Invalid refer code"
                }
        }
    }

    fun submitWithdraw(
        category: String,
        method: String,
        accountNumber: String,
        amountTaka: Int
    ) {
        viewModelScope.launch {
            _withdrawState.value = WithdrawSubmitState.Submitting
            repository.submitWithdrawRequest(category, method, accountNumber, amountTaka)
                .onSuccess { request ->
                    _withdrawState.value = WithdrawSubmitState.Success(request)
                }
                .onFailure { err ->
                    _withdrawState.value = WithdrawSubmitState.Error(
                        err.message ?: "Withdraw request failed"
                    )
                }
        }
    }

    fun resetWithdrawState() {
        _withdrawState.value = WithdrawSubmitState.Idle
    }

    fun refreshWithdrawStatuses() {
        viewModelScope.launch {
            repository.refreshPendingWithdrawals()
            _toastMessage.value = "Withdraw status আপডেট করা হয়েছে।"
        }
    }

    fun loginUser(name: String, phone: String, email: String, referCode: String) {
        viewModelScope.launch {
            repository.loginUser(name, phone, email, referCode)
            _toastMessage.value = "স্বাগতম ${name.trim()}!"
        }
    }

    fun logoutUser() {
        repository.logoutUser()
    }

    // ==================== ADMIN PANEL ACTIONS ====================

    fun loginAdmin(email: String, password: String): Result<Unit> {
        return if (email.trim().equals("admin@takaearnbd.com", ignoreCase = true) && password == "admin123") {
            _isAdminLoggedIn.value = true
            _toastMessage.value = "Admin Login Successful!"
            Result.success(Unit)
        } else {
            Result.failure(IllegalArgumentException("Invalid Admin Email or Password"))
        }
    }

    fun logoutAdmin() {
        _isAdminLoggedIn.value = false
        _toastMessage.value = "Admin logged out"
    }

    fun approveWithdrawRequest(requestId: Long) {
        viewModelScope.launch {
            repository.approveWithdrawRequest(requestId)
                .onSuccess { _toastMessage.value = "Withdraw request approved!" }
                .onFailure { err -> _toastMessage.value = err.message ?: "Failed to approve" }
        }
    }

    fun rejectWithdrawRequest(requestId: Long) {
        viewModelScope.launch {
            repository.rejectWithdrawRequest(requestId)
                .onSuccess { _toastMessage.value = "Withdraw request rejected & coins refunded." }
                .onFailure { err -> _toastMessage.value = err.message ?: "Failed to reject" }
        }
    }

    fun sendAdminNotice(title: String, message: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.sendAdminNotice(title, message)
                .onSuccess {
                    _toastMessage.value = "Notice sent! It is now visible on User Home page."
                    onSuccess()
                }
                .onFailure { err ->
                    _toastMessage.value = err.message ?: "Failed to send notice"
                }
        }
    }

    fun toggleUserBlocked(userId: Long) {
        viewModelScope.launch {
            repository.toggleUserBlocked(userId)
                .onSuccess { blocked ->
                    _toastMessage.value = if (blocked) "User blocked." else "User unblocked."
                }
                .onFailure { err ->
                    _toastMessage.value = err.message ?: "Action failed"
                }
        }
    }
}
