package com.example.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.example.data.local.AppConfigEntity
import com.example.data.local.AppDatabase
import com.example.data.local.RegistrationEntity
import com.example.data.local.SessionManager
import com.example.data.local.TournamentCategory
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentStatus
import com.example.data.local.UserEntity
import com.example.data.local.WalletTransactionEntity
import com.example.notifications.NotificationHelper
import kotlinx.coroutines.flow.Flow
import java.security.MessageDigest

class TournamentRepository(
    private val context: Context,
    private val db: AppDatabase,
    private val sessionManager: SessionManager
) {
    companion object {
        // Admin Panel Control Key provided to owner
        const val ADMIN_CONTROL_KEY = "FF-TIGER-2026"
        const val MIN_ADD_COINS = 10
        const val MIN_WITHDRAW_COINS = 50
    }

    private val userDao = db.userDao()
    private val tournamentDao = db.tournamentDao()
    private val registrationDao = db.registrationDao()
    private val walletDao = db.walletTransactionDao()
    private val configDao = db.appConfigDao()

    val loggedInPhone: Flow<String?> = sessionManager.loggedInPhone
    val isAdminUnlocked: Flow<Boolean> = sessionManager.isAdminUnlocked
    val allTournaments: Flow<List<TournamentEntity>> = tournamentDao.observeAllTournaments()
    val allTransactions: Flow<List<WalletTransactionEntity>> = walletDao.observeAllTransactions()
    val allUsers: Flow<List<UserEntity>> = userDao.observeAllUsers()
    val allRegistrations: Flow<List<RegistrationEntity>> = registrationDao.observeAllRegistrations()
    val appConfig: Flow<AppConfigEntity?> = configDao.observeConfig()

    fun observeUser(phone: String): Flow<UserEntity?> = userDao.observeUserByPhone(phone)
    fun observeUserRegistrations(phone: String): Flow<List<RegistrationEntity>> =
        registrationDao.observeRegistrationsForUser(phone)
    fun observeUserTransactions(phone: String): Flow<List<WalletTransactionEntity>> =
        walletDao.observeTransactionsForUser(phone)

    suspend fun ensureSeeded() {
        if (tournamentDao.countTournaments() == 0) {
            tournamentDao.insertAll(defaultTournaments())
        }
        if (configDao.getConfig() == null) {
            configDao.upsertConfig(AppConfigEntity())
        }
    }

    suspend fun registerUser(
        rawPhone: String,
        password: String,
        rawFfUid: String,
        rawFfName: String
    ): Result<UserEntity> {
        val phone = rawPhone.filter { it.isDigit() }
        val ffUid = rawFfUid.trim()
        val ffName = rawFfName.trim()

        if (phone.length < 10) {
            return Result.failure(IllegalArgumentException("Enter a valid 10-digit phone number."))
        }
        if (password.length < 4) {
            return Result.failure(IllegalArgumentException("Password must be at least 4 characters."))
        }
        if (ffUid.length < 5 || !ffUid.all { it.isDigit() }) {
            return Result.failure(IllegalArgumentException("Enter a valid numeric Free Fire UID."))
        }
        if (ffName.length < 2) {
            return Result.failure(IllegalArgumentException("Enter your Free Fire Name."))
        }

        val existing = userDao.getUserByPhone(phone)
        if (existing != null) {
            return Result.failure(
                IllegalStateException("Account already exists for this phone number. Second account is not allowed.")
            )
        }

        val newUser = UserEntity(
            phoneNumber = phone,
            passwordHash = hashPassword(phone, password),
            ffUid = ffUid,
            ffName = ffName,
            walletCoins = 0
        )
        userDao.insertUser(newUser)
        sessionManager.saveLogin(phone)
        return Result.success(newUser)
    }

    suspend fun loginUser(rawPhone: String, password: String): Result<UserEntity> {
        val phone = rawPhone.filter { it.isDigit() }
        if (phone.length < 10) {
            return Result.failure(IllegalArgumentException("Enter a valid 10-digit phone number."))
        }
        if (password.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter your password."))
        }
        val user = userDao.getUserByPhone(phone)
            ?: return Result.failure(IllegalArgumentException("No account found with this phone number."))

        if (user.passwordHash != hashPassword(phone, password)) {
            return Result.failure(IllegalArgumentException("Incorrect password."))
        }
        sessionManager.saveLogin(phone)
        return Result.success(user)
    }

    suspend fun logout() {
        sessionManager.logout()
    }

    suspend fun joinTournament(tournamentId: String, userPhone: String): Result<String> {
        return try {
            db.withTransaction {
                val user = userDao.getUserByPhone(userPhone)
                    ?: throw IllegalStateException("User session not found.")
                val tournament = tournamentDao.getTournamentById(tournamentId)
                    ?: throw IllegalStateException("Tournament not found.")

                if (tournament.status == TournamentStatus.COMPLETED.name) {
                    throw IllegalStateException("This match has already ended.")
                }

                val existingReg = registrationDao.getRegistration(tournamentId, userPhone)
                if (existingReg != null) {
                    throw IllegalStateException("You have already joined this solo match.")
                }

                if (tournament.joinedCount >= tournament.maxPlayers) {
                    throw IllegalStateException("Match is full (Max 30 Solo Players).")
                }

                if (user.walletCoins < tournament.entryCoins) {
                    throw IllegalStateException(
                        "Insufficient Coins! Need ${tournament.entryCoins} Coins (1 Coin = ₹1). Add Coins to join."
                    )
                }

                val updatedRows = tournamentDao.incrementJoinedCountIfAvailable(tournamentId)
                if (updatedRows == 0) {
                    throw IllegalStateException("Match slots just filled up (30/30).")
                }

                userDao.adjustWalletCoins(userPhone, -tournament.entryCoins)
                registrationDao.insertRegistration(
                    RegistrationEntity(
                        tournamentId = tournamentId,
                        userPhone = userPhone,
                        ffUid = user.ffUid,
                        ffName = user.ffName
                    )
                )
                walletDao.insertTransaction(
                    WalletTransactionEntity(
                        userPhone = userPhone,
                        type = "ENTRY_FEE",
                        amountCoins = tournament.entryCoins,
                        method = "TOURNAMENT",
                        details = "${tournament.title} (Solo Slot)",
                        status = "COMPLETED"
                    )
                )
            }
            Result.success("Joined Solo Match! Room ID & Password notification will arrive once Admin posts it.")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun requestAddCoins(userPhone: String, amountCoins: Int, utrRef: String): Result<String> {
        if (amountCoins < MIN_ADD_COINS) {
            return Result.failure(IllegalArgumentException("Minimum Add is $MIN_ADD_COINS Coins."))
        }
        val cleanRef = utrRef.trim()
        if (cleanRef.length < 4) {
            return Result.failure(IllegalArgumentException("Enter UPI Transaction / UTR Reference ID."))
        }
        walletDao.insertTransaction(
            WalletTransactionEntity(
                userPhone = userPhone,
                type = "ADD_COINS",
                amountCoins = amountCoins,
                method = "UPI_QR",
                details = "UTR/Ref: $cleanRef",
                adminNote = "Pending Owner Verification",
                status = "PENDING"
            )
        )
        return Result.success("Add Coins request ($amountCoins Coins) submitted! Admin will approve shortly.")
    }

    suspend fun requestWithdraw(
        userPhone: String,
        amountCoins: Int,
        method: String,
        destination: String
    ): Result<String> {
        if (amountCoins < MIN_WITHDRAW_COINS) {
            return Result.failure(IllegalArgumentException("Minimum Withdraw is $MIN_WITHDRAW_COINS Coins."))
        }
        val cleanDest = destination.trim()
        if (cleanDest.length < 4) {
            val hint = if (method == "PLAY_STORE") {
                "Enter contact number or note for Play Store Redeem Code."
            } else {
                "Enter valid Paytm number or UPI ID."
            }
            return Result.failure(IllegalArgumentException(hint))
        }

        return try {
            db.withTransaction {
                val user = userDao.getUserByPhone(userPhone)
                    ?: throw IllegalStateException("User not found.")
                if (user.walletCoins < amountCoins) {
                    throw IllegalStateException("Insufficient wallet balance (${user.walletCoins} Coins).")
                }
                userDao.adjustWalletCoins(userPhone, -amountCoins)
                walletDao.insertTransaction(
                    WalletTransactionEntity(
                        userPhone = userPhone,
                        type = "WITHDRAW",
                        amountCoins = amountCoins,
                        method = method,
                        details = cleanDest,
                        adminNote = "Approval within 24 hours",
                        status = "PENDING"
                    )
                )
            }
            Result.success("Withdraw request for $amountCoins Coins submitted! Approval within 24 hours.")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun verifyAndUnlockAdmin(key: String): Boolean {
        val matched = key.trim() == ADMIN_CONTROL_KEY
        if (matched) {
            sessionManager.setAdminUnlocked(true)
        }
        return matched
    }

    suspend fun lockAdmin() {
        sessionManager.setAdminUnlocked(false)
    }

    suspend fun updateTournamentRoomAndNotify(
        tournamentId: String,
        roomId: String,
        roomPassword: String,
        scheduledTimeText: String,
        status: String
    ): Result<String> {
        val tournament = tournamentDao.getTournamentById(tournamentId)
            ?: return Result.failure(IllegalStateException("Tournament not found."))

        val cleanRoomId = roomId.trim()
        val cleanPassword = roomPassword.trim()
        val cleanSchedule = scheduledTimeText.trim().ifEmpty { "Upcoming 8:00 PM" }

        val updated = tournament.copy(
            roomId = cleanRoomId,
            roomPassword = cleanPassword,
            scheduledTimeText = cleanSchedule,
            status = status
        )
        tournamentDao.updateTournament(updated)

        if (cleanRoomId.isNotEmpty() && cleanPassword.isNotEmpty()) {
            val notified = NotificationHelper.sendRoomNotification(
                context = context,
                tournamentTitle = updated.title,
                roomId = cleanRoomId,
                roomPassword = cleanPassword,
                scheduleText = cleanSchedule
            )
            return if (notified) {
                Result.success("Room ID & Password saved! Offline Push Notification sent to notification panel.")
            } else {
                Result.success("Room ID & Password saved! Enable notification permission on device to view banner alerts.")
            }
        }
        return Result.success("Tournament updated ($status • $cleanSchedule).")
    }

    suspend fun processTransactionByAdmin(
        txId: Long,
        approve: Boolean,
        adminNote: String
    ): Result<String> {
        return try {
            db.withTransaction {
                val tx = walletDao.getTransactionById(txId)
                    ?: throw IllegalStateException("Transaction not found.")
                if (tx.status != "PENDING") {
                    throw IllegalStateException("Transaction already processed.")
                }

                val finalStatus = if (approve) "APPROVED" else "REJECTED"
                val note = adminNote.trim().ifEmpty {
                    if (approve) "Approved by Admin" else "Rejected by Admin"
                }

                if (tx.type == "ADD_COINS" && approve) {
                    userDao.adjustWalletCoins(tx.userPhone, tx.amountCoins)
                } else if (tx.type == "WITHDRAW" && !approve) {
                    // Refund held coins on withdraw rejection
                    userDao.adjustWalletCoins(tx.userPhone, tx.amountCoins)
                }

                walletDao.updateTransactionStatus(txId, finalStatus, note)
            }
            Result.success(if (approve) "Request approved." else "Request rejected.")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun awardPrizeCoins(
        userPhone: String,
        tournamentTitle: String,
        amountCoins: Int,
        reason: String
    ): Result<String> {
        if (amountCoins <= 0) {
            return Result.failure(IllegalArgumentException("Prize coins must be greater than 0."))
        }
        db.withTransaction {
            userDao.adjustWalletCoins(userPhone, amountCoins)
            walletDao.insertTransaction(
                WalletTransactionEntity(
                    userPhone = userPhone,
                    type = "WINNING",
                    amountCoins = amountCoins,
                    method = "TOURNAMENT",
                    details = "$tournamentTitle • $reason",
                    adminNote = "Credited by Admin",
                    status = "COMPLETED"
                )
            )
        }
        return Result.success("Credited $amountCoins Coins to $userPhone!")
    }

    suspend fun updatePaymentConfig(upiId: String, qrDisplayName: String): Result<String> {
        val cleanUpi = upiId.trim()
        val cleanName = qrDisplayName.trim().ifEmpty { "FF Tiger Tournament" }
        if (!cleanUpi.contains("@")) {
            return Result.failure(IllegalArgumentException("Enter a valid UPI ID (e.g. name@upi)."))
        }
        val encodedName = cleanName.replace(" ", "%20")
        val seed = "upi://pay?pa=$cleanUpi&pn=$encodedName&cu=INR"
        configDao.upsertConfig(
            AppConfigEntity(
                id = 1,
                upiId = cleanUpi,
                qrDisplayName = cleanName,
                qrSeed = seed
            )
        )
        return Result.success("Payment QR & UPI ID updated!")
    }

    private fun hashPassword(phone: String, password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest("ff_tiger_salt_${phone}_$password".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun defaultTournaments(): List<TournamentEntity> = listOf(
        // A) BATTLE ROYALE (Per Kill + Booyah)
        TournamentEntity(
            id = "br_10",
            category = TournamentCategory.BATTLE_ROYALE.name,
            title = "Battle Royale Solo #1",
            entryCoins = 10,
            perKillCoins = 5,
            booyahCoins = 50,
            maxPlayers = 30,
            scheduledTimeText = "Upcoming 8:00 PM",
            status = TournamentStatus.UPCOMING.name,
            sortOrder = 1
        ),
        TournamentEntity(
            id = "br_12",
            category = TournamentCategory.BATTLE_ROYALE.name,
            title = "Battle Royale Solo #2",
            entryCoins = 12,
            perKillCoins = 6,
            booyahCoins = 60,
            maxPlayers = 30,
            scheduledTimeText = "Upcoming 8:00 PM",
            status = TournamentStatus.UPCOMING.name,
            sortOrder = 2
        ),
        TournamentEntity(
            id = "br_16",
            category = TournamentCategory.BATTLE_ROYALE.name,
            title = "Battle Royale Solo #3",
            entryCoins = 16,
            perKillCoins = 8,
            booyahCoins = 80,
            maxPlayers = 30,
            scheduledTimeText = "Upcoming 8:00 PM",
            status = TournamentStatus.UPCOMING.name,
            sortOrder = 3
        ),
        TournamentEntity(
            id = "br_20",
            category = TournamentCategory.BATTLE_ROYALE.name,
            title = "Battle Royale Solo #4",
            entryCoins = 20,
            perKillCoins = 10,
            booyahCoins = 100,
            maxPlayers = 30,
            scheduledTimeText = "Upcoming 8:00 PM",
            status = TournamentStatus.UPCOMING.name,
            sortOrder = 4
        ),

        // B) LONE WOLF (Only Booyah)
        TournamentEntity(
            id = "lw_10",
            category = TournamentCategory.LONE_WOLF.name,
            title = "Lone Wolf Solo #1",
            entryCoins = 10,
            perKillCoins = 0,
            booyahCoins = 15,
            maxPlayers = 30,
            scheduledTimeText = "Upcoming 8:00 PM",
            status = TournamentStatus.UPCOMING.name,
            sortOrder = 5
        ),
        TournamentEntity(
            id = "lw_8",
            category = TournamentCategory.LONE_WOLF.name,
            title = "Lone Wolf Solo #2",
            entryCoins = 8,
            perKillCoins = 0,
            booyahCoins = 12,
            maxPlayers = 30,
            scheduledTimeText = "Upcoming 8:00 PM",
            status = TournamentStatus.UPCOMING.name,
            sortOrder = 6
        ),
        TournamentEntity(
            id = "lw_14",
            category = TournamentCategory.LONE_WOLF.name,
            title = "Lone Wolf Solo #3",
            entryCoins = 14,
            perKillCoins = 0,
            booyahCoins = 21,
            maxPlayers = 30,
            scheduledTimeText = "Upcoming 8:00 PM",
            status = TournamentStatus.UPCOMING.name,
            sortOrder = 7
        ),
        TournamentEntity(
            id = "lw_20",
            category = TournamentCategory.LONE_WOLF.name,
            title = "Lone Wolf Solo #4",
            entryCoins = 20,
            perKillCoins = 0,
            booyahCoins = 30,
            maxPlayers = 30,
            scheduledTimeText = "Upcoming 8:00 PM",
            status = TournamentStatus.UPCOMING.name,
            sortOrder = 8
        ),

        // C) CRAFTLAND (Only Booyah)
        TournamentEntity(
            id = "cl_10",
            category = TournamentCategory.CRAFTLAND.name,
            title = "Craftland Solo #1",
            entryCoins = 10,
            perKillCoins = 0,
            booyahCoins = 15,
            maxPlayers = 30,
            scheduledTimeText = "Upcoming 8:00 PM",
            status = TournamentStatus.UPCOMING.name,
            sortOrder = 9
        ),
        TournamentEntity(
            id = "cl_8",
            category = TournamentCategory.CRAFTLAND.name,
            title = "Craftland Solo #2",
            entryCoins = 8,
            perKillCoins = 0,
            booyahCoins = 12,
            maxPlayers = 30,
            scheduledTimeText = "Upcoming 8:00 PM",
            status = TournamentStatus.UPCOMING.name,
            sortOrder = 10
        ),
        TournamentEntity(
            id = "cl_14",
            category = TournamentCategory.CRAFTLAND.name,
            title = "Craftland Solo #3",
            entryCoins = 14,
            perKillCoins = 0,
            booyahCoins = 21,
            maxPlayers = 30,
            scheduledTimeText = "Upcoming 8:00 PM",
            status = TournamentStatus.UPCOMING.name,
            sortOrder = 11
        ),
        TournamentEntity(
            id = "cl_20",
            category = TournamentCategory.CRAFTLAND.name,
            title = "Craftland Solo #4",
            entryCoins = 20,
            perKillCoins = 0,
            booyahCoins = 30,
            maxPlayers = 30,
            scheduledTimeText = "Upcoming 8:00 PM",
            status = TournamentStatus.UPCOMING.name,
            sortOrder = 12
        )
    )
}
