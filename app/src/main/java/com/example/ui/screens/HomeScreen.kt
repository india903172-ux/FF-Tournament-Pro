package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.data.local.RegistrationEntity
import com.example.data.local.TournamentCategory
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentStatus
import com.example.data.local.UserEntity
import com.example.notifications.NotificationHelper
import com.example.ui.components.CoinBalanceChip
import com.example.ui.components.RoomDetailsDialog
import com.example.ui.components.StatusPill
import com.example.ui.components.TigerLogoAvatar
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

@Composable
fun HomeScreen(
    user: UserEntity,
    tournaments: List<TournamentEntity>,
    userRegistrations: List<RegistrationEntity>,
    onJoinTournament: (TournamentEntity) -> Unit,
    onOpenWallet: () -> Unit
) {
    val context = LocalContext.current
    var selectedCategory by rememberSaveable { mutableStateOf(TournamentCategory.BATTLE_ROYALE.name) }
    var activeRoomDialogTournament by remember { mutableStateOf<TournamentEntity?>(null) }
    var hasNotifPermission by remember {
        mutableStateOf(NotificationHelper.hasNotificationPermission(context))
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
    }

    val joinedTournamentIds = remember(userRegistrations) {
        userRegistrations.map { it.tournamentId }.toSet()
    }

    val categoryEnum = remember(selectedCategory) {
        TournamentCategory.entries.firstOrNull { it.name == selectedCategory }
            ?: TournamentCategory.BATTLE_ROYALE
    }

    val filteredTournaments = remember(tournaments, selectedCategory) {
        tournaments.filter { it.category == selectedCategory }
    }

    val bannerRes = when (categoryEnum) {
        TournamentCategory.BATTLE_ROYALE -> R.drawable.img_banner_br
        TournamentCategory.LONE_WOLF -> R.drawable.img_banner_lw
        TournamentCategory.CRAFTLAND -> R.drawable.img_banner_craftland
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .statusBarsPadding()
    ) {
        // Top Brand + Wallet Bar
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    TigerLogoAvatar(sizeDp = 44)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "FREE FIRE ARENA",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${user.ffName} • UID ${user.ffUid}",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrightAmber,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                CoinBalanceChip(
                    coins = user.walletCoins,
                    onClick = onOpenWallet
                )
            }
        }

        // Offline Notification Permission Prompt on Android 13+
        if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = TigerOrange.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, TigerOrange.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.NotificationsActive,
                                contentDescription = null,
                                tint = BrightAmber
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Allow notifications to get offline Room ID & Password alerts.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TigerOrange,
                                contentColor = ObsidianBlack
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("enable_notif_btn")
                        ) {
                            Text("Allow", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 3 Tournament Mode Selector Chips
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                TournamentCategory.entries.forEach { cat ->
                    val isSelected = cat.name == selectedCategory
                    Surface(
                        onClick = { selectedCategory = cat.name },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) TigerOrange else TacticalCard,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) TigerOrange else SubtleBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("category_tab_${cat.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                            Text(
                                text = cat.displayName,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) ObsidianBlack else TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Esports Category Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
                    .clip(RoundedCornerShape(18.dp))
            ) {
                Image(
                    painter = painterResource(id = bannerRes),
                    contentDescription = "${categoryEnum.displayName} Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    ObsidianBlack.copy(alpha = 0.88f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = TigerOrange
                    ) {
                        Text(
                            text = "SOLO ONLY • MAX 30 PLAYERS",
                            style = MaterialTheme.typography.labelSmall,
                            color = ObsidianBlack,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = categoryEnum.displayName.uppercase(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = categoryEnum.ruleSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = BrightAmber
                    )
                }
            }
        }

        // Tournament Cards
        items(filteredTournaments, key = { it.id }) { tournament ->
            val isJoined = tournament.id in joinedTournamentIds
            TournamentCard(
                tournament = tournament,
                isJoined = isJoined,
                onJoin = { onJoinTournament(tournament) },
                onViewRoom = { activeRoomDialogTournament = tournament }
            )
        }
    }

    activeRoomDialogTournament?.let { t ->
        RoomDetailsDialog(
            tournament = t,
            onDismiss = { activeRoomDialogTournament = null }
        )
    }
}

@Composable
private fun TournamentCard(
    tournament: TournamentEntity,
    isJoined: Boolean,
    onJoin: () -> Unit,
    onViewRoom: () -> Unit
) {
    val isFull = tournament.joinedCount >= tournament.maxPlayers
    val hasRoomCredentials = tournament.roomId.isNotBlank() && tournament.roomPassword.isNotBlank()
    val progress = (tournament.joinedCount.toFloat() / tournament.maxPlayers.toFloat()).coerceIn(0f, 1f)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = TacticalCard,
        border = BorderStroke(
            1.dp,
            if (isJoined) WinEmerald.copy(alpha = 0.55f) else SubtleBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tournament_card_${tournament.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.SportsEsports,
                        contentDescription = null,
                        tint = TigerOrange,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tournament.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                StatusPill(status = tournament.status, scheduleText = tournament.scheduledTimeText)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Prize & Entry Grid
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                MetricBox(
                    label = "ENTRY FEE",
                    value = "${tournament.entryCoins} Coins",
                    valueColor = GoldCoin,
                    modifier = Modifier.weight(1f)
                )
                if (tournament.perKillCoins > 0) {
                    MetricBox(
                        label = "PER KILL",
                        value = "${tournament.perKillCoins} Coins",
                        valueColor = BrightAmber,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    MetricBox(
                        label = "FORMAT",
                        value = "Only Booyah",
                        valueColor = TextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                }
                MetricBox(
                    label = "BOOYAH PRIZE",
                    value = "${tournament.booyahCoins} Coins",
                    valueColor = WinEmerald,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Player Slots Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Groups,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Solo Slots: ${tournament.joinedCount} / ${tournament.maxPlayers}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }
                Text(
                    text = if (isFull) "FULL" else "${tournament.maxPlayers - tournament.joinedCount} Left",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isFull) TigerOrange else WinEmerald
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = TigerOrange,
                trackColor = ObsidianBlack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(50))
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isJoined) {
                    OutlinedButton(
                        onClick = onViewRoom,
                        border = BorderStroke(1.dp, if (hasRoomCredentials) WinEmerald else TigerOrange),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("view_room_btn_${tournament.id}")
                    ) {
                        Icon(
                            imageVector = if (hasRoomCredentials) Icons.Filled.VpnKey else Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = if (hasRoomCredentials) WinEmerald else BrightAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (hasRoomCredentials) "JOINED • VIEW ROOM ID & PASS" else "JOINED • ROOM UPCOMING",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (hasRoomCredentials) WinEmerald else BrightAmber
                        )
                    }
                } else {
                    val canJoin = !isFull && tournament.status != TournamentStatus.COMPLETED.name
                    Button(
                        onClick = onJoin,
                        enabled = canJoin,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TigerOrange,
                            contentColor = ObsidianBlack,
                            disabledContainerColor = ElevatedCard,
                            disabledContentColor = TextSecondary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("join_btn_${tournament.id}")
                    ) {
                        Text(
                            text = when {
                                tournament.status == TournamentStatus.COMPLETED.name -> "MATCH COMPLETED"
                                isFull -> "SLOTS FULL (30/30)"
                                else -> "JOIN SOLO MATCH (${tournament.entryCoins} COINS)"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = ObsidianBlack,
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
