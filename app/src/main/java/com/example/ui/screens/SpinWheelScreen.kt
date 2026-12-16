package com.example.ui.screens

import android.app.Activity
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.EarningConstants
import com.example.ui.TakaEarnUiState
import com.example.ui.components.BrandTopHeader
import com.example.ui.theme.CoinGold
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.OrangeAccent
import com.example.ui.theme.OrangeWarm
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun SpinWheelScreen(
    uiState: TakaEarnUiState,
    onSpinWon: (Int, Activity?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()

    val segments = EarningConstants.SPIN_WHEEL_SEGMENTS
    val sweepAngle = 360f / segments.size

    val rotationAnim = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var wonPrizeDialog by remember { mutableStateOf<Int?>(null) }

    val segmentColors = remember {
        listOf(
            Color(0xFF00894B),
            Color(0xFFFF6D00),
            Color(0xFFFFB300),
            Color(0xFF006435),
            Color(0xFFFF8F00),
            Color(0xFF00A859),
            Color(0xFFE65100),
            Color(0xFFFFC107),
            Color(0xFF007A43),
            Color(0xFFFF7A1A)
        )
    }

    wonPrizeDialog?.let { prize ->
        AlertDialog(
            onDismissRequest = { wonPrizeDialog = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Celebration,
                        contentDescription = null,
                        tint = OrangeAccent,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "অভিনন্দন! Winner!",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFFFF8E1),
                        modifier = Modifier.size(84.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "+$prize",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = OrangeAccent
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "আপনি Spin Wheel থেকে +$prize Coins (৳${String.format(java.util.Locale.US, "%.2f", EarningConstants.coinsToTaka(prize))}) জিতেছেন!",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { wonPrizeDialog = null },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier.testTag("spin_win_ok_button")
                ) {
                    Text("Awesome!")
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Spins Left Banner
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Lucky Spin Wheel (লাকি স্পিন)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Prizes: 5, 10, 15, 20 Coins",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (uiState.user.spinsRemainingToday > 0) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.errorContainer
                            }
                        ) {
                            Text(
                                text = "${uiState.user.spinsRemainingToday} / ${EarningConstants.MAX_SPINS_PER_DAY} Left",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (uiState.user.spinsRemainingToday > 0) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onErrorContainer
                                },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Wheel Canvas
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .widthIn(max = 340.dp)
                        .aspectRatio(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                    ) {
                        val diameter = size.minDimension
                        val radius = diameter / 2f
                        val center = Offset(size.width / 2f, size.height / 2f)

                        // Outer shadow / bezel
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFFFD54F), Color(0xFFFF8F00))
                            ),
                            radius = radius + 12.dp.toPx(),
                            center = center
                        )

                        // Rotating wheel sectors
                        rotate(degrees = rotationAnim.value, pivot = center) {
                            segments.forEachIndexed { index, prize ->
                                val startAngle = index * sweepAngle
                                drawArc(
                                    color = segmentColors[index % segmentColors.size],
                                    startAngle = startAngle,
                                    sweepAngle = sweepAngle,
                                    useCenter = true,
                                    topLeft = Offset(center.x - radius, center.y - radius),
                                    size = Size(diameter, diameter)
                                )
                                drawArc(
                                    color = Color.White.copy(alpha = 0.35f),
                                    startAngle = startAngle,
                                    sweepAngle = sweepAngle,
                                    useCenter = true,
                                    topLeft = Offset(center.x - radius, center.y - radius),
                                    size = Size(diameter, diameter),
                                    style = Stroke(width = 2.dp.toPx())
                                )

                                // Draw prize text along bisector
                                val midAngleDeg = startAngle + sweepAngle / 2f
                                val midAngleRad = Math.toRadians(midAngleDeg.toDouble())
                                val textRadius = radius * 0.66f
                                val textX = center.x + (textRadius * cos(midAngleRad)).toFloat()
                                val textY = center.y + (textRadius * sin(midAngleRad)).toFloat()

                                val paint = Paint().apply {
                                    color = android.graphics.Color.WHITE
                                    textSize = (diameter * 0.068f)
                                    isAntiAlias = true
                                    textAlign = Paint.Align.CENTER
                                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                                    setShadowLayer(4f, 0f, 2f, android.graphics.Color.argb(120, 0, 0, 0))
                                }
                                drawContext.canvas.nativeCanvas.save()
                                drawContext.canvas.nativeCanvas.rotate(midAngleDeg + 90f, textX, textY)
                                drawContext.canvas.nativeCanvas.drawText("$prize", textX, textY + paint.textSize * 0.35f, paint)
                                drawContext.canvas.nativeCanvas.restore()
                            }
                        }

                        // Decorative rim bulbs
                        val bulbCount = 16
                        for (i in 0 until bulbCount) {
                            val angleRad = Math.toRadians((i * (360.0 / bulbCount)))
                            val bx = center.x + ((radius + 6.dp.toPx()) * cos(angleRad)).toFloat()
                            val by = center.y + ((radius + 6.dp.toPx()) * sin(angleRad)).toFloat()
                            drawCircle(
                                color = if (i % 2 == 0) Color.White else Color(0xFFFFF176),
                                radius = 3.5.dp.toPx(),
                                center = Offset(bx, by)
                            )
                        }

                        // Center hub
                        drawCircle(
                            color = Color.White,
                            radius = radius * 0.2f,
                            center = center
                        )
                        drawCircle(
                            brush = Brush.linearGradient(listOf(EmeraldPrimary, OrangeAccent)),
                            radius = radius * 0.16f,
                            center = center
                        )
                    }

                    // Top golden pointer arrow
                    Canvas(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .size(width = 36.dp, height = 34.dp)
                    ) {
                        val pointerPath = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(size.width, 0f)
                            lineTo(size.width / 2f, size.height)
                            close()
                        }
                        drawPath(pointerPath, color = Color(0xFF10241A))
                        val innerPath = Path().apply {
                            moveTo(4.dp.toPx(), 2.dp.toPx())
                            lineTo(size.width - 4.dp.toPx(), 2.dp.toPx())
                            lineTo(size.width / 2f, size.height - 4.dp.toPx())
                            close()
                        }
                        drawPath(innerPath, color = CoinGold)
                    }
                }
            }

            // Spin CTA Button
            item {
                val canSpin = uiState.user.spinsRemainingToday > 0 &&
                    uiState.user.dailyCoinsRemaining > 0 &&
                    !isSpinning
                Button(
                    onClick = {
                        if (!canSpin) return@Button
                        isSpinning = true
                        scope.launch {
                            val targetExtraDegrees = Random.nextInt(1440, 2160) + Random.nextFloat() * 360f
                            val targetRotation = rotationAnim.value + targetExtraDegrees
                            rotationAnim.animateTo(
                                targetValue = targetRotation,
                                animationSpec = tween(
                                    durationMillis = 3600,
                                    easing = FastOutSlowInEasing
                                )
                            )
                            // Pointer is at top (270 degrees in Canvas coordinates)
                            val normalizedRot = ((rotationAnim.value % 360f) + 360f) % 360f
                            val pointerAngle = ((270f - normalizedRot) + 360f) % 360f
                            val landedIndex = ((pointerAngle / sweepAngle).toInt()) % segments.size
                            val prize = segments[landedIndex]
                            isSpinning = false
                            wonPrizeDialog = prize
                            onSpinWon(prize, activity)
                        }
                    },
                    enabled = canSpin,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (canSpin) OrangeAccent else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("spin_wheel_action_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            isSpinning -> "চাকা ঘুরছে... Spinning!"
                            uiState.user.dailyCoinsRemaining <= 0 -> "দৈনিক ৩০০ কয়েন সীমা পূর্ণ (300/300)"
                            uiState.user.spinsRemainingToday <= 0 -> "আজকের ৫টি স্পিন শেষ (Limit Reached)"
                            else -> "SPIN NOW • চাকা ঘুরান"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Prize legend chips
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Spin Rules & Prizes (স্পিন নিয়ম)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            listOf(5, 10, 15, 20).forEach { value ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (value >= 15) Color(0xFFFFF3E0) else Color(0xFFE8F5E9)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MonetizationOn,
                                            contentDescription = null,
                                            tint = if (value >= 15) OrangeWarm else EmeraldDeep,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "$value",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            text = "• প্রতিদিন সর্বোচ্চ ৫ বার স্পিন (5-20 Coins) করতে পারবেন।\n• দৈনিক সর্বোচ্চ আয় সীমা 300 Coins (৳3.00)।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
