package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.UserEntity
import com.example.ui.components.TigerLogoAvatar
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BrightAmber
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TacticalCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TigerOrange
import com.example.ui.theme.WinEmerald

@Composable
fun ProfileScreen(
    user: UserEntity,
    isAdminUnlocked: Boolean,
    joinedCount: Int,
    onUnlockAdmin: (String) -> Unit,
    onOpenAdminPanel: () -> Unit,
    onLogout: () -> Unit
) {
    var showKeyDialog by rememberSaveable { mutableStateOf(false) }
    var keyInput by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .statusBarsPadding()
    ) {
        item {
            Text(
                text = "PLAYER PROFILE",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
        }

        // Player Identity Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = TacticalCard,
                border = BorderStroke(1.dp, TigerOrange.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TigerLogoAvatar(sizeDp = 64)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = user.ffName,
                                style = MaterialTheme.typography.headlineSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "FF UID: ${user.ffUid}",
                                style = MaterialTheme.typography.labelLarge,
                                color = BrightAmber
                            )
                            Text(
                                text = "Joined Matches: $joinedCount",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = SubtleBorder)
                    Spacer(modifier = Modifier.height(12.dp))

                    ProfileInfoRow(Icons.Filled.Phone, "Phone Number", user.phoneNumber)
                    Spacer(modifier = Modifier.height(10.dp))
                    ProfileInfoRow(Icons.Filled.Badge, "Free Fire UID", user.ffUid)
                    Spacer(modifier = Modifier.height(10.dp))
                    ProfileInfoRow(Icons.Filled.Person, "Free Fire Name", user.ffName)
                }
            }
        }

        // Admin Panel Control Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = TacticalCard,
                border = BorderStroke(1.dp, if (isAdminUnlocked) WinEmerald.copy(alpha = 0.6f) else SubtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = null,
                            tint = if (isAdminUnlocked) WinEmerald else TigerOrange,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Admin Panel Control",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = if (isAdminUnlocked) {
                                    "Unlocked • Manage Room ID, Password, Offline Push & Wallet Requests"
                                } else {
                                    "Owner control key required to edit matches & approve coins"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            if (isAdminUnlocked) {
                                onOpenAdminPanel()
                            } else {
                                showKeyDialog = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isAdminUnlocked) WinEmerald else TigerOrange,
                            contentColor = ObsidianBlack
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("open_admin_panel_btn")
                    ) {
                        Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAdminUnlocked) "OPEN ADMIN PANEL" else "ENTER ADMIN CONTROL KEY",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Logout Button
        item {
            OutlinedButton(
                onClick = onLogout,
                border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("logout_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    tint = AlertCrimson
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "LOGOUT",
                    style = MaterialTheme.typography.labelLarge,
                    color = AlertCrimson
                )
            }
        }
    }

    if (showKeyDialog) {
        AlertDialog(
            onDismissRequest = { showKeyDialog = false },
            containerColor = TacticalCard,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            icon = {
                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = TigerOrange)
            },
            title = {
                Text("Admin Panel Control Key", style = MaterialTheme.typography.headlineSmall)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Enter your Admin Panel Control Key to unlock Tournament Room ID, Offline Push Notification, QR/UPI & Wallet controls.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = keyInput,
                        onValueChange = { keyInput = it },
                        label = { Text("Admin Control Key") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TigerOrange,
                            unfocusedBorderColor = SubtleBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedLabelColor = BrightAmber,
                            unfocusedLabelColor = TextSecondary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_key_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUnlockAdmin(keyInput)
                        keyInput = ""
                        showKeyDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TigerOrange,
                        contentColor = ObsidianBlack
                    ),
                    modifier = Modifier.testTag("admin_key_submit_btn")
                ) {
                    Text("Unlock", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showKeyDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun ProfileInfoRow(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = TigerOrange, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text(value, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        }
    }
}
