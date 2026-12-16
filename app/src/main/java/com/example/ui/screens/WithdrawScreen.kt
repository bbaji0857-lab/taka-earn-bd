package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.EarningConstants
import com.example.data.WithdrawRequestEntity
import com.example.ui.TakaEarnUiState
import com.example.ui.WithdrawSubmitState
import com.example.ui.components.BrandCardGradientBrush
import com.example.ui.components.formatTakaAmount
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedContainer
import com.example.ui.theme.OrangeAccent
import com.example.ui.theme.StatusPendingContainer
import com.example.ui.theme.StatusPendingOrange
import com.example.ui.theme.StatusSuccessContainer
import com.example.ui.theme.StatusSuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WithdrawScreen(
    uiState: TakaEarnUiState,
    withdrawState: WithdrawSubmitState,
    initialTab: Int = 0,
    onSubmitWithdraw: (category: String, method: String, number: String, amountTaka: Int) -> Unit,
    onResetWithdrawState: () -> Unit,
    onRefreshStatuses: () -> Unit,
    onNavigateBack: () -> Unit
) {
    var selectedTopTab by rememberSaveable { mutableIntStateOf(initialTab) }
    var selectedCategory by rememberSaveable { mutableStateOf("MOBILE_RECHARGE") }
    var selectedOperator by rememberSaveable { mutableStateOf(EarningConstants.MOBILE_OPERATORS.first()) }
    var selectedCashMethod by rememberSaveable { mutableStateOf(EarningConstants.CASH_METHODS.first()) }
    var phoneNumber by rememberSaveable { mutableStateOf(uiState.user.userPhone) }
    var amountInput by rememberSaveable { mutableStateOf("100") }
    var historyFilter by rememberSaveable { mutableStateOf("ALL") }

    if (withdrawState is WithdrawSubmitState.Success) {
        val req = withdrawState.request
        AlertDialog(
            onDismissRequest = onResetWithdrawState,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = StatusSuccessGreen,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Withdraw Request Submitted!", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "আপনার ৳${req.amountTaka} (${req.method}) উত্তোলনের অনুরোধ গ্রহণ করা হয়েছে। ব্যালেন্স থেকে ${req.coinsDeducted} কয়েন কাটা হয়েছে।",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Number: ${req.accountNumber}\nRef ID: ${req.referenceId}\nStatus: ${req.status}",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldPrimary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetWithdrawState()
                        selectedTopTab = 1
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier.testTag("withdraw_view_history_button")
                ) {
                    Text("View History")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Withdraw & History",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TabRow(
                selectedTabIndex = selectedTopTab,
                modifier = Modifier.widthIn(max = 640.dp)
            ) {
                Tab(
                    selected = selectedTopTab == 0,
                    onClick = { selectedTopTab = 0 },
                    text = { Text("Withdraw Money", fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null) },
                    modifier = Modifier.testTag("tab_withdraw_request")
                )
                Tab(
                    selected = selectedTopTab == 1,
                    onClick = { selectedTopTab = 1 },
                    text = { Text("Withdraw History", fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.Rounded.History, contentDescription = null) },
                    modifier = Modifier.testTag("tab_withdraw_history")
                )
            }

            if (selectedTopTab == 0) {
                val minTaka = if (selectedCategory == "MOBILE_RECHARGE") {
                    EarningConstants.MIN_MOBILE_RECHARGE_TAKA
                } else {
                    EarningConstants.MIN_CASH_WITHDRAW_TAKA
                }
                val parsedAmount = amountInput.toIntOrNull() ?: 0
                val coinsRequired = EarningConstants.takaToCoins(parsedAmount)

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 640.dp)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Current Balance Summary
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
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Available Balance (বর্তমান ব্যালেন্স)",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White.copy(alpha = 0.88f)
                                        )
                                        Text(
                                            text = formatTakaAmount(uiState.takaBalance),
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "${uiState.user.coins} Coins (1000 Coins = ৳10)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFFFF3CD)
                                        )
                                    }
                                    Image(
                                        painter = painterResource(id = R.drawable.img_icon_withdraw_1797446820283),
                                        contentDescription = "Withdraw",
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                    )
                                }
                            }
                        }
                    }

                    // Option Selector: Mobile Recharge vs Withdraw Cash
                    item {
                        Text(
                            text = "Select Withdraw Option (মাধ্যম নির্বাচন করুন)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OptionTypeCard(
                                title = "Mobile Recharge",
                                subtitle = "Min ৳100 • GP/BL/Robi/Airtel",
                                icon = Icons.Rounded.PhoneAndroid,
                                selected = selectedCategory == "MOBILE_RECHARGE",
                                onClick = {
                                    selectedCategory = "MOBILE_RECHARGE"
                                    if ((amountInput.toIntOrNull() ?: 0) < 100) amountInput = "100"
                                    onResetWithdrawState()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("option_mobile_recharge")
                            )
                            OptionTypeCard(
                                title = "Withdraw Cash",
                                subtitle = "Min ৳100 • bKash/Nagad/Rocket",
                                icon = Icons.Rounded.AccountBalanceWallet,
                                selected = selectedCategory == "CASH_WITHDRAW",
                                onClick = {
                                    selectedCategory = "CASH_WITHDRAW"
                                    if ((amountInput.toIntOrNull() ?: 0) < 100) amountInput = "100"
                                    onResetWithdrawState()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("option_withdraw_cash")
                            )
                        }
                    }

                    // Provider Chips
                    item {
                        val methods = if (selectedCategory == "MOBILE_RECHARGE") {
                            EarningConstants.MOBILE_OPERATORS
                        } else {
                            EarningConstants.CASH_METHODS
                        }
                        val activeMethod = if (selectedCategory == "MOBILE_RECHARGE") {
                            selectedOperator
                        } else {
                            selectedCashMethod
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (selectedCategory == "MOBILE_RECHARGE") {
                                    "Select Operator (অপারেটর নির্বাচন)"
                                } else {
                                    "Select Wallet (ওয়ালেট নির্বাচন)"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                methods.forEach { method ->
                                    FilterChip(
                                        selected = activeMethod == method,
                                        onClick = {
                                            if (selectedCategory == "MOBILE_RECHARGE") {
                                                selectedOperator = method
                                            } else {
                                                selectedCashMethod = method
                                            }
                                        },
                                        label = {
                                            Text(
                                                text = method,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = EmeraldContainer,
                                            selectedLabelColor = EmeraldPrimary
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Input Form
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedTextField(
                                    value = phoneNumber,
                                    onValueChange = {
                                        phoneNumber = it
                                        onResetWithdrawState()
                                    },
                                    label = {
                                        Text(
                                            if (selectedCategory == "MOBILE_RECHARGE") {
                                                "Your Mobile Number ($selectedOperator)"
                                            } else {
                                                "$selectedCashMethod Personal Number"
                                            }
                                        )
                                    },
                                    placeholder = { Text("017XXXXXXXX") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("withdraw_number_input")
                                )

                                OutlinedTextField(
                                    value = amountInput,
                                    onValueChange = { raw ->
                                        amountInput = raw.filter { it.isDigit() }
                                        onResetWithdrawState()
                                    },
                                    label = { Text("Amount in Taka (সর্বনিম্ন ৳$minTaka)") },
                                    prefix = { Text("৳ ") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("withdraw_amount_input")
                                )

                                val presets = listOf(100, 200, 500, 1000)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    presets.forEach { preset ->
                                        FilterChip(
                                            selected = parsedAmount == preset,
                                            onClick = { amountInput = preset.toString() },
                                            label = { Text("৳$preset") },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Coins Required:",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                        Text(
                                            text = "$coinsRequired Coins",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (uiState.user.coins >= coinsRequired) EmeraldPrimary else ErrorRed
                                        )
                                    }
                                }

                                if (withdrawState is WithdrawSubmitState.Error) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = ErrorRedContainer,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = withdrawState.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ErrorRed,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }

                                Button(
                                    onClick = {
                                        val method = if (selectedCategory == "MOBILE_RECHARGE") {
                                            selectedOperator
                                        } else {
                                            selectedCashMethod
                                        }
                                        onSubmitWithdraw(selectedCategory, method, phoneNumber, parsedAmount)
                                    },
                                    enabled = withdrawState !is WithdrawSubmitState.Submitting,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("submit_withdraw_button")
                                ) {
                                    Text(
                                        text = "Submit Withdraw Request (৳$parsedAmount)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Withdraw History Tab
                val filteredRequests = when (historyFilter) {
                    "PENDING" -> uiState.withdrawRequests.filter { it.status.equals("Pending", ignoreCase = true) }
                    "SUCCESS" -> uiState.withdrawRequests.filter {
                        it.status.equals("Success", ignoreCase = true) ||
                            it.status.equals("Approved", ignoreCase = true)
                    }
                    else -> uiState.withdrawRequests
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 640.dp)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("ALL" to "All", "PENDING" to "Pending", "SUCCESS" to "Success").forEach { (key, label) ->
                                    FilterChip(
                                        selected = historyFilter == key,
                                        onClick = { historyFilter = key },
                                        label = { Text(label) }
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = onRefreshStatuses,
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("refresh_withdraw_status_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Refresh",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Refresh", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    if (filteredRequests.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.History,
                                        contentDescription = null,
                                        tint = EmeraldPrimary,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Text(
                                        text = "No Withdraw History Yet",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "আপনার Mobile Recharge বা bKash/Nagad/Rocket উত্তোলনের ইতিহাস এখানে Pending / Success স্ট্যাটাসসহ দেখা যাবে।",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredRequests, key = { it.id }) { req ->
                            WithdrawHistoryCard(req)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionTypeCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (selected) EmeraldContainer else MaterialTheme.colorScheme.surface,
        tonalElevation = if (selected) 3.dp else 1.dp,
        border = if (selected) {
            androidx.compose.foundation.BorderStroke(2.dp, EmeraldPrimary)
        } else {
            androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        },
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(26.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun WithdrawHistoryCard(request: WithdrawRequestEntity) {
    val isSuccess = request.status.equals("Success", ignoreCase = true) ||
        request.status.equals("Approved", ignoreCase = true)
    val isRejected = request.status.equals("Rejected", ignoreCase = true)
    val bgColor = when {
        isSuccess -> StatusSuccessContainer
        isRejected -> ErrorRedContainer
        else -> StatusPendingContainer
    }
    val fgColor = when {
        isSuccess -> StatusSuccessGreen
        isRejected -> ErrorRed
        else -> StatusPendingOrange
    }
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(bgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isSuccess) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule,
                        contentDescription = request.status,
                        tint = fgColor
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "${request.method} • ${request.accountNumber}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Ref: ${request.referenceId} • ${formatTimestamp(request.timestamp)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "-${request.coinsDeducted} Coins",
                        style = MaterialTheme.typography.labelSmall,
                        color = ErrorRed
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "৳${request.amountTaka}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = CircleShape,
                    color = bgColor
                ) {
                    Text(
                        text = request.status,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = fgColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
