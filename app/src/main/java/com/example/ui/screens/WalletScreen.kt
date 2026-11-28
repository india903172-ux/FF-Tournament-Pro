package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ArrowCircleDown
import androidx.compose.material.icons.filled.ArrowCircleUp
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.AppConfigEntity
import com.example.data.local.UserEntity
import com.example.data.local.WalletTransactionEntity
import com.example.data.repository.TournamentRepository
import com.example.ui.components.PaymentQrCard
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BrightAmber
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TacticalCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TigerOrange
import com.example.ui.theme.WinEmerald
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(
    user: UserEntity,
    transactions: List<WalletTransactionEntity>,
    appConfig: AppConfigEntity,
    openAddSheetImmediately: Boolean,
    onConsumedAddSheetFlag: () -> Unit,
    onRequestAddCoins: (amountCoins: Int, utrRef: String) -> Unit,
    onRequestWithdraw: (amountCoins: Int, method: String, destination: String) -> Unit
) {
    var showAddCoinsSheet by rememberSaveable { mutableStateOf(false) }
    var showWithdrawSheet by rememberSaveable { mutableStateOf(false) }

    if (openAddSheetImmediately) {
        showAddCoinsSheet = true
        onConsumedAddSheetFlag()
    }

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
                text = "MY WALLET",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            Text(
                text = "1 Coin = 1 Rupee (₹1) • Instant Match Entry",
                style = MaterialTheme.typography.bodyMedium,
                color = BrightAmber
            )
        }

        // Balance Hero Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.5.dp, TigerOrange.copy(alpha = 0.6f)),
                color = TacticalCard,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    TigerOrange.copy(alpha = 0.22f),
                                    TacticalCard,
                                    ElevatedCard
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "AVAILABLE BALANCE",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                            Icon(
                                imageVector = Icons.Filled.AccountBalanceWallet,
                                contentDescription = null,
                                tint = TigerOrange
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.MonetizationOn,
                                contentDescription = "Coins",
                                tint = GoldCoin,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${user.walletCoins} Coins",
                                style = MaterialTheme.typography.displaySmall,
                                color = GoldCoin
                            )
                        }
                        Text(
                            text = "Equivalent Value: ₹${user.walletCoins} INR",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = { showAddCoinsSheet = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = TigerOrange,
                                    contentColor = ObsidianBlack
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("wallet_add_coins_btn")
                            ) {
                                Icon(Icons.Filled.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add Coins", style = MaterialTheme.typography.labelLarge)
                            }
                            OutlinedButton(
                                onClick = { showWithdrawSheet = true },
                                border = BorderStroke(1.5.dp, WinEmerald),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("wallet_withdraw_btn")
                            ) {
                                Icon(
                                    Icons.Filled.Redeem,
                                    contentDescription = null,
                                    tint = WinEmerald,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "Withdraw",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = WinEmerald
                                )
                            }
                        }
                    }
                }
            }
        }

        // Rules Info Strip
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = TacticalCard,
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("MIN ADD COINS", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text("10 Coins (₹10)", style = MaterialTheme.typography.titleMedium, color = BrightAmber)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = TacticalCard,
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("MIN WITHDRAW", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text("50 Coins • 24h", style = MaterialTheme.typography.titleMedium, color = WinEmerald)
                    }
                }
            }
        }

        item {
            Text(
                text = "TRANSACTION HISTORY",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (transactions.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = TacticalCard,
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ReceiptLong,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No wallet transactions yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Tap Add Coins (min 10 Coins) via QR or UPI to join Solo tournaments.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            items(transactions, key = { it.id }) { tx ->
                TransactionRow(tx = tx)
            }
        }
    }

    if (showAddCoinsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddCoinsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = TacticalCard
        ) {
            AddCoinsSheetContent(
                appConfig = appConfig,
                onSubmit = { amount, utr ->
                    onRequestAddCoins(amount, utr)
                    showAddCoinsSheet = false
                },
                onClose = { showAddCoinsSheet = false }
            )
        }
    }

    if (showWithdrawSheet) {
        ModalBottomSheet(
            onDismissRequest = { showWithdrawSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = TacticalCard
        ) {
            WithdrawSheetContent(
                currentCoins = user.walletCoins,
                onSubmit = { amount, method, dest ->
                    onRequestWithdraw(amount, method, dest)
                    showWithdrawSheet = false
                },
                onClose = { showWithdrawSheet = false }
            )
        }
    }
}

@Composable
private fun AddCoinsSheetContent(
    appConfig: AppConfigEntity,
    onSubmit: (Int, String) -> Unit,
    onClose: () -> Unit
) {
    var amountText by rememberSaveable { mutableStateOf("20") }
    var utrRef by rememberSaveable { mutableStateOf("") }
    val amountValue = amountText.toIntOrNull() ?: 0

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = TigerOrange,
        unfocusedBorderColor = SubtleBorder,
        focusedLabelColor = BrightAmber,
        unfocusedLabelColor = TextSecondary,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 18.dp, end = 18.dp, bottom = 28.dp)
    ) {
        Text(
            text = "ADD COINS (MIN ${TournamentRepository.MIN_ADD_COINS} COINS)",
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary
        )

        PaymentQrCard(
            qrSeed = appConfig.qrSeed,
            upiId = appConfig.upiId,
            displayName = appConfig.qrDisplayName
        )

        Text(
            text = "Quick Select Coins (1 Coin = ₹1)",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            listOf(10, 20, 50, 100, 200).forEach { preset ->
                val selected = amountText == preset.toString()
                Surface(
                    onClick = { amountText = preset.toString() },
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) TigerOrange else ObsidianBlack,
                    border = BorderStroke(1.dp, if (selected) TigerOrange else SubtleBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "$preset",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) ObsidianBlack else TextPrimary
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it.filter { ch -> ch.isDigit() }.take(5) },
            label = { Text("Coins to Add (Min 10)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            colors = fieldColors,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("add_coins_amount_input")
        )

        OutlinedTextField(
            value = utrRef,
            onValueChange = { utrRef = it.take(30) },
            label = { Text("UPI Transaction / UTR Reference") },
            placeholder = { Text("Enter 12-digit UTR or Payment Ref") },
            singleLine = true,
            colors = fieldColors,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("add_coins_utr_input")
        )

        Button(
            onClick = { onSubmit(amountValue, utrRef) },
            colors = ButtonDefaults.buttonColors(
                containerColor = TigerOrange,
                contentColor = ObsidianBlack
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("submit_add_coins_btn")
        ) {
            Text("SUBMIT ADD COINS REQUEST", style = MaterialTheme.typography.labelLarge)
        }
        OutlinedButton(
            onClick = onClose,
            border = BorderStroke(1.dp, SubtleBorder),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Cancel", color = TextSecondary)
        }
    }
}

@Composable
private fun WithdrawSheetContent(
    currentCoins: Int,
    onSubmit: (Int, String, String) -> Unit,
    onClose: () -> Unit
) {
    var selectedMethod by rememberSaveable { mutableStateOf("PAYTM_UPI") }
    var amountText by rememberSaveable { mutableStateOf("50") }
    var destination by rememberSaveable { mutableStateOf("") }
    val amountValue = amountText.toIntOrNull() ?: 0

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = WinEmerald,
        unfocusedBorderColor = SubtleBorder,
        focusedLabelColor = WinEmerald,
        unfocusedLabelColor = TextSecondary,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 18.dp, end = 18.dp, bottom = 28.dp)
    ) {
        Text(
            text = "WITHDRAW COINS (MIN ${TournamentRepository.MIN_WITHDRAW_COINS} COINS)",
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary
        )
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = WinEmerald.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, WinEmerald.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Available: $currentCoins Coins (₹$currentCoins) • Approval: Within 24 Hours",
                style = MaterialTheme.typography.labelMedium,
                color = WinEmerald,
                modifier = Modifier.padding(10.dp)
            )
        }

        Text("Select Withdraw Method", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            val methods = listOf(
                "PAYTM_UPI" to "Paytm / UPI",
                "PLAY_STORE" to "Play Store Code"
            )
            methods.forEach { (code, label) ->
                val selected = selectedMethod == code
                Surface(
                    onClick = { selectedMethod = code },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) WinEmerald else ObsidianBlack,
                    border = BorderStroke(1.dp, if (selected) WinEmerald else SubtleBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("withdraw_method_${code.lowercase()}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) ObsidianBlack else TextPrimary
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it.filter { ch -> ch.isDigit() }.take(5) },
            label = { Text("Coins to Withdraw (Min 50)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            colors = fieldColors,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("withdraw_amount_input")
        )

        OutlinedTextField(
            value = destination,
            onValueChange = { destination = it.take(50) },
            label = {
                Text(
                    if (selectedMethod == "PLAY_STORE") {
                        "Phone / Note for Redeem Code Delivery"
                    } else {
                        "Paytm Number or UPI ID"
                    }
                )
            },
            placeholder = {
                Text(
                    if (selectedMethod == "PLAY_STORE") "e.g. Send code on WhatsApp 98..." else "e.g. 9876543210@paytm"
                )
            },
            singleLine = true,
            colors = fieldColors,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("withdraw_destination_input")
        )

        Button(
            onClick = { onSubmit(amountValue, selectedMethod, destination) },
            colors = ButtonDefaults.buttonColors(
                containerColor = WinEmerald,
                contentColor = ObsidianBlack
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("submit_withdraw_btn")
        ) {
            Text("SUBMIT WITHDRAW REQUEST", style = MaterialTheme.typography.labelLarge)
        }
        OutlinedButton(
            onClick = onClose,
            border = BorderStroke(1.dp, SubtleBorder),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Cancel", color = TextSecondary)
        }
    }
}

@Composable
private fun TransactionRow(tx: WalletTransactionEntity) {
    val isCredit = tx.type == "ADD_COINS" || tx.type == "WINNING"
    val statusColor = when (tx.status) {
        "APPROVED", "COMPLETED" -> WinEmerald
        "REJECTED" -> AlertCrimson
        else -> BrightAmber
    }
    val formatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = TacticalCard,
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp)
        ) {
            Icon(
                imageVector = if (isCredit) Icons.Filled.ArrowCircleDown else Icons.Filled.ArrowCircleUp,
                contentDescription = null,
                tint = if (isCredit) WinEmerald else TigerOrange,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${tx.type.replace('_', ' ')} (${tx.method.replace('_', ' ')})",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = tx.details,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                if (tx.adminNote.isNotBlank()) {
                    Text(
                        text = "Note: ${tx.adminNote}",
                        style = MaterialTheme.typography.labelMedium,
                        color = BrightAmber
                    )
                }
                Text(
                    text = formatter.format(Date(tx.createdAt)),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${if (isCredit) "+" else "-"}${tx.amountCoins} Coins",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isCredit) WinEmerald else GoldCoin
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = statusColor.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = tx.status,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}
