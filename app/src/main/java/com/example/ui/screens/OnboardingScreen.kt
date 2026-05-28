package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun OnboardingScreen(
    onPermissionGrantedCheck: () -> Unit
) {
    val context = LocalContext.current
    var currentStep by remember { mutableStateOf(1) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .padding(16.dp)
            .testTag("onboarding_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Animated step-specific illustrations / Cyberpunk glowing badge
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(Color(0xFF0A0A0A), CircleShape)
                    .border(2.dp, CyberOrange, CircleShape)
                    .shadow(12.dp, CircleShape, spotColor = CyberOrange),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (currentStep) {
                        1 -> Icons.Default.Lock
                        2 -> Icons.Default.Refresh
                        else -> Icons.Default.Lock
                    },
                    contentDescription = "Onboarding badge",
                    tint = CyberOrange,
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(36.dp))

            // Text info depending on Step
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    slideInHorizontally { width -> width / 2 } + fadeIn() togetherWith
                            slideOutHorizontally { width -> -width / 2 } + fadeOut()
                },
                label = "onboarding_steps"
            ) { step ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    when (step) {
                        1 -> {
                            Text(
                                text = "NOTIBAC DECRYPTOR // ACTIVE",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberOrange,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 2.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Secure sandbox notifications interceptor tool for automatic local backups. All your logs are stored fully offline on your silicon storage, meaning nobody else can read them.",
                                color = TextGray,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 20.sp
                            )
                        }
                        2 -> {
                            Text(
                                text = "OFFLINE VAULT INTEGRITY",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberOrange,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 2.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Filter messages instantly, examine saved details, restore lost text payloads, configure auto-deletion thresholds to fit your needs, and export copies to other hardware units.",
                                color = TextGray,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 20.sp
                            )
                        }
                        else -> {
                            Text(
                                text = "UNLOCK ACCESS CHANNELS",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberOrange,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 2.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "To begin recording automatic backups and intercept notifications, Android requires you to explicitly unlock Notification Interception permissions for NotiBac. Grant authorization below.",
                                color = TextGray,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 20.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Progress Indicators
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 1..3) {
                    Box(
                        modifier = Modifier
                            .height(4.dp)
                            .width(if (currentStep == i) 24.dp else 8.dp)
                            .background(
                                if (currentStep == i) CyberOrange else HighContrastGray,
                                RoundedCornerShape(2.dp)
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Action interactive buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (currentStep > 1) {
                    Button(
                        onClick = { currentStep-- },
                        colors = ButtonDefaults.buttonColors(containerColor = DarkGray, contentColor = TextWhite),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(
                            text = "PREVIOUS",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Button(
                    onClick = {
                        if (currentStep < 3) {
                            currentStep++
                        } else {
                            // Redirect to system permission setting toggler page
                            val action = Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS
                            val intent = Intent(action).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                            // Callback to verify when user returns
                            onPermissionGrantedCheck()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberOrange, contentColor = PureBlack),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1.5f)
                        .height(48.dp)
                        .testTag("onboarding_next_action"),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                ) {
                    Text(
                        text = if (currentStep == 3) "GRANT ACCESS" else "CONTINUE",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}
