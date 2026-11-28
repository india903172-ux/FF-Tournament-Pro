package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.AppConfigEntity
import com.example.data.local.RegistrationEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentStatus
import com.example.data.local.UserEntity
import com.example.data.local.WalletTransactionEntity
import com.example.ui.components.StatusPill
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BrightAmber
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TacticalCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TigerOrange
import com.example.ui.theme.WinEmerald

@Composable
fun AdminPanelScreen(
    tournaments: List<TournamentEntity>,
    allTransactions: List<WalletTransactionEntity>,
    allUsers: List<UserEntity>,
    allRegistrations: List<RegistrationEntity>,
    appConfig: AppConfigEntity,
    onUpdateTournamentRoom: (
        tournamentId: String,
        roomId: String,
        roomPassword: String,
        scheduledTimeText: String,
        status: String
    ) -> Unit,
    onProcessTransaction: (txId: Long, approve: Boolean, adminNote: String) -> Unit,
    onAwardPrize: (userPhone: String, tournamentTitle: String, amountCoins: Int, reason: String) -> Unit,
    onUpdatePaymentConfig: (upiId: String, qrDisplayName: String) -> Unit,
    onLockAdmin: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var activeTab by rememberSaveable { mutableIntStateOf(0) }
    var editingTournament by remember { mutableStateOf<TournamentEntity?>(null) }
    var playersDialogTournament by remember { mutableStateOf<TournamentEntity?>(null) }
    var prizeTargetUser by remember { mutableStateOf<Pair<UserEntity, String>?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Admin Top Bar
        Surface(
            color = TacticalCard,
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_btn")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                    Column {
                        Text(
                            text = "ADMIN CONTROL PANEL",
                            style = MaterialTheme.typography.titleLarge,
                            color = TigerOrange
                        )
                        Text(
                            text = "Room ID • Offline Push • Coins • QR/UPI",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
                IconButton(onClick = {
                    onLockAdmin()
                    onBack()
                }) {
                    Icon(Icons.Filled.Lock, contentDescription = "Lock Admin Panel", tint = AlertCrimson)
                }
            }
        }

        // Admin Section Tabs
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            val pendingCount = allTransactions.count { it.status == "PENDING" }
            val tabs = listOf(
                0 to "Matches (${tournaments.size})",
                1 to "Requests ($pendingCount)",
                2 to "QR / Users"
            )
            tabs.forEach { (index, label) ->
                val selected = activeTab == index
                Surface(
                    onClick = { activeTab = index },
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) TigerOrange else TacticalCard,
                    border = BorderStroke(1.dp, if (selected) TigerOrange else SubtleBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("admin_tab_$index")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) ObsidianBlack else TextPrimary
                        )
                    }
                }
            }
        }

        when (activeTab) {
            0 -> AdminTournamentsTab(
                tournaments = tournaments,
                allRegistrations = allRegistrations,
                onEditRoom = { editingTournament = it },
                onViewPlayers = { playersDialogTournament = it }
            )
            1 -> AdminRequestsTab(
                transactions = allTransactions,
                onProcess = onProcessTransaction
            )
            else -> AdminConfigAndUsersTab(
                appConfig = appConfig,
                users = allUsers,
                onUpdatePaymentConfig = onUpdatePaymentConfig,
                onAwardUser = { user -> prizeTargetUser = user to "Manual Bonus" }
            )
        }
    }

    editingTournament?.let { t ->
        EditRoomDialog(
            tournament = t,
            onSaveAndNotify = { roomId, roomPass, schedule, status ->
                onUpdateTournamentRoom(t.id, roomId, roomPass, schedule, status)
                editingTournament = null
            },
            onDismiss = { editingTournament = null }
        )
    }

    playersDialogTournament?.let { t ->
        val regs = allRegistrations.filter { it.tournamentId == t.id }
        AlertDialog(
            onDismissRequest = { playersDialogTournament = null },
            containerColor = TacticalCard,
            title = {
                Text("${t.title} Players (${regs.size}/30)", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            },
            text = {
                if (regs.isEmpty()) {
                    Text("No solo players joined yet.", color = TextSecondary)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        regs.forEach { reg ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ObsidianBlack,
                                border = BorderStroke(1.dp, SubtleBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.padding(10.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(reg.ffName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Text(
                                            "UID: ${reg.ffUid} • ${reg.userPhone}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                    }
                                    TextButton(
                                        onClick = {
                                            val matchedUser = allUsers.firstOrNull { it.phoneNumber == reg.userPhone }
                                            if (matchedUser != null) {
                                                playersDialogTournament = null
                                                prizeTargetUser = matchedUser to t.title
                                            }
                                        }
                                    ) {
                                        Text("Award", color = GoldCoin)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { playersDialogTournament = null }) {
                    Text("Close", color = TigerOrange)
                }
            }
        )
    }

    prizeTargetUser?.let { (targetUser, matchTitle) ->
        AwardPrizeDialog(
            user = targetUser,
            defaultMatchTitle = matchTitle,
            onAward = { coins, reason ->
                onAwardPrize(targetUser.phoneNumber, matchTitle, coins, reason)
                prizeTargetUser = null
            },
            onDismiss = { prizeTargetUser = null }
        )
    }
}

@Composable
private fun AdminTournamentsTab(
    tournaments: List<TournamentEntity>,
    allRegistrations: List<RegistrationEntity>,
    onEditRoom: (TournamentEntity) -> Unit,
    onViewPlayers: (TournamentEntity) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(tournaments, key = { it.id }) { t ->
            val joinedCount = allRegistrations.count { it.tournamentId == t.id }
            val hasRoom = t.roomId.isNotBlank() && t.roomPassword.isNotBlank()
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = TacticalCard,
                border = BorderStroke(1.dp, if (hasRoom) WinEmerald.copy(alpha = 0.5f) else SubtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = t.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        StatusPill(status = t.status, scheduleText = t.scheduledTimeText)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${t.category.replace('_', ' ')} • Entry ${t.entryCoins} • Booyah ${t.booyahCoins} • Slots $joinedCount/30",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    if (hasRoom) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Room ID: ${t.roomId} | Pass: ${t.roomPassword}",
                            style = MaterialTheme.typography.labelLarge,
                            color = WinEmerald
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onEditRoom(t) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TigerOrange,
                                contentColor = ObsidianBlack
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_edit_room_${t.id}")
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Set Room & Notify", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { onViewPlayers(t) },
                            border = BorderStroke(1.dp, SubtleBorder),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Players ($joinedCount)", color = TextPrimary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminRequestsTab(
    transactions: List<WalletTransactionEntity>,
    onProcess: (txId: Long, approve: Boolean, adminNote: String) -> Unit
) {
    val actionable = remember(transactions) {
        transactions.filter { it.type == "ADD_COINS" || it.type == "WITHDRAW" }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (actionable.isEmpty()) {
            item {
                Text(
                    text = "No Add Coins or Withdraw requests yet.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )
            }
        } else {
            items(actionable, key = { it.id }) { tx ->
                var note by remember(tx.id) { mutableStateOf("") }
                val isPending = tx.status == "PENDING"
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = TacticalCard,
                    border = BorderStroke(1.dp, if (isPending) BrightAmber.copy(alpha = 0.6f) else SubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${tx.type.replace('_', ' ')} • ${tx.amountCoins} Coins (₹${tx.amountCoins})",
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldCoin
                            )
                            Text(
                                text = tx.status,
                                style = MaterialTheme.typography.labelMedium,
                                color = when (tx.status) {
                                    "APPROVED" -> WinEmerald
                                    "REJECTED" -> AlertCrimson
                                    else -> BrightAmber
                                }
                            )
                        }
                        Text(
                            text = "User: ${tx.userPhone} • Method: ${tx.method.replace('_', ' ')}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Details: ${tx.details}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        if (isPending) {
                            OutlinedTextField(
                                value = note,
                                onValueChange = { note = it },
                                label = {
                                    Text(
                                        if (tx.method == "PLAY_STORE") {
                                            "Play Store Redeem Code / Note"
                                        } else {
                                            "Approval / Rejection Note"
                                        }
                                    )
                                },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = TigerOrange,
                                    unfocusedBorderColor = SubtleBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedLabelColor = BrightAmber,
                                    unfocusedLabelColor = TextSecondary
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { onProcess(tx.id, true, note) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = WinEmerald,
                                        contentColor = ObsidianBlack
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Approve", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { onProcess(tx.id, false, note) },
                                    border = BorderStroke(1.dp, AlertCrimson),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = null, tint = AlertCrimson, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Reject", color = AlertCrimson)
                                }
                            }
                        } else if (tx.adminNote.isNotBlank()) {
                            Text(
                                text = "Admin Note: ${tx.adminNote}",
                                style = MaterialTheme.typography.labelMedium,
                                color = BrightAmber
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminConfigAndUsersTab(
    appConfig: AppConfigEntity,
    users: List<UserEntity>,
    onUpdatePaymentConfig: (upiId: String, qrDisplayName: String) -> Unit,
    onAwardUser: (UserEntity) -> Unit
) {
    var upiInput by remember(appConfig.upiId) { mutableStateOf(appConfig.upiId) }
    var qrNameInput by remember(appConfig.qrDisplayName) { mutableStateOf(appConfig.qrDisplayName) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = TigerOrange,
        unfocusedBorderColor = SubtleBorder,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = BrightAmber,
        unfocusedLabelColor = TextSecondary
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = TacticalCard,
                border = BorderStroke(1.dp, TigerOrange.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.QrCode2, contentDescription = null, tint = TigerOrange)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Owner Payment QR & UPI ID",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                    }
                    OutlinedTextField(
                        value = upiInput,
                        onValueChange = { upiInput = it },
                        label = { Text("Owner UPI ID") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = qrNameInput,
                        onValueChange = { qrNameInput = it },
                        label = { Text("QR Receiver Display Name") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onUpdatePaymentConfig(upiInput, qrNameInput) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TigerOrange,
                            contentColor = ObsidianBlack
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("UPDATE QR & UPI ID", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        item {
            Text(
                text = "REGISTERED PLAYERS (${users.size})",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        }

        items(users, key = { it.phoneNumber }) { u ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = TacticalCard,
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(14.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(u.ffName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            "UID: ${u.ffUid} • Phone: ${u.phoneNumber}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Text(
                            "Balance: ${u.walletCoins} Coins",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldCoin
                        )
                    }
                    Button(
                        onClick = { onAwardUser(u) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldCoin,
                            contentColor = ObsidianBlack
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Filled.Stars, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Prize")
                    }
                }
            }
        }
    }
}

@Composable
private fun EditRoomDialog(
    tournament: TournamentEntity,
    onSaveAndNotify: (roomId: String, roomPassword: String, schedule: String, status: String) -> Unit,
    onDismiss: () -> Unit
) {
    var roomId by remember { mutableStateOf(tournament.roomId) }
    var roomPassword by remember { mutableStateOf(tournament.roomPassword) }
    var schedule by remember { mutableStateOf(tournament.scheduledTimeText) }
    var status by remember { mutableStateOf(tournament.status) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = TigerOrange,
        unfocusedBorderColor = SubtleBorder,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = BrightAmber,
        unfocusedLabelColor = TextSecondary
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TacticalCard,
        title = {
            Text("Edit ${tournament.title}", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Saving Room ID & Password sends an instant OFFLINE PUSH NOTIFICATION to the phone notification panel.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BrightAmber
                )
                OutlinedTextField(
                    value = roomId,
                    onValueChange = { roomId = it },
                    label = { Text("Room ID") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_room_id_input")
                )
                OutlinedTextField(
                    value = roomPassword,
                    onValueChange = { roomPassword = it },
                    label = { Text("Room Password") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_room_pass_input")
                )
                OutlinedTextField(
                    value = schedule,
                    onValueChange = { schedule = it },
                    label = { Text("Match Time Label") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Status (Only changes when Admin edits)", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TournamentStatus.entries.forEach { s ->
                        val selected = status == s.name
                        Surface(
                            onClick = { status = s.name },
                            shape = RoundedCornerShape(8.dp),
                            color = if (selected) TigerOrange else ObsidianBlack,
                            border = BorderStroke(1.dp, if (selected) TigerOrange else SubtleBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                Text(
                                    text = s.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) ObsidianBlack else TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveAndNotify(roomId, roomPassword, schedule, status) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = TigerOrange,
                    contentColor = ObsidianBlack
                ),
                modifier = Modifier.testTag("admin_save_room_btn")
            ) {
                Text("Save & Notify", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun AwardPrizeDialog(
    user: UserEntity,
    defaultMatchTitle: String,
    onAward: (coins: Int, reason: String) -> Unit,
    onDismiss: () -> Unit
) {
    var coinsText by remember { mutableStateOf("50") }
    var reason by remember { mutableStateOf("Booyah + Kills ($defaultMatchTitle)") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TacticalCard,
        title = { Text("Award Coins to ${user.ffName}", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = coinsText,
                    onValueChange = { coinsText = it.filter { c -> c.isDigit() }.take(5) },
                    label = { Text("Prize Coins") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldCoin,
                        unfocusedBorderColor = SubtleBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Prize Reason") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldCoin,
                        unfocusedBorderColor = SubtleBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onAward(coinsText.toIntOrNull() ?: 0, reason) },
                colors = ButtonDefaults.buttonColors(containerColor = GoldCoin, contentColor = ObsidianBlack)
            ) {
                Text("Credit Coins", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
