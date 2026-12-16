package com.example.data

object EarningConstants {
    // =========================================================================
    // ADMIN PROFIT LOGIC:
    // 50% ad revenue to users, 50% admin profit from every ad
    // Example: When an ad impression generates revenue, 50% funds the user
    // coin pool (15 ads/day = 150 coins = ৳1.50; daily max 300 coins = ৳3.00)
    // and 50% is retained as admin profit.
    // =========================================================================
    const val USER_REVENUE_SHARE_PERCENT = 50
    const val ADMIN_PROFIT_SHARE_PERCENT = 50

    // Coin-to-Taka Conversion: 1000 coins = 10 Taka (100 coins = 1 Taka, 1 coin = 0.01 Taka)
    const val COINS_PER_10_TAKA = 1000
    const val COINS_PER_TAKA = 100

    // Daily Earning Caps & Ad Limits
    const val MAX_ADS_PER_DAY = 15 // 15 ads * 10 coins = 150 coins = ৳1.50
    const val DAILY_MAX_EARNING_COINS = 300 // 300 coins = ৳3.00 max per user per day

    // Earning Rewards
    const val WATCH_AD_COINS = 10
    const val DAILY_CHECKIN_COINS = 20
    const val DAILY_TASK_FACEBOOK_COINS = 50
    const val DAILY_TASK_TELEGRAM_COINS = 50
    const val REFERRER_BONUS_COINS = 100
    const val NEW_USER_REFER_BONUS_COINS = 50

    // Spin Wheel Configuration (Spin gives 5-20 Coins only)
    const val MAX_SPINS_PER_DAY = 5
    val SPIN_WHEEL_SEGMENTS = listOf(5, 10, 15, 20, 5, 10, 15, 20, 10, 15)

    // Withdrawal Rules (Minimum 100 Taka = 10000 Coins -> ~34-40 days at 300 coins/day)
    const val MIN_MOBILE_RECHARGE_TAKA = 100
    const val MIN_CASH_WITHDRAW_TAKA = 100
    const val MIN_WITHDRAW_COINS = 10_000

    val MOBILE_OPERATORS = listOf("Grameenphone", "Banglalink", "Robi", "Airtel")
    val CASH_METHODS = listOf("bKash", "Nagad", "Rocket")

    // Community & Support Links
    const val TELEGRAM_GROUP_URL = "https://t.me/takaearnbd"
    const val FACEBOOK_PAGE_URL = "https://facebook.com/takaearnbd"
    const val SUPPORT_NAME = "Taka Earn BD Support"
    const val SUPPORT_EMAIL = "support@takaearnbd.com"
    const val SUPPORT_WHATSAPP = "+8801700000000"

    // =========================================================================
    // ADMOB TEST AD UNIT IDS (Google Official Test IDs)
    // =========================================================================
    const val ADMOB_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111" // PUT YOUR REAL ADMOB ID HERE
    const val ADMOB_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712" // PUT YOUR REAL ADMOB ID HERE
    const val ADMOB_REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917" // PUT YOUR REAL ADMOB ID HERE

    fun coinsToTaka(coins: Int): Double = coins.toDouble() / COINS_PER_TAKA.toDouble()
    fun takaToCoins(taka: Int): Int = taka * COINS_PER_TAKA
}
