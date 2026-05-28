package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.widget.ImageView
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.NotificationEntity
import com.example.ui.MainViewModel
import com.example.ui.theme.*
import java.util.*

@Composable
fun FeedTab(
    viewModel: MainViewModel,
    onShowDetail: (NotificationEntity) -> Unit
) {
    val context = LocalContext.current
    val notifications by viewModel.notificationsFeed.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val hideSensitive by viewModel.hideSensitiveContent.collectAsState()

    val categories = listOf("All", "Starred", "Chats", "Social", "Mail", "Finance", "System", "General")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .testTag("feed_screen")
    ) {
        // Holographic Search and Cyber-bezel
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 16.dp, end = 16.dp)
                .background(CyberGray, RoundedCornerShape(12.dp))
                .border(1.dp, NeonGridGlow, RoundedCornerShape(12.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search icon",
                    tint = CyberOrange,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                TextField(
                    value = searchQuery,
                    onValueChange = { viewModel.searchQuery.value = it },
                    placeholder = {
                        Text(
                            text = "SEARCH SECURE BACKUPS...",
                            color = TextMuted,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("search_field"),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        cursorColor = CyberOrange
                    ),
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { viewModel.searchQuery.value = "" },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear search",
                            tint = TextGray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Horizontal scrolling category chips matching Material 3 rules
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 16.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            categories.forEach { category ->
                val isSelected = category == selectedCategory
                Box(
                    modifier = Modifier
                        .background(
                            if (isSelected) CyberOrange else CyberGray,
                            RoundedCornerShape(8.dp)
                        )
                        .border(
                            1.dp,
                            if (isSelected) CyberOrange else HighContrastGray,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { viewModel.selectedCategory.value = category }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("filter_chip_$category")
                ) {
                    Text(
                        text = category.uppercase(Locale.getDefault()),
                        color = if (isSelected) PureBlack else TextGray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // Horizontal Line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(HighContrastGray)
        )

        // Notification List
        if (notifications.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (searchQuery.isEmpty()) Icons.Default.Info else Icons.Default.Search,
                        contentDescription = "No notifications detected",
                        tint = TextMuted,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (searchQuery.isEmpty()) "VAULT ARCHIVE EMPTY" else "NO SEARCH NODES FOUND",
                        color = TextGray,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (searchQuery.isEmpty()) {
                            "Ensure 'NotiBac' has notification access enabled in settings. Tap the help guide in Settings to get started."
                        } else {
                            "Refine your keyword inquiry. Your searches look into App Title, messaging, and publisher name."
                        },
                        color = TextMuted,
                        fontSize = 11.sp,
                        textAlign = Alignment.CenterHorizontally.let { TextAlign.Center },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 90.dp, top = 8.dp)
            ) {
                items(
                    items = notifications,
                    key = { it.id }
                ) { item ->
                    NotificationCard(
                        notification = item,
                        hideSensitive = hideSensitive,
                        onStarToggle = { viewModel.toggleStarred(item) },
                        onDelete = { viewModel.deleteNotification(item) },
                        onShare = {
                            val shareText = "[${item.appName}] ${item.title}: ${item.message} (${item.getFormattedDate()})"
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Notification"))
                        },
                        onClick = { onShowDetail(item) }
                    )
                }
            }
        }
    }
}

@Composable
fun NotificationCard(
    notification: NotificationEntity,
    hideSensitive: Boolean,
    onStarToggle: () -> Unit,
    onDelete: () -> Unit,
    onShare: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .border(1.dp, NeonGridGlow, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .testTag("notification_card_${notification.id}"),
        colors = CardDefaults.cardColors(containerColor = CyberGray)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // Row with App logo, app title, time badges, star action
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppLauncherIcon(
                    packageName = notification.packageName,
                    appName = notification.appName,
                    modifier = Modifier.size(32.dp)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = notification.appName.uppercase(Locale.getDefault()),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberOrange,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = notification.category.uppercase(Locale.getDefault()),
                        fontSize = 9.sp,
                        color = TextMuted,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "${notification.getFormattedDate()} ${notification.getFormattedTime()}",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = TextMuted
                    )

                    IconButton(
                        onClick = onStarToggle,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Bookmark Star indicator",
                            tint = if (notification.isStarred) CyberGold else TextMuted.copy(alpha = 0.3f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Notification Title
            if (notification.title.isNotEmpty()) {
                Text(
                    text = if (hideSensitive) "●●●●●●●●" else notification.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
            }

            // Notification Payload Message
            Text(
                text = if (hideSensitive) "SECURITY SCRUBBED // TOUCH VERIFY SECURE CODES" else notification.message,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = if (hideSensitive) Color(0xFFFF4D4D) else TextGray,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                fontFamily = if (hideSensitive) FontFamily.Monospace else FontFamily.SansSerif
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onShare,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share text payload",
                        tint = TextGray,
                        modifier = Modifier.size(14.dp)
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete backup item",
                        tint = ErrorRed.copy(alpha = 0.8f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

// Live interactive PackageIcon renderer directly linking PackageManager drawables in a safe frame
@Composable
fun AppLauncherIcon(
    packageName: String,
    appName: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appIconDrawable = remember(packageName) {
        try {
            context.packageManager.getApplicationIcon(packageName)
        } catch (e: Exception) {
            null
        }
    }

    if (appIconDrawable != null) {
        Box(
            modifier = modifier
                .background(Color.Transparent, CircleShape)
                .border(0.5.dp, HighContrastGray, CircleShape)
                .padding(2.dp)
        ) {
            AndroidView(
                factory = { ctx ->
                    ImageView(ctx).apply {
                        scaleType = ImageView.ScaleType.FIT_CENTER
                        setImageDrawable(appIconDrawable)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    } else {
        // Futuristic Cyber badge fallbacks
        val letter = appName.firstOrNull()?.uppercase() ?: "N"
        Box(
            modifier = modifier
                .background(Color(0xFF161616), CircleShape)
                .border(1.dp, CyberOrange, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = letter,
                color = CyberOrange,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black
            )
        }
    }
}
