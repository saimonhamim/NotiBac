package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.theme.*
import java.io.File
import java.util.*

@Composable
fun SettingsTab(viewModel: MainViewModel) {
    val context = LocalContext.current
    val hideSensitive by viewModel.hideSensitiveContent.collectAsState()
    val autoDeleteDays by viewModel.autoDeleteDays.collectAsState()
    val savedPin by viewModel.savedPinCode.collectAsState()
    val exportStatus by viewModel.exportStatus.collectAsState()

    var showPinCreationModal by remember { mutableStateOf(false) }
    var pinCreationText by remember { mutableStateOf("") }
    var showImportTextPasteModal by remember { mutableStateOf(false) }
    var rawJsonImportText by remember { mutableStateOf("") }
    var importResultMessage by remember { mutableStateOf<String?>(null) }

    // Read bound service status dynamically by parsing Settings.Secure setting
    var isServicePermissionGranted by remember { mutableStateOf(false) }

    // Launcher to import backing file
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            viewModel.importBackupFromUri(context, uri)
        }
    }

    // Function checking whether the notification list service is bound by OS
    fun checkPermissionState() {
        val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
        isServicePermissionGranted = flat != null && flat.contains(context.packageName)
    }

    // Trigger check on layout compositions
    LaunchedEffect(Unit) {
        checkPermissionState()
    }

    // Dynamic reset notification of backup tasks
    LaunchedEffect(exportStatus) {
        if (exportStatus != null) {
            // Toast or visual notification triggers
            android.widget.Toast.makeText(context, exportStatus, android.widget.Toast.LENGTH_SHORT).show()
            viewModel.clearExportStatus()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .padding(horizontal = 16.dp)
            .testTag("settings_screen"),
        contentPadding = PaddingValues(top = 16.dp, bottom = 90.dp)
    ) {
        // App header
        item {
            Text(
                text = "SECURE VAULT SETTINGS",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = CyberOrange,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.5.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Manage offline keys, auto-cleanup jobs and backups",
                fontSize = 11.sp,
                color = TextGray
            )
            Spacer(modifier = Modifier.height(18.dp))
        }

        // Section 1: Permission Access Guide & Status Shield
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (isServicePermissionGranted) NeonGridGlow else ErrorRed.copy(alpha = 0.4f),
                        RoundedCornerShape(12.dp)
                    ),
                colors = CardDefaults.cardColors(containerColor = CyberGray)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ANDROID LISTENER SERVICE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite,
                            fontFamily = FontFamily.Monospace
                        )
                        Box(
                            modifier = Modifier
                                .background(
                                    if (isServicePermissionGranted) Color(0x1F00FF7F) else Color(0x1FFF3B30),
                                    RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (isServicePermissionGranted) "BOUND // ENABLED" else "INTERCEPT DETACHED",
                                color = if (isServicePermissionGranted) SuccessGreen else ErrorRed,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "NotiBac intercepts system broadcasts in local-only sandbox environment to save backups. It has zero network trackers or remote storage configurations.",
                        fontSize = 11.sp,
                        color = TextGray
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            context.startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isServicePermissionGranted) CyberGray else CyberOrange,
                            contentColor = if (isServicePermissionGranted) CyberOrange else PureBlack
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CyberOrange, RoundedCornerShape(8.dp))
                            .height(40.dp)
                            .testTag("request_listener_permission_button"),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Permission setting",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isServicePermissionGranted) "LAUNCH OS LISTENER SETTINGS" else "GRANT INTERCEPT PERMISSION",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        // Section 2: Security & Encryption Options
        item {
            Text(
                text = "SECURITY & BIO-LOCK PIN",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = SoftNeonOrange,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Box option: App PIN Lock
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, HighContrastGray, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = CyberGray)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Option: Set PIN Code
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Secure PIN Keylock",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )
                            Text(
                                text = if (savedPin.isNullOrEmpty()) "Unrestricted access" else "Protected under 4-digit code",
                                fontSize = 11.sp,
                                color = TextGray
                            )
                        }
                        Button(
                            onClick = {
                                if (savedPin.isNullOrEmpty()) {
                                    showPinCreationModal = true
                                } else {
                                    viewModel.removePinCode()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (savedPin.isNullOrEmpty()) CyberOrange else ErrorRed,
                                contentColor = if (savedPin.isNullOrEmpty()) PureBlack else TextWhite
                            ),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.height(32.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) {
                            Text(
                                text = if (savedPin.isNullOrEmpty()) "SET PIN" else "CLEAR PIN",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(HighContrastGray))

                    // Option: Privacy Mode (obfuscate notifications)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Obfuscate Notifications Content",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )
                            Text(
                                text = "Hide raw titles and content messages in feed",
                                fontSize = 11.sp,
                                color = TextGray
                            )
                        }
                        Switch(
                            checked = hideSensitive,
                            onCheckedChange = { viewModel.setHideSensitive(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = PureBlack,
                                checkedTrackColor = CyberOrange,
                                uncheckedThumbColor = TextGray,
                                uncheckedTrackColor = HighContrastGray
                            ),
                            modifier = Modifier.testTag("privacy_obfuscation_switch")
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        // Section 3: Automated Retention Cleanup
        item {
            Text(
                text = "AUTOMATED RETENTION CONFIG",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = SoftNeonOrange,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, HighContrastGray, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = CyberGray)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp)
                ) {
                    Text(
                        text = "History Retainment Window",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                    Text(
                        text = "Wipe logs continuously to limit storage footprint",
                        fontSize = 11.sp,
                        color = TextGray
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // Segmented Selector representing 7d, 30d, 90d
                    val modes = listOf(7, 30, 90)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        modes.forEach { days ->
                            val isChosen = autoDeleteDays == days
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        if (isChosen) CyberOrange else HighContrastGray,
                                        RoundedCornerShape(6.dp)
                                    )
                                    .clickable { viewModel.setAutoDeleteDays(days) }
                                    .padding(vertical = 10.dp)
                                    .testTag("retention_$days"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$days DAYS",
                                    color = if (isChosen) PureBlack else TextWhite,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        // Section 4: Data Import / Export Operations
        item {
            Text(
                text = "STORAGE BACKUP & EXPORTS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = SoftNeonOrange,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, HighContrastGray, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = CyberGray)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Synchronize & Clone Vault",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                    Text(
                        text = "Securely save or parse raw payloads to other nodes offline.",
                        fontSize = 11.sp,
                        color = TextGray
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    // Export segment
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { viewModel.exportBackup(context, asJson = true) },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberOrange, contentColor = PureBlack),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f).height(38.dp)
                        ) {
                            Text("EXPORT JSON", fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        }

                        Button(
                            onClick = { viewModel.exportBackup(context, asJson = false) },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberOrange, contentColor = PureBlack),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f).height(38.dp)
                        ) {
                            Text("EXPORT TXT", fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        }
                    }

                    // Import segment
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { filePickerLauncher.launch("application/json") },
                            colors = ButtonDefaults.buttonColors(containerColor = HighContrastGray, contentColor = TextWhite),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f).height(38.dp)
                        ) {
                            Text("LOAD FILE", fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        }

                        Button(
                            onClick = { showImportTextPasteModal = true },
                            colors = ButtonDefaults.buttonColors(containerColor = HighContrastGray, contentColor = TextWhite),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f).height(38.dp)
                        ) {
                            Text("PASTE TEXT", fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        }
                    }

                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(HighContrastGray))

                    // Wipe database action
                    Button(
                        onClick = { viewModel.clearAllHistory() },
                        colors = ButtonDefaults.buttonColors(containerColor = ErrorRed, contentColor = TextWhite),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .testTag("wipe_vault_button")
                    ) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "DESTROY LOCAL HISTORY VAULT",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }

    // Modal dialogue: Pin setting dialog
    if (showPinCreationModal) {
        AlertDialog(
            onDismissRequest = {
                showPinCreationModal = false
                pinCreationText = ""
            },
            title = {
                Text(
                    text = "SET ACCESS SECURITY PIN",
                    color = CyberOrange,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = "Enter a 4-digit code to prevent unauthorized inspection. This locks the application when booting.",
                        fontSize = 11.sp,
                        color = TextGray
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = pinCreationText,
                        onValueChange = {
                            if (it.length <= 4 && it.all { ch -> ch.isDigit() }) {
                                pinCreationText = it
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            focusedBorderColor = CyberOrange,
                            unfocusedBorderColor = HighContrastGray,
                            cursorColor = CyberOrange
                        ),
                        singleLine = true,
                        placeholder = { Text("4-DIGIT PIN CODE", fontSize = 11.sp, color = TextMuted) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pin_creation_input"),
                        textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pinCreationText.length == 4) {
                            viewModel.setupPinCode(pinCreationText)
                            showPinCreationModal = false
                            pinCreationText = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberOrange, contentColor = PureBlack)
                ) {
                    Text("SAVE SECURITIES", fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPinCreationModal = false
                        pinCreationText = ""
                    }
                ) {
                    Text("CANCEL", color = TextGray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
            },
            containerColor = DarkGray
        )
    }

    // Paste import text Modal dialogue
    if (showImportTextPasteModal) {
        AlertDialog(
            onDismissRequest = {
                showImportTextPasteModal = false
                rawJsonImportText = ""
                importResultMessage = null
            },
            title = {
                Text(
                    text = "PASTE RAW BACKUP DATABASE",
                    color = CyberOrange,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = "Paste a previously exported NotiBac JSON backup into the field down. Parsing will merge records.",
                        fontSize = 11.sp,
                        color = TextGray
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = rawJsonImportText,
                        onValueChange = { rawJsonImportText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .testTag("import_paste_input"),
                        maxLines = 10,
                        placeholder = { Text("[ { \"packageName\": \"...\" }, ... ]", color = TextMuted, fontSize = 11.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            focusedBorderColor = CyberOrange,
                            unfocusedBorderColor = HighContrastGray,
                            cursorColor = CyberOrange
                        ),
                        textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                    )
                    val resMsg = importResultMessage
                    if (resMsg != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = resMsg,
                            color = if (resMsg.contains("SUCCESS")) SuccessGreen else ErrorRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (rawJsonImportText.isNotBlank()) {
                            val success = viewModel.importBackupFromJson(rawJsonImportText)
                            importResultMessage = if (success) {
                                "DATABASE SYNCHRONIZED SUCCESSFULLY!"
                            } else {
                                "CORRUPT JSON RECORD DATA STRUCTURE!"
                            }
                            if (success) {
                                rawJsonImportText = ""
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberOrange, contentColor = PureBlack)
                ) {
                    Text("SYNCHRONIZE", fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showImportTextPasteModal = false
                        rawJsonImportText = ""
                        importResultMessage = null
                    }
                ) {
                    Text("CLOSE", color = TextGray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
            },
            containerColor = DarkGray
        )
    }
}
