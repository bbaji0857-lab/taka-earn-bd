package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.ContactSupport
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.EarningConstants
import com.example.ui.TakaEarnUiState
import com.example.ui.components.BrandCardGradientBrush
import com.example.ui.components.BrandTopHeader
import com.example.ui.components.formatTakaAmount
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.OrangeAccent
import com.example.ui.theme.OrangeContainer

@Composable
fun ProfileScreen(
    uiState: TakaEarnUiState,
    onOpenWithdrawHistory: () -> Unit,
    onOpenReferScreen: () -> Unit,
    onOpenContactUs: () -> Unit,
    onOpenGuide: (String) -> Unit,
    onOpenAdminLogin: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showLogoutDialog by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout Confirmation", fontWeight = FontWeight.Bold) },
            text = {
                Text("আপনি কি নিশ্চিতভাবে অ্যাকাউন্ট থেকে লগআউট করতে চান? আপনার কয়েন এবং ব্যালেন্স নিরাপদে সংরক্ষিত থাকবে।")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                    modifier = Modifier.testTag("confirm_logout_button")
                ) {
                    Text("Logout")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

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
            // User Profile Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(BrandCardGradientBrush)
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(58.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = "Profile",
                                        tint = Color.White,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = uiState.user.userName,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "${uiState.user.userPhone} • ${uiState.user.userEmail}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                    Text(
                                        text = "Refer Code: ${uiState.user.myReferCode}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFFFF3CD)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                StatPill("Balance", formatTakaAmount(uiState.takaBalance), Modifier.weight(1f))
                                StatPill("Coins", "${uiState.user.coins}", Modifier.weight(1f))
                                StatPill("Ads", "${uiState.user.adsWatchedCount}", Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Income Update Banner
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = OrangeContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { openExternalUrl(context, EarningConstants.TELEGRAM_GROUP_URL) }
                        .testTag("profile_income_update_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(OrangeAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Income Update • Payment Proof",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4E1D00)
                            )
                            Text(
                                text = "Join Telegram for payment proof & live payout updates!",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF6B2D00)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = OrangeAccent
                        )
                    }
                }
            }

            // Community & Quick Links
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        ProfileMenuRow(
                            icon = Icons.Rounded.Forum,
                            iconColor = Color(0xFF0088CC),
                            title = "Join Telegram Group",
                            subtitle = "https://t.me/takaearnbd",
                            onClick = { openExternalUrl(context, EarningConstants.TELEGRAM_GROUP_URL) },
                            testTag = "profile_join_telegram"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        ProfileMenuRow(
                            icon = Icons.Rounded.Public,
                            iconColor = Color(0xFF1877F2),
                            title = "Follow Facebook Page",
                            subtitle = "https://facebook.com/takaearnbd",
                            onClick = { openExternalUrl(context, EarningConstants.FACEBOOK_PAGE_URL) },
                            testTag = "profile_follow_facebook"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        ProfileMenuRow(
                            icon = Icons.Rounded.History,
                            iconColor = EmeraldPrimary,
                            title = "Withdraw History",
                            subtitle = "Pending & Success payout records",
                            onClick = onOpenWithdrawHistory,
                            testTag = "profile_withdraw_history"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        ProfileMenuRow(
                            icon = Icons.Rounded.CardGiftcard,
                            iconColor = OrangeAccent,
                            title = "Refer & Earn",
                            subtitle = "Referrer +100 Coins • Friend +50 Coins",
                            onClick = onOpenReferScreen,
                            testTag = "profile_refer_earn"
                        )
                    }
                }
            }

            // Support & Info Guides
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        ProfileMenuRow(
                            icon = Icons.Rounded.ContactSupport,
                            iconColor = EmeraldPrimary,
                            title = "Contact Us (যোগাযোগ)",
                            subtitle = "Support Name, Email & WhatsApp",
                            onClick = onOpenContactUs,
                            testTag = "profile_contact_us"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        ProfileMenuRow(
                            icon = Icons.Rounded.HelpOutline,
                            iconColor = OrangeAccent,
                            title = "How to Earn Guide (কিভাবে আয় করবেন)",
                            subtitle = "Spin, Watch Ads, Tasks & Withdraw guide",
                            onClick = { onOpenGuide("GUIDE") },
                            testTag = "profile_how_to_earn"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        ProfileMenuRow(
                            icon = Icons.Rounded.Policy,
                            iconColor = EmeraldPrimary,
                            title = "Privacy Policy",
                            subtitle = "Data & privacy protection rules",
                            onClick = { onOpenGuide("PRIVACY") },
                            testTag = "profile_privacy_policy"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        ProfileMenuRow(
                            icon = Icons.Rounded.Description,
                            iconColor = Color(0xFF5C6BC0),
                            title = "Terms & Conditions",
                            subtitle = "Usage & withdrawal terms",
                            onClick = { onOpenGuide("TERMS") },
                            testTag = "profile_terms"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        ProfileMenuRow(
                            icon = Icons.Rounded.AdminPanelSettings,
                            iconColor = EmeraldPrimary,
                            title = "Admin Login",
                            subtitle = "Manage users, notices & withdraw requests",
                            onClick = onOpenAdminLogin,
                            testTag = "profile_admin_login_button"
                        )
                    }
                }
            }

            // Logout
            item {
                OutlinedButton(
                    onClick = { showLogoutDialog = true },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("profile_logout_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Logout (লগআউট)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun StatPill(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.18f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    iconColor: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconColor.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactUsScreen(
    onCopied: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Contact Us (যোগাযোগ)", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Official Support Details",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        ContactDetailItem("Support Name", EarningConstants.SUPPORT_NAME)
                        ContactDetailItem("Email Address", EarningConstants.SUPPORT_EMAIL)
                        ContactDetailItem("WhatsApp Number", EarningConstants.SUPPORT_WHATSAPP)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    val digits = EarningConstants.SUPPORT_WHATSAPP.replace("+", "")
                                    openExternalUrl(context, "https://wa.me/$digits")
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("contact_whatsapp_button")
                            ) {
                                Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("WhatsApp")
                            }
                            Button(
                                onClick = {
                                    try {
                                        val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                            data = Uri.parse("mailto:${EarningConstants.SUPPORT_EMAIL}")
                                            putExtra(Intent.EXTRA_SUBJECT, "Taka Earn BD Support Inquiry")
                                        }
                                        context.startActivity(emailIntent)
                                    } catch (_: Throwable) {
                                        clipboard.setText(AnnotatedString(EarningConstants.SUPPORT_EMAIL))
                                        onCopied("Email copied: ${EarningConstants.SUPPORT_EMAIL}")
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("contact_email_button")
                            ) {
                                Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Send Email")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactDetailItem(label: String, value: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = EmeraldContainer.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoGuideScreen(
    type: String,
    onNavigateBack: () -> Unit
) {
    val (title, sections) = when (type) {
        "PRIVACY" -> "Privacy Policy" to listOf(
            "Data Collection" to "Taka Earn BD stores your earning progress, coins, referral code, and withdrawal requests locally on your device using Room and SharedPreferences.",
            "Advertising" to "This app integrates Google AdMob to display Banner, Interstitial, and Rewarded ads. AdMob may collect standard anonymous advertising identifiers as governed by Google's Privacy Policy.",
            "Account Security" to "We never ask for your bKash, Nagad, or Rocket PIN or password. Only enter your account number when submitting a withdrawal request."
        )
        "TERMS" -> "Terms & Conditions" to listOf(
            "Fair Usage" to "Users must complete Spin Wheel, Watch Ads, and Daily Tasks genuinely. Daily maximum earning is 300 Coins (৳3.00) and maximum 15 Rewarded Ads per day.",
            "Withdrawals" to "Minimum Withdraw is ৳100 (10,000 Coins) for both Mobile Recharge (GP/Banglalink/Robi/Airtel) and Cash Withdraw (bKash/Nagad/Rocket).",
            "Conversion Rate" to "1000 Coins = ৳10 Taka. Withdrawal requests are reviewed and processed within 24 hours."
        )
        else -> "How to Earn Guide (কিভাবে আয় করবেন)" to listOf(
            "1. Watch Rewarded Ad (15 Ads/Day = 150 Coins)" to "প্রতিদিন ১৫টি বিজ্ঞাপন দেখুন। প্রতি বিজ্ঞাপনে +10 Coins হিসেবে দিনে 150 Coins (৳1.50) পাবেন।",
            "2. Spin Wheel (5-20 Coins Only)" to "প্রতিদিন ৫ বার লাকি স্পিন ঘুরিয়ে ৫, ১০, ১৫ অথবা ২০ কয়েন জিতুন।",
            "3. Daily Check-in & Daily Tasks" to "Daily Check-in (+20 Coins), Facebook (+50 Coins) এবং Telegram (+50 Coins) সম্পন্ন করুন। দৈনিক সর্বোচ্চ আয় 300 Coins (৳3.00)।",
            "4. Refer & Earn (+100 / +50 Coins)" to "বন্ধুদের রেফার কোড শেয়ার করুন। রেফারার পাবেন +100 Coins এবং নতুন ইউজার পাবেন +50 Coins।",
            "5. Minimum Withdraw (৳100 = 10,000 Coins)" to "১০০০ কয়েন = ১০ টাকা। ১০,০০০ কয়েন (৳100) হলেই Mobile Recharge বা bKash/Nagad/Rocket-এ টাকা তুলুন (সর্বনিম্ন ৩০-৪০ দিন)।"
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            sections.forEach { (heading, body) ->
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = heading,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            )
                            Text(
                                text = body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
