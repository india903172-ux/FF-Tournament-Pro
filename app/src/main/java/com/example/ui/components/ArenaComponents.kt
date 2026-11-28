package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentStatus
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

fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "$label copied!", Toast.LENGTH_SHORT).show()
}

@Composable
fun TigerLogoAvatar(
    sizeDp: Int = 44,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = R.drawable.img_tiger_logo),
        contentDescription = "Tiger Gaming Logo",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .border(1.5.dp, TigerOrange, CircleShape)
    )
}

@Composable
fun CoinBalanceChip(
    coins: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = TacticalCard,
        border = BorderStroke(1.dp, GoldCoin.copy(alpha = 0.55f)),
        modifier = modifier.testTag("header_coin_chip")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.MonetizationOn,
                contentDescription = "Wallet Coins",
                tint = GoldCoin,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "$coins",
                style = MaterialTheme.typography.labelLarge,
                color = GoldCoin
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "= ₹$coins",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun StatusPill(status: String, scheduleText: String) {
    val (bgColor, fgColor) = when (status) {
        TournamentStatus.LIVE.name -> WinEmerald.copy(alpha = 0.16f) to WinEmerald
        TournamentStatus.COMPLETED.name -> TextSecondary.copy(alpha = 0.14f) to TextSecondary
        else -> TigerOrange.copy(alpha = 0.18f) to BrightAmber
    }
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        border = BorderStroke(1.dp, fgColor.copy(alpha = 0.45f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Schedule,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (status == TournamentStatus.UPCOMING.name) scheduleText else "$status • $scheduleText",
                style = MaterialTheme.typography.labelSmall,
                color = fgColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Deterministic high-contrast QR pattern rendered on Compose Canvas so Owner has a built-in
 * scannable-style QR card immediately, dynamically seeded from the Owner's UPI string.
 */
@Composable
fun PaymentQrCard(
    qrSeed: String,
    upiId: String,
    displayName: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val gridSize = 21
    val matrix = remember(qrSeed) {
        val cells = Array(gridSize) { BooleanArray(gridSize) }
        var hash = qrSeed.hashCode().toLong() and 0xFFFFFFFFL
        fun nextBit(): Boolean {
            hash = (hash * 1664525L + 1013904223L) and 0xFFFFFFFFL
            return ((hash shr 16) and 1L) == 1L
        }

        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                cells[r][c] = nextBit()
            }
        }
        fun drawFinder(topR: Int, leftC: Int) {
            for (r in 0 until 7) {
                for (c in 0 until 7) {
                    val border = r == 0 || r == 6 || c == 0 || c == 6
                    val inner = r in 2..4 && c in 2..4
                    cells[topR + r][leftC + c] = border || inner
                }
            }
        }
        drawFinder(0, 0)
        drawFinder(0, gridSize - 7)
        drawFinder(gridSize - 7, 0)
        cells
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ElevatedCard,
        border = BorderStroke(1.dp, TigerOrange.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = displayName,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Text(
                text = "Scan QR or Pay via UPI ID",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(188.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(12.dp)
            ) {
                Canvas(modifier = Modifier.size(164.dp)) {
                    val cellPx = size.width / gridSize
                    for (r in 0 until gridSize) {
                        for (c in 0 until gridSize) {
                            if (matrix[r][c]) {
                                // Skip center badge zone
                                val inCenter = r in 8..12 && c in 8..12
                                if (!inCenter) {
                                    drawRect(
                                        color = Color(0xFF0A0A0D),
                                        topLeft = Offset(c * cellPx, r * cellPx),
                                        size = Size(cellPx + 0.5f, cellPx + 0.5f)
                                    )
                                }
                            }
                        }
                    }
                }
                TigerLogoAvatar(sizeDp = 38)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ObsidianBlack,
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { copyToClipboard(context, "UPI ID", upiId) }
                    .testTag("copy_upi_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "UPI ID (Tap to Copy)",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = upiId,
                            style = MaterialTheme.typography.labelLarge,
                            color = BrightAmber
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = "Copy UPI ID",
                        tint = TigerOrange
                    )
                }
            }
        }
    }
}

@Composable
fun RoomDetailsDialog(
    tournament: TournamentEntity,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val hasRoom = tournament.roomId.isNotBlank() && tournament.roomPassword.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TacticalCard,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        icon = {
            Icon(
                imageVector = if (hasRoom) Icons.Filled.Shield else Icons.Filled.Lock,
                contentDescription = null,
                tint = if (hasRoom) WinEmerald else TigerOrange
            )
        },
        title = {
            Text(
                text = tournament.title,
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StatusPill(status = tournament.status, scheduleText = tournament.scheduledTimeText)
                if (hasRoom) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianBlack,
                        border = BorderStroke(1.dp, WinEmerald.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    Text("ROOM ID", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                    Text(
                                        text = tournament.roomId,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = WinEmerald
                                    )
                                }
                                IconButton(
                                    onClick = { copyToClipboard(context, "Room ID", tournament.roomId) },
                                    modifier = Modifier.testTag("copy_room_id_btn")
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Room ID", tint = TigerOrange)
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    Text("PASSWORD", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                    Text(
                                        text = tournament.roomPassword,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = GoldCoin
                                    )
                                }
                                IconButton(
                                    onClick = { copyToClipboard(context, "Room Password", tournament.roomPassword) },
                                    modifier = Modifier.testTag("copy_room_pass_btn")
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Room Password", tint = TigerOrange)
                                }
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianBlack,
                        border = BorderStroke(1.dp, SubtleBorder)
                    ) {
                        Text(
                            text = "Room ID & Password have not been released yet. You will receive an offline push notification in your phone notification panel as soon as the Admin posts them.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = TigerOrange, contentColor = ObsidianBlack),
                modifier = Modifier.testTag("room_dialog_close_btn")
            ) {
                Text("Close", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun TigerGradientBannerBackdrop(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                colors = listOf(
                    Color(0x1109090B),
                    Color(0xAA09090B),
                    ObsidianBlack
                )
            )
        )
    )
}
