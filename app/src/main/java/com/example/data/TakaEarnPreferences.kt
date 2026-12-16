package com.example.data

import android.content.Context
import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

data class UserPreferencesSnapshot(
    val coins: Int,
    val isLoggedIn: Boolean,
    val userName: String,
    val userPhone: String,
    val userEmail: String,
    val myReferCode: String,
    val appliedReferCode: String,
    val referralCount: Int,
    val checkedInToday: Boolean,
    val spinsUsedToday: Int,
    val spinsRemainingToday: Int,
    val adsWatchedToday: Int,
    val adsRemainingToday: Int,
    val coinsEarnedToday: Int,
    val dailyCoinsRemaining: Int,
    val facebookTaskDoneToday: Boolean,
    val telegramTaskDoneToday: Boolean,
    val adsWatchedCount: Int,
    val totalSpinsCount: Int
)

class TakaEarnPreferences(
    private val prefs: SharedPreferences
) {
    constructor(context: Context) : this(
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    )

    private fun todayKey(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    fun ensureInitialized(): UserPreferencesSnapshot {
        if (!prefs.contains(KEY_MY_REFER_CODE)) {
            val generatedCode = "TAKA" + Random.nextInt(1000, 9999)
            prefs.edit()
                .putInt(KEY_COINS, 0)
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .putString(KEY_USER_NAME, "Rahim Uddin")
                .putString(KEY_USER_PHONE, "01712345678")
                .putString(KEY_USER_EMAIL, "rahim.bd@example.com")
                .putString(KEY_MY_REFER_CODE, generatedCode)
                .putString(KEY_APPLIED_REFER_CODE, "")
                .putInt(KEY_REFERRAL_COUNT, 0)
                .putInt(KEY_ADS_WATCHED, 0)
                .putInt(KEY_TOTAL_SPINS, 0)
                .putInt(KEY_ADS_WATCHED_TODAY, 0)
                .putInt(KEY_COINS_EARNED_TODAY, 0)
                .apply()
        }
        return getSnapshot()
    }

    private fun resetDailyCountersIfNeeded(today: String) {
        val editor = prefs.edit()
        var changed = false
        if (prefs.getString(KEY_SPIN_DATE, "") != today) {
            editor.putString(KEY_SPIN_DATE, today).putInt(KEY_SPINS_USED_TODAY, 0)
            changed = true
        }
        if (prefs.getString(KEY_ADS_DATE, "") != today) {
            editor.putString(KEY_ADS_DATE, today).putInt(KEY_ADS_WATCHED_TODAY, 0)
            changed = true
        }
        if (prefs.getString(KEY_DAILY_EARNING_DATE, "") != today) {
            editor.putString(KEY_DAILY_EARNING_DATE, today).putInt(KEY_COINS_EARNED_TODAY, 0)
            changed = true
        }
        if (changed) editor.apply()
    }

    fun getSnapshot(): UserPreferencesSnapshot {
        val today = todayKey()
        resetDailyCountersIfNeeded(today)

        val spinsUsed = prefs.getInt(KEY_SPINS_USED_TODAY, 0)
        val remainingSpins = (EarningConstants.MAX_SPINS_PER_DAY - spinsUsed).coerceAtLeast(0)

        val adsToday = prefs.getInt(KEY_ADS_WATCHED_TODAY, 0)
        val remainingAds = (EarningConstants.MAX_ADS_PER_DAY - adsToday).coerceAtLeast(0)

        val coinsToday = prefs.getInt(KEY_COINS_EARNED_TODAY, 0)
        val remainingDailyCoins = (EarningConstants.DAILY_MAX_EARNING_COINS - coinsToday).coerceAtLeast(0)

        return UserPreferencesSnapshot(
            coins = prefs.getInt(KEY_COINS, 0),
            isLoggedIn = prefs.getBoolean(KEY_IS_LOGGED_IN, true),
            userName = prefs.getString(KEY_USER_NAME, "Rahim Uddin") ?: "Rahim Uddin",
            userPhone = prefs.getString(KEY_USER_PHONE, "01712345678") ?: "01712345678",
            userEmail = prefs.getString(KEY_USER_EMAIL, "rahim.bd@example.com") ?: "rahim.bd@example.com",
            myReferCode = prefs.getString(KEY_MY_REFER_CODE, "TAKA2026") ?: "TAKA2026",
            appliedReferCode = prefs.getString(KEY_APPLIED_REFER_CODE, "") ?: "",
            referralCount = prefs.getInt(KEY_REFERRAL_COUNT, 0),
            checkedInToday = prefs.getString(KEY_CHECKIN_DATE, "") == today,
            spinsUsedToday = spinsUsed,
            spinsRemainingToday = remainingSpins,
            adsWatchedToday = adsToday,
            adsRemainingToday = remainingAds,
            coinsEarnedToday = coinsToday,
            dailyCoinsRemaining = remainingDailyCoins,
            facebookTaskDoneToday = prefs.getString(KEY_TASK_FB_DATE, "") == today,
            telegramTaskDoneToday = prefs.getString(KEY_TASK_TG_DATE, "") == today,
            adsWatchedCount = prefs.getInt(KEY_ADS_WATCHED, 0),
            totalSpinsCount = prefs.getInt(KEY_TOTAL_SPINS, 0)
        )
    }

    fun addCoins(amount: Int): UserPreferencesSnapshot {
        val updated = (prefs.getInt(KEY_COINS, 0) + amount).coerceAtLeast(0)
        prefs.edit().putInt(KEY_COINS, updated).apply()
        return getSnapshot()
    }

    /**
     * Enforces the Daily Max Earning cap (300 Coins = ৳3.00 per day).
     * Returns the actual number of coins awarded (0 if daily limit reached).
     */
    private fun awardDailyCappedCoins(requestedAmount: Int): Int {
        val today = todayKey()
        resetDailyCountersIfNeeded(today)
        val earnedToday = prefs.getInt(KEY_COINS_EARNED_TODAY, 0)
        val remaining = (EarningConstants.DAILY_MAX_EARNING_COINS - earnedToday).coerceAtLeast(0)
        if (remaining <= 0) return 0

        val awarded = requestedAmount.coerceAtMost(remaining)
        val newTotalCoins = (prefs.getInt(KEY_COINS, 0) + awarded).coerceAtLeast(0)
        prefs.edit()
            .putString(KEY_DAILY_EARNING_DATE, today)
            .putInt(KEY_COINS_EARNED_TODAY, earnedToday + awarded)
            .putInt(KEY_COINS, newTotalCoins)
            .apply()
        return awarded
    }

    fun deductCoins(amount: Int): Boolean {
        val current = prefs.getInt(KEY_COINS, 0)
        if (current < amount) return false
        prefs.edit().putInt(KEY_COINS, current - amount).apply()
        return true
    }

    fun markCheckedInToday(): Result<Int> {
        val today = todayKey()
        if (prefs.getString(KEY_CHECKIN_DATE, "") == today) {
            return Result.failure(IllegalStateException("আজকের Daily Check-in বোনাস নেওয়া হয়ে গেছে!"))
        }
        val awarded = awardDailyCappedCoins(EarningConstants.DAILY_CHECKIN_COINS)
        if (awarded <= 0) {
            return Result.failure(IllegalStateException("আজকের সর্বোচ্চ আয় 300 Coins (৳3.00) পূর্ণ হয়েছে!"))
        }
        prefs.edit().putString(KEY_CHECKIN_DATE, today).apply()
        return Result.success(awarded)
    }

    fun recordWatchAd(): Result<Int> {
        val today = todayKey()
        resetDailyCountersIfNeeded(today)
        val adsToday = prefs.getInt(KEY_ADS_WATCHED_TODAY, 0)
        if (adsToday >= EarningConstants.MAX_ADS_PER_DAY) {
            return Result.failure(IllegalStateException("আজকের ১৫টি বিজ্ঞাপন দেখা সম্পন্ন হয়েছে (15/15 Ads = 150 Coins)!"))
        }
        val awarded = awardDailyCappedCoins(EarningConstants.WATCH_AD_COINS)
        if (awarded <= 0) {
            return Result.failure(IllegalStateException("আজকের সর্বোচ্চ আয় 300 Coins (৳3.00) পূর্ণ হয়েছে!"))
        }
        val totalAds = prefs.getInt(KEY_ADS_WATCHED, 0)
        prefs.edit()
            .putString(KEY_ADS_DATE, today)
            .putInt(KEY_ADS_WATCHED_TODAY, adsToday + 1)
            .putInt(KEY_ADS_WATCHED, totalAds + 1)
            .apply()
        return Result.success(awarded)
    }

    fun recordSpin(prizeCoins: Int): Result<Int> {
        val today = todayKey()
        resetDailyCountersIfNeeded(today)
        val used = prefs.getInt(KEY_SPINS_USED_TODAY, 0)
        if (used >= EarningConstants.MAX_SPINS_PER_DAY) {
            return Result.failure(IllegalStateException("আজকের ৫টি স্পিন শেষ! আগামীকাল আবার চেষ্টা করুন।"))
        }
        val awarded = awardDailyCappedCoins(prizeCoins)
        if (awarded <= 0) {
            return Result.failure(IllegalStateException("আজকের সর্বোচ্চ আয় 300 Coins (৳3.00) পূর্ণ হয়েছে!"))
        }
        val totalSpins = prefs.getInt(KEY_TOTAL_SPINS, 0)
        prefs.edit()
            .putString(KEY_SPIN_DATE, today)
            .putInt(KEY_SPINS_USED_TODAY, used + 1)
            .putInt(KEY_TOTAL_SPINS, totalSpins + 1)
            .apply()
        return Result.success(awarded)
    }

    fun markFacebookTaskDoneToday(): Result<Int> {
        val today = todayKey()
        if (prefs.getString(KEY_TASK_FB_DATE, "") == today) {
            return Result.failure(IllegalStateException("আজকের Facebook টাস্ক সম্পন্ন হয়েছে!"))
        }
        val awarded = awardDailyCappedCoins(EarningConstants.DAILY_TASK_FACEBOOK_COINS)
        if (awarded <= 0) {
            return Result.failure(IllegalStateException("আজকের সর্বোচ্চ আয় 300 Coins (৳3.00) পূর্ণ হয়েছে!"))
        }
        prefs.edit().putString(KEY_TASK_FB_DATE, today).apply()
        return Result.success(awarded)
    }

    fun markTelegramTaskDoneToday(): Result<Int> {
        val today = todayKey()
        if (prefs.getString(KEY_TASK_TG_DATE, "") == today) {
            return Result.failure(IllegalStateException("আজকের Telegram টাস্ক সম্পন্ন হয়েছে!"))
        }
        val awarded = awardDailyCappedCoins(EarningConstants.DAILY_TASK_TELEGRAM_COINS)
        if (awarded <= 0) {
            return Result.failure(IllegalStateException("আজকের সর্বোচ্চ আয় 300 Coins (৳3.00) পূর্ণ হয়েছে!"))
        }
        prefs.edit().putString(KEY_TASK_TG_DATE, today).apply()
        return Result.success(awarded)
    }

    fun applyReferCode(code: String): Result<Int> {
        val normalized = code.trim().uppercase(Locale.US)
        val myCode = prefs.getString(KEY_MY_REFER_CODE, "") ?: ""
        val alreadyApplied = prefs.getString(KEY_APPLIED_REFER_CODE, "") ?: ""
        if (alreadyApplied.isNotEmpty()) {
            return Result.failure(IllegalStateException("Refer bonus already claimed ($alreadyApplied)"))
        }
        if (normalized.length < 4) {
            return Result.failure(IllegalArgumentException("Enter a valid refer code (e.g. TAKA50)"))
        }
        if (normalized == myCode) {
            return Result.failure(IllegalArgumentException("You cannot use your own refer code"))
        }
        prefs.edit().putString(KEY_APPLIED_REFER_CODE, normalized).apply()
        addCoins(EarningConstants.NEW_USER_REFER_BONUS_COINS)
        return Result.success(EarningConstants.NEW_USER_REFER_BONUS_COINS)
    }

    fun login(name: String, phone: String, email: String, optionalReferCode: String): UserPreferencesSnapshot {
        val editor = prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putString(KEY_USER_NAME, name.trim())
            .putString(KEY_USER_PHONE, phone.trim())
            .putString(KEY_USER_EMAIL, email.trim())
        if (!prefs.contains(KEY_MY_REFER_CODE)) {
            editor.putString(KEY_MY_REFER_CODE, "TAKA" + Random.nextInt(1000, 9999))
        }
        editor.apply()

        val cleanedRefer = optionalReferCode.trim()
        if (cleanedRefer.isNotEmpty()) {
            applyReferCode(cleanedRefer)
        }
        return getSnapshot()
    }

    fun logout(): UserPreferencesSnapshot {
        prefs.edit().putBoolean(KEY_IS_LOGGED_IN, false).apply()
        return getSnapshot()
    }

    companion object {
        private const val PREFS_NAME = "taka_earn_bd_prefs"
        private const val KEY_COINS = "coins"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_PHONE = "user_phone"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_MY_REFER_CODE = "my_refer_code"
        private const val KEY_APPLIED_REFER_CODE = "applied_refer_code"
        private const val KEY_REFERRAL_COUNT = "referral_count"
        private const val KEY_CHECKIN_DATE = "last_checkin_date"
        private const val KEY_SPIN_DATE = "spin_date"
        private const val KEY_SPINS_USED_TODAY = "spins_used_today"
        private const val KEY_ADS_DATE = "ads_date"
        private const val KEY_ADS_WATCHED_TODAY = "ads_watched_today"
        private const val KEY_DAILY_EARNING_DATE = "daily_earning_date"
        private const val KEY_COINS_EARNED_TODAY = "coins_earned_today"
        private const val KEY_TASK_FB_DATE = "task_fb_date"
        private const val KEY_TASK_TG_DATE = "task_tg_date"
        private const val KEY_ADS_WATCHED = "ads_watched_count"
        private const val KEY_TOTAL_SPINS = "total_spins_count"
    }
}
