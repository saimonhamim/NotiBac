package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun DashboardTab(viewModel: MainViewModel) {
    val totalCount by viewModel.totalCount.collectAsState()
    val todayCount by viewModel.todayCount.collectAsState()
    val starredCount by viewModel.starredCount.collectAsState()
    val topApps by viewModel.topApps.collectAsState()
    val savedBytes by viewModel.estimatedSavedBytes.collectAsState()

    // Interactive animated pulse for cyber canvas heartbeat
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = "pulseOffset"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .padding(horizontal = 16.dp)
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(top = 16.dp, bottom = 90.dp)
    ) {
        // Futuristic Top Status Banner
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "NOTIBAC // ANALYTICS",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = CyberOrange,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.5.sp
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(SuccessGreen, RoundedCornerShape(50))
                                .border(1.dp, CyberOrange, RoundedCornerShape(50))
                        )
                        Text(
                            text = "SECURE // OFFLINE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = SuccessGreen,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Local offline encrypted interceptivity metrics",
                    fontSize = 12.sp,
                    color = TextGray
                )
            }
        }

        // Live Cyber Canvas Heartbeat Wave
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .border(1.dp, NeonGridGlow, RoundedCornerShape(8.dp))
                    .background(CyberGray, RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height
                    
                    // Draw digital techno lines grid in background
                    val gridSpacing = 20.dp.toPx()
                    for (x in 0..width.toInt() step gridSpacing.toInt()) {
                        drawLine(
                            color = Color(0x06FF6A00),
                            start = Offset(x.toFloat(), 0f),
                            end = Offset(x.toFloat(), height),
                            strokeWidth = 1f
                        )
                    }
                    for (y in 0..height.toInt() step gridSpacing.toInt()) {
                        drawLine(
                            color = Color(0x06FF6A00),
                            start = Offset(0f, y.toFloat()),
                            end = Offset(width, y.toFloat()),
                            strokeWidth = 1f
                        )
                    }

                    // Cyberwave Sine path calculation
                    val path = Path()
                    val centerY = height / 2f
                    path.moveTo(0f, centerY)
                    
                    for (x in 0..width.toInt()) {
                        // Math formula creating dynamic cyber heartbeat graph with peak transitions
                        val angle = (x + pulseOffset) * (Math.PI * 2 / width) * 2.5
                        val bounce = if (x > width * 0.4f && x < width * 0.6f) {
                            Math.sin((x - width * 0.4f) * Math.PI / (width * 0.2f)) * 1.8f
                        } else {
                            0.2f
                        }
                        val y = centerY + Math.sin(angle).toFloat() * 18.dp.toPx() * bounce.toFloat()
                        path.lineTo(x.toFloat(), y)
                    }

                    drawPath(
                        path = path,
                        color = CyberOrange,
                        style = Stroke(
                            width = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    )

                    // Glow brush underwave
                    val neonBrush = Brush.linearGradient(
                        colors = listOf(CyberOrange.copy(alpha = 0.25f), Color.Transparent),
                        start = Offset(0f, 0f),
                        end = Offset(0f, height)
                    )
                    drawPath(
                        path = path.apply {
                            lineTo(width, height)
                            lineTo(0f, height)
                            close()
                        },
                        brush = neonBrush
                    )
                }

                Text(
                    text = "VAULT INTERCEPT ACTIVE [HZ_9001]",
                    modifier = Modifier.align(Alignment.TopStart),
                    color = CyberOrange,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "SW-BACKUP-ENG v1.0",
                    modifier = Modifier.align(Alignment.BottomEnd),
                    color = TextMuted,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        // Metrics Numeric Grid
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Total notifications count card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, NeonGridGlow, RoundedCornerShape(12.dp))
                        .shadow(4.dp, RoundedCornerShape(12.dp), spotColor = CyberOrange),
                    colors = CardDefaults.cardColors(containerColor = CyberGray)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text(
                            text = "TOTAL SAVED",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextGray,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = String.format("%04d", totalCount),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            color = CyberOrange,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "notifications logged",
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                    }
                }

                // Today's notifications count card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, NeonGridGlow, RoundedCornerShape(12.dp))
                        .shadow(4.dp, RoundedCornerShape(12.dp), spotColor = CyberOrange),
                    colors = CardDefaults.cardColors(containerColor = CyberGray)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text(
                            text = "TODAY RECORD",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextGray,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = String.format("%03d", todayCount),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Black,
                                color = SoftNeonOrange,
                                fontFamily = FontFamily.Monospace
                            )
                            if (todayCount > 0) {
                                Text(
                                    text = "⚡",
                                    fontSize = 16.sp,
                                    color = CyberGold,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "intercepted today",
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                    }
                }
            }
        }

        // Starred & Stats size panel
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Saved storage size card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, NeonGridGlow, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = CyberGray)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text(
                            text = "VAULT SIZE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextGray,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val sizeStr = when {
                            savedBytes < 1024 -> "$savedBytes B"
                            savedBytes < 1024 * 1024 -> String.format("%.2f KB", savedBytes / 1024.0)
                            else -> String.format("%.2f MB", savedBytes / (1024.0 * 1024.0))
                        }
                        Text(
                            text = sizeStr,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "estimated memory",
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                    }
                }

                // Starred count card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, NeonGridGlow, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = CyberGray)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text(
                            text = "STARRED VAULT",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextGray,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = starredCount.toString(),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberGold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "★",
                                fontSize = 16.sp,
                                color = CyberGold
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "bookmarked nodes",
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                    }
                }
            }
        }

        // Divider
        item {
            Spacer(modifier = Modifier.height(24.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(HighContrastGray)
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "TOP SOURCE APP ENTRIES",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = SoftNeonOrange,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Empty state or list for Most Active App Intercepts
        if (topApps.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, HighContrastGray, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = CyberGray)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "No analytical metrics",
                            tint = TextMuted,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "NO INCOMING TRAFFIC RECEIVED",
                            color = TextGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Make sure NotiBac listener service is bound and permissions are unlocked to capture metrics.",
                            color = TextMuted,
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(topApps) { app ->
                val maxCount = topApps.firstOrNull()?.count ?: 1
                val progress = if (maxCount > 0) app.count.toFloat() / maxCount.toFloat() else 0f

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .border(1.dp, HighContrastGray, RoundedCornerShape(8.dp)),
                    colors = CardDefaults.cardColors(containerColor = CyberGray)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = app.appName.uppercase(Locale.getDefault()),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "${app.count} MSG",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberOrange,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            color = CyberOrange,
                            trackColor = HighContrastGray,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = app.packageName,
                            fontSize = 9.sp,
                            color = TextMuted,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}
