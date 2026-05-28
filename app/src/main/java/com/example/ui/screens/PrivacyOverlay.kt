package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.theme.*

@Composable
fun PrivacyOverlay(
    viewModel: MainViewModel,
    onSuccessUnlock: () -> Unit
) {
    var pinAttempts by remember { mutableStateOf("") }
    var isPinIncorrect by remember { mutableStateOf(false) }

    val pinCodeLength = 4

    fun appendDigit(digit: String) {
        if (pinAttempts.length < pinCodeLength) {
            isPinIncorrect = false
            pinAttempts += digit
            if (pinAttempts.length == pinCodeLength) {
                // Verify
                val success = viewModel.verifyPinCode(pinAttempts)
                if (success) {
                    onSuccessUnlock()
                } else {
                    isPinIncorrect = true
                    pinAttempts = ""
                }
            }
        }
    }

    fun removeLastDigit() {
        if (pinAttempts.isNotEmpty()) {
            pinAttempts = pinAttempts.dropLast(1)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .testTag("privacy_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Glowing cybersecurity pad header logo lock
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(Color(0xFF0F0F0F), CircleShape)
                    .border(1.5.dp, if (isPinIncorrect) ErrorRed else CyberOrange, CircleShape)
                    .shadow(if (isPinIncorrect) 6.dp else 4.dp, CircleShape, spotColor = CyberOrange),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "🔒 App locked state",
                    tint = if (isPinIncorrect) ErrorRed else CyberOrange,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "NOTIBAC // DATA REPOSITORY VAULT",
                fontSize = 12.sp,
                color = CyberOrange,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = if (isPinIncorrect) {
                    "ACCESS DENIED // INCORRECT CRYPTOCODE KEY"
                } else {
                    "INPUT VAULT AUTHORIZATION CRITERIA"
                },
                fontSize = 11.sp,
                color = if (isPinIncorrect) ErrorRed else TextGray,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Visual representations of dot code inputs
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0 until pinCodeLength) {
                    val isActive = i < pinAttempts.length
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(
                                if (isActive) CyberOrange else Color.Transparent,
                                RoundedCornerShape(50)
                            )
                            .border(
                                1.5.dp,
                                if (isPinIncorrect) ErrorRed else CyberOrange,
                                RoundedCornerShape(50)
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // 3 x 4 physical digital grid layout
            Column(
                modifier = Modifier.fillMaxWidth(0.8f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("", "0", "backspace")
                )

                rows.forEach { rowEntries ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowEntries.forEach { entry ->
                            if (entry.isEmpty()) {
                                Spacer(modifier = Modifier.weight(1f))
                            } else {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1.2f)
                                        .background(CyberGray, RoundedCornerShape(12.dp))
                                        .border(
                                            1.dp,
                                            if (isPinIncorrect) ErrorRed.copy(alpha = 0.5f) else NeonGridGlow,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            if (entry == "backspace") {
                                                removeLastDigit()
                                            } else {
                                                appendDigit(entry)
                                            }
                                        }
                                        .testTag("keypad_btn_$entry"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (entry == "backspace") {
                                        Text(
                                            text = "DEL",
                                            color = TextWhite,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    } else {
                                        Text(
                                            text = entry,
                                            color = TextWhite,
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
