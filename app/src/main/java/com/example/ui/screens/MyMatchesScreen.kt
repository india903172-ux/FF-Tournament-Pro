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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.RegistrationEntity
import com.example.data.local.TournamentEntity
import com.example.ui.components.StatusPill
import com.example.ui.components.copyToClipboard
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
fun MyMatchesScreen(
    tournaments: List<TournamentEntity>,
    userRegistrations: List<RegistrationEntity>,
    onBrowseTournaments: () -> Unit
) {
    val context = LocalContext.current
    val joinedIds = remember(userRegistrations) {
        userRegistrations.map { it.tournamentId }.toSet()
    }
    val myTournaments = remember(tournaments, joinedIds) {
        tournaments.filter { it.id in joinedIds }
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
                text = "MY SOLO MATCHES",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            Text(
                text = "Room ID & Password appear here + offline push notification",
                style = MaterialTheme.typography.bodyMedium,
                color = BrightAmber
            )
        }

        if (myTournaments.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = TacticalCard,
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = TigerOrange,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No Joined Tournaments Yet",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Join Battle Royale, Lone Wolf, or Craftland solo matches to get your Room ID & Password.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onBrowseTournaments,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TigerOrange,
                                contentColor = ObsidianBlack
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("browse_matches_btn")
                        ) {
                            Text("EXPLORE TOURNAMENTS", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        } else {
            items(myTournaments, key = { it.id }) { match ->
                val hasRoom = match.roomId.isNotBlank() && match.roomPassword.isNotBlank()
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = TacticalCard,
                    border = BorderStroke(1.dp, if (hasRoom) WinEmerald.copy(alpha = 0.6f) else SubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = match.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            StatusPill(status = match.status, scheduleText = match.scheduledTimeText)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (match.perKillCoins > 0) {
                                "Solo • Entry ${match.entryCoins} | Per Kill ${match.perKillCoins} | Booyah ${match.booyahCoins}"
                            } else {
                                "Solo • Entry ${match.entryCoins} | Booyah ${match.booyahCoins} (Only Booyah)"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        if (hasRoom) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ObsidianBlack,
                                border = BorderStroke(1.dp, WinEmerald.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(
                                            Icons.Filled.VpnKey,
                                            contentDescription = null,
                                            tint = WinEmerald,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "ROOM CREDENTIALS LIVE",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = WinEmerald
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Room ID: ${match.roomId}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimary
                                        )
                                        IconButton(
                                            onClick = { copyToClipboard(context, "Room ID", match.roomId) }
                                        ) {
                                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Room ID", tint = TigerOrange)
                                        }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Password: ${match.roomPassword}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = GoldCoin
                                        )
                                        IconButton(
                                            onClick = { copyToClipboard(context, "Room Password", match.roomPassword) }
                                        ) {
                                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Password", tint = TigerOrange)
                                        }
                                    }
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ObsidianBlack,
                                border = BorderStroke(1.dp, SubtleBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = BrightAmber,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Room ID & Password pending (${match.scheduledTimeText}). Offline notification will alert you when Admin updates it.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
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
