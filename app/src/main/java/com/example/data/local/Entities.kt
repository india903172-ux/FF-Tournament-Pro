package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class TournamentCategory(val displayName: String, val ruleSummary: String) {
    BATTLE_ROYALE("Battle Royale", "Solo Only • Max 30 Players • Per Kill + Booyah"),
    LONE_WOLF("Lone Wolf", "Solo Only • Max 30 Players • Only Booyah"),
    CRAFTLAND("Craftland", "Solo Only • Max 30 Players • Only Booyah")
}

enum class TournamentStatus(val label: String) {
    UPCOMING("UPCOMING"),
    LIVE("LIVE"),
    COMPLETED("COMPLETED")
}

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val phoneNumber: String,
    val passwordHash: String,
    val ffUid: String,
    val ffName: String,
    val walletCoins: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tournaments")
data class TournamentEntity(
    @PrimaryKey val id: String,
    val category: String, // BATTLE_ROYALE, LONE_WOLF, CRAFTLAND
    val title: String,
    val entryCoins: Int,
    val perKillCoins: Int,
    val booyahCoins: Int,
    val maxPlayers: Int = 30,
    val joinedCount: Int = 0,
    val scheduledTimeText: String = "Upcoming 8:00 PM",
    val status: String = TournamentStatus.UPCOMING.name,
    val roomId: String = "",
    val roomPassword: String = "",
    val sortOrder: Int = 0
)

@Entity(
    tableName = "registrations",
    indices = [Index(value = ["tournamentId", "userPhone"], unique = true)]
)
data class RegistrationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tournamentId: String,
    val userPhone: String,
    val ffUid: String,
    val ffName: String,
    val joinedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wallet_transactions")
data class WalletTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userPhone: String,
    val type: String, // ADD_COINS, WITHDRAW, ENTRY_FEE, WINNING
    val amountCoins: Int,
    val method: String, // UPI_QR, PLAY_STORE, PAYTM_UPI, TOURNAMENT
    val details: String,
    val adminNote: String = "",
    val status: String, // PENDING, APPROVED, REJECTED, COMPLETED
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_config")
data class AppConfigEntity(
    @PrimaryKey val id: Int = 1,
    val upiId: String = "ffarena.owner@upi",
    val qrDisplayName: String = "FF Tiger Tournament",
    val qrSeed: String = "upi://pay?pa=ffarena.owner@upi&pn=FFTigerTournament&cu=INR"
)
