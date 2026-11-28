package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE phoneNumber = :phone LIMIT 1")
    suspend fun getUserByPhone(phone: String): UserEntity?

    @Query("SELECT * FROM users WHERE phoneNumber = :phone LIMIT 1")
    fun observeUserByPhone(phone: String): Flow<UserEntity?>

    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity)

    @Query("UPDATE users SET walletCoins = walletCoins + :delta WHERE phoneNumber = :phone")
    suspend fun adjustWalletCoins(phone: String, delta: Int)
}

@Dao
interface TournamentDao {
    @Query("SELECT * FROM tournaments ORDER BY sortOrder ASC")
    fun observeAllTournaments(): Flow<List<TournamentEntity>>

    @Query("SELECT COUNT(*) FROM tournaments")
    suspend fun countTournaments(): Int

    @Query("SELECT * FROM tournaments WHERE id = :id LIMIT 1")
    suspend fun getTournamentById(id: String): TournamentEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(tournaments: List<TournamentEntity>)

    @Update
    suspend fun updateTournament(tournament: TournamentEntity)

    @Query("UPDATE tournaments SET joinedCount = joinedCount + 1 WHERE id = :id AND joinedCount < maxPlayers")
    suspend fun incrementJoinedCountIfAvailable(id: String): Int
}

@Dao
interface RegistrationDao {
    @Query("SELECT * FROM registrations WHERE userPhone = :phone ORDER BY joinedAt DESC")
    fun observeRegistrationsForUser(phone: String): Flow<List<RegistrationEntity>>

    @Query("SELECT * FROM registrations ORDER BY joinedAt DESC")
    fun observeAllRegistrations(): Flow<List<RegistrationEntity>>

    @Query("SELECT * FROM registrations WHERE tournamentId = :tournamentId AND userPhone = :phone LIMIT 1")
    suspend fun getRegistration(tournamentId: String, phone: String): RegistrationEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRegistration(registration: RegistrationEntity)
}

@Dao
interface WalletTransactionDao {
    @Query("SELECT * FROM wallet_transactions WHERE userPhone = :phone ORDER BY createdAt DESC")
    fun observeTransactionsForUser(phone: String): Flow<List<WalletTransactionEntity>>

    @Query("SELECT * FROM wallet_transactions ORDER BY createdAt DESC")
    fun observeAllTransactions(): Flow<List<WalletTransactionEntity>>

    @Query("SELECT * FROM wallet_transactions WHERE id = :id LIMIT 1")
    suspend fun getTransactionById(id: Long): WalletTransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: WalletTransactionEntity)

    @Query("UPDATE wallet_transactions SET status = :status, adminNote = :adminNote WHERE id = :id")
    suspend fun updateTransactionStatus(id: Long, status: String, adminNote: String)
}

@Dao
interface AppConfigDao {
    @Query("SELECT * FROM app_config WHERE id = 1 LIMIT 1")
    fun observeConfig(): Flow<AppConfigEntity?>

    @Query("SELECT * FROM app_config WHERE id = 1 LIMIT 1")
    suspend fun getConfig(): AppConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConfig(config: AppConfigEntity)
}
