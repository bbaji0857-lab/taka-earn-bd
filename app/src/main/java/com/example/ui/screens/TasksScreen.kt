package com.example.ui.screens

import android.app.Activity
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.EarningConstants
import com.example.ui.TakaEarnUiState
import com.example.ui.components.BrandCardGradientBrush
import com.example.ui.components.BrandTopHeader
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.OrangeAccent
import com.example.ui.theme.StatusSuccessGreen

@Composable
fun TasksScreen(
    uiState: TakaEarnUiState,
    isLoadingAd: Boolean,
    onDailyCheckIn: () -> Unit,
    onWatchAd: (Activity?) -> Unit,
    onCompleteFacebookTask: (Activity?) -> Unit,
    onCompleteTelegramTask: (Activity?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity

    val completedCount = listOf(
        uiState.user.checkedInToday,
        uiState.user.facebookTaskDoneToday,
        uiState.user.telegramTaskDoneToday
    ).count { it }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BrandTopHeader(
            coins = uiState.user.coins,
            modifier = Modifier.widthIn(max = 640.dp)
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 640.dp)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Progress Hero Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(BrandCardGradientBrush)
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Daily Tasks (দৈনিক টাস্ক)",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "আজকে আয়: ${uiState.user.coinsEarnedToday} / ${EarningConstants.DAILY_MAX_EARNING_COINS} Coins (৳3.00 Max) • $completedCount/3 Tasks",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.92f)
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = "Max 300/Day",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                            androidx.compose.material3.LinearProgressIndicator(
                                progress = {
                                    (uiState.user.coinsEarnedToday.toFloat() / EarningConstants.DAILY_MAX_EARNING_COINS.toFloat())
                                        .coerceIn(0f, 1f)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = Color(0xFFFFD54F),
                                trackColor = Color.White.copy(alpha = 0.25f)
                            )
                        }
                    }
                }
            }

            // Task 1: Daily Check-in (+20 Coins)
            item {
                TaskItemCard(
                    title = "Daily Check-in Bonus",
                    description = "প্রতিদিন একবার চেক-ইন করে +20 Coins নিন।",
                    rewardCoins = EarningConstants.DAILY_CHECKIN_COINS,
                    isCompleted = uiState.user.checkedInToday,
                    buttonLabel = if (uiState.user.checkedInToday) "Claimed" else "Claim +20",
                    drawableRes = R.drawable.ic_daily_checkin,
                    onAction = onDailyCheckIn,
                    testTag = "task_daily_checkin_button"
                )
            }

            // Task 2: Watch Rewarded Ad (+10 Coins, max 15/day = 150 Coins)
            item {
                val adLimitDone = uiState.user.adsRemainingToday <= 0
                TaskItemCard(
                    title = "Watch Rewarded Video Ad (${uiState.user.adsWatchedToday}/15)",
                    description = "প্রতিদিন ১৫টি Ad দেখে 150 Coins (৳1.50) আয় করুন।",
                    rewardCoins = EarningConstants.WATCH_AD_COINS,
                    isCompleted = adLimitDone,
                    buttonLabel = when {
                        adLimitDone -> "15/15 Done"
                        isLoadingAd -> "Loading..."
                        else -> "Watch +10"
                    },
                    drawableRes = R.drawable.img_icon_watch_ad_1797446819813,
                    onAction = { onWatchAd(activity) },
                    enabled = !isLoadingAd && !adLimitDone && uiState.user.dailyCoinsRemaining > 0,
                    testTag = "task_watch_ad_button"
                )
            }

            // Task 3: Visit Facebook Page (+50 Coins)
            item {
                TaskItemCard(
                    title = "Visit Facebook Page",
                    description = "আমাদের অফিসিয়াল Facebook পেজ ভিজিট ও ফলো করুন (+50 Coins).",
                    rewardCoins = EarningConstants.DAILY_TASK_FACEBOOK_COINS,
                    isCompleted = uiState.user.facebookTaskDoneToday,
                    buttonLabel = if (uiState.user.facebookTaskDoneToday) "Completed" else "Visit +50",
                    vectorIcon = Icons.Rounded.Public,
                    iconBgColor = Color(0xFF1877F2),
                    onAction = {
                        openExternalUrl(context, EarningConstants.FACEBOOK_PAGE_URL)
                        onCompleteFacebookTask(activity)
                    },
                    testTag = "task_facebook_button"
                )
            }

            // Task 4: Join Telegram Group (+50 Coins)
            item {
                TaskItemCard(
                    title = "Join Telegram Group",
                    description = "Taka Earn BD অফিসিয়াল টেলিগ্রাম গ্রুপে জয়েন করুন (+50 Coins).",
                    rewardCoins = EarningConstants.DAILY_TASK_TELEGRAM_COINS,
                    isCompleted = uiState.user.telegramTaskDoneToday,
                    buttonLabel = if (uiState.user.telegramTaskDoneToday) "Completed" else "Join +50",
                    vectorIcon = Icons.Rounded.Forum,
                    iconBgColor = Color(0xFF0088CC),
                    onAction = {
                        openExternalUrl(context, EarningConstants.TELEGRAM_GROUP_URL)
                        onCompleteTelegramTask(activity)
                    },
                    testTag = "task_telegram_button"
                )
            }

            // Earning History
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Earning History (আয়ের ইতিহাস)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (uiState.earningHistory.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "উপরের যেকোনো টাস্ক সম্পন্ন করলে এখানে আপনার কয়েন ইতিহাস দেখা যাবে।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(uiState.earningHistory.take(15), key = { it.id }) { entry ->
                    EarningActivityRow(entry)
                }
            }
        }
    }
}

@Composable
private fun TaskItemCard(
    title: String,
    description: String,
    rewardCoins: Int,
    isCompleted: Boolean,
    buttonLabel: String,
    onAction: () -> Unit,
    testTag: String,
    @DrawableRes drawableRes: Int? = null,
    vectorIcon: ImageVector? = null,
    iconBgColor: Color = EmeraldPrimary,
    enabled: Boolean = true
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(iconBgColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                if (drawableRes != null) {
                    Image(
                        painter = painterResource(id = drawableRes),
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (vectorIcon != null) {
                    Icon(
                        imageVector = vectorIcon,
                        contentDescription = title,
                        tint = iconBgColor,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = CircleShape,
                    color = if (isCompleted) Color(0xFFE1F7EC) else Color(0xFFFFF0DF)
                ) {
                    Text(
                        text = if (isCompleted) "Completed • +$rewardCoins Coins" else "+$rewardCoins Coins Reward",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isCompleted) StatusSuccessGreen else OrangeAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onAction,
                enabled = enabled && !isCompleted,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCompleted) StatusSuccessGreen else EmeraldPrimary,
                    disabledContainerColor = if (isCompleted) Color(0xFFE1F7EC) else MaterialTheme.colorScheme.surfaceVariant,
                    disabledContentColor = if (isCompleted) StatusSuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier.testTag(testTag)
            ) {
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = buttonLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
