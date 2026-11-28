package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppConfigEntity
import com.example.data.local.AppDatabase
import com.example.data.local.RegistrationEntity
import com.example.data.local.SessionManager
import com.example.data.local.TournamentEntity
import com.example.data.local.UserEntity
import com.example.data.local.WalletTransactionEntity
import com.example.data.repository.TournamentRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AuthSessionState {
    data object Loading : AuthSessionState
    data object Unauthenticated : AuthSessionState
    data class Authenticated(val user: UserEntity) : AuthSessionState
}

data class ArenaUiState(
    val authState: AuthSessionState = AuthSessionState.Loading,
    val tournaments: List<TournamentEntity> = emptyList(),
    val userRegistrations: List<RegistrationEntity> = emptyList(),
    val userTransactions: List<WalletTransactionEntity> = emptyList(),
    val appConfig: AppConfigEntity = AppConfigEntity(),
    val isAdminUnlocked: Boolean = false,
    val allTransactionsForAdmin: List<WalletTransactionEntity> = emptyList(),
    val allUsersForAdmin: List<UserEntity> = emptyList(),
    val allRegistrationsForAdmin: List<RegistrationEntity> = emptyList(),
    val isBusy: Boolean = false
)

sealed interface UiEvent {
    data class Message(val text: String, val isError: Boolean = false) : UiEvent
    data object NavigateToWalletAddCoins : UiEvent
    data object AdminUnlockedSuccess : UiEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TournamentRepository(
        context = application.applicationContext,
        db = AppDatabase.getInstance(application),
        sessionManager = SessionManager(application)
    )

    private val isBusy = MutableStateFlow(false)
    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    private val activeUserFlow = repository.loggedInPhone.flatMapLatest { phone ->
        if (phone.isNullOrBlank()) {
            flowOf<AuthSessionState>(AuthSessionState.Unauthenticated)
        } else {
            repository.observeUser(phone).flatMapLatest { user ->
                if (user != null) {
                    flowOf(AuthSessionState.Authenticated(user))
                } else {
                    flowOf(AuthSessionState.Unauthenticated)
                }
            }
        }
    }

    private val userRegsFlow = repository.loggedInPhone.flatMapLatest { phone ->
        if (phone.isNullOrBlank()) flowOf(emptyList()) else repository.observeUserRegistrations(phone)
    }

    private val userTxFlow = repository.loggedInPhone.flatMapLatest { phone ->
        if (phone.isNullOrBlank()) flowOf(emptyList()) else repository.observeUserTransactions(phone)
    }

    private val coreUserFlow = combine(
        activeUserFlow,
        repository.allTournaments,
        userRegsFlow,
        userTxFlow,
        repository.appConfig
    ) { auth, tournaments, regs, txs, config ->
        CoreSlice(auth, tournaments, regs, txs, config ?: AppConfigEntity())
    }

    private val adminSliceFlow = combine(
        repository.isAdminUnlocked,
        repository.allTransactions,
        repository.allUsers,
        repository.allRegistrations,
        isBusy
    ) { adminUnlocked, allTxs, allUsers, allRegs, busy ->
        AdminSlice(adminUnlocked, allTxs, allUsers, allRegs, busy)
    }

    val uiState: StateFlow<ArenaUiState> = combine(coreUserFlow, adminSliceFlow) { core, admin ->
        ArenaUiState(
            authState = core.auth,
            tournaments = core.tournaments,
            userRegistrations = core.regs,
            userTransactions = core.txs,
            appConfig = core.config,
            isAdminUnlocked = admin.adminUnlocked,
            allTransactionsForAdmin = if (admin.adminUnlocked) admin.allTxs else emptyList(),
            allUsersForAdmin = if (admin.adminUnlocked) admin.allUsers else emptyList(),
            allRegistrationsForAdmin = if (admin.adminUnlocked) admin.allRegs else emptyList(),
            isBusy = admin.busy
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ArenaUiState()
    )

    fun register(phone: String, password: String, ffUid: String, ffName: String) {
        viewModelScope.launch {
            isBusy.value = true
            val result = repository.registerUser(phone, password, ffUid, ffName)
            isBusy.value = false
            result.fold(
                onSuccess = { _events.emit(UiEvent.Message("Account created! Welcome ${it.ffName}")) },
                onFailure = { _events.emit(UiEvent.Message(it.message ?: "Sign up failed", isError = true)) }
            )
        }
    }

    fun login(phone: String, password: String) {
        viewModelScope.launch {
            isBusy.value = true
            val result = repository.loginUser(phone, password)
            isBusy.value = false
            result.fold(
                onSuccess = { _events.emit(UiEvent.Message("Welcome back, ${it.ffName}!")) },
                onFailure = { _events.emit(UiEvent.Message(it.message ?: "Login failed", isError = true)) }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
        }
    }

    fun joinTournament(tournament: TournamentEntity) {
        val auth = uiState.value.authState
        if (auth !is AuthSessionState.Authenticated) return
        viewModelScope.launch {
            isBusy.value = true
            val result = repository.joinTournament(tournament.id, auth.user.phoneNumber)
            isBusy.value = false
            result.fold(
                onSuccess = { msg -> _events.emit(UiEvent.Message(msg)) },
                onFailure = { err ->
                    val text = err.message ?: "Unable to join match"
                    _events.emit(UiEvent.Message(text, isError = true))
                    if (text.contains("Insufficient Coins", ignoreCase = true)) {
                        _events.emit(UiEvent.NavigateToWalletAddCoins)
                    }
                }
            )
        }
    }

    fun requestAddCoins(amountCoins: Int, utrRef: String) {
        val auth = uiState.value.authState
        if (auth !is AuthSessionState.Authenticated) return
        viewModelScope.launch {
            isBusy.value = true
            val result = repository.requestAddCoins(auth.user.phoneNumber, amountCoins, utrRef)
            isBusy.value = false
            result.fold(
                onSuccess = { _events.emit(UiEvent.Message(it)) },
                onFailure = { _events.emit(UiEvent.Message(it.message ?: "Failed", isError = true)) }
            )
        }
    }

    fun requestWithdraw(amountCoins: Int, method: String, destination: String) {
        val auth = uiState.value.authState
        if (auth !is AuthSessionState.Authenticated) return
        viewModelScope.launch {
            isBusy.value = true
            val result = repository.requestWithdraw(auth.user.phoneNumber, amountCoins, method, destination)
            isBusy.value = false
            result.fold(
                onSuccess = { _events.emit(UiEvent.Message(it)) },
                onFailure = { _events.emit(UiEvent.Message(it.message ?: "Failed", isError = true)) }
            )
        }
    }

    fun unlockAdmin(key: String) {
        viewModelScope.launch {
            val ok = repository.verifyAndUnlockAdmin(key)
            if (ok) {
                _events.emit(UiEvent.Message("Admin Panel Unlocked"))
                _events.emit(UiEvent.AdminUnlockedSuccess)
            } else {
                _events.emit(UiEvent.Message("Invalid Admin Panel Control Key", isError = true))
            }
        }
    }

    fun lockAdmin() {
        viewModelScope.launch {
            repository.lockAdmin()
            _events.emit(UiEvent.Message("Admin Panel locked"))
        }
    }

    fun updateTournamentRoomAndNotify(
        tournamentId: String,
        roomId: String,
        roomPassword: String,
        scheduledTimeText: String,
        status: String
    ) {
        viewModelScope.launch {
            isBusy.value = true
            val result = repository.updateTournamentRoomAndNotify(
                tournamentId = tournamentId,
                roomId = roomId,
                roomPassword = roomPassword,
                scheduledTimeText = scheduledTimeText,
                status = status
            )
            isBusy.value = false
            result.fold(
                onSuccess = { _events.emit(UiEvent.Message(it)) },
                onFailure = { _events.emit(UiEvent.Message(it.message ?: "Update failed", isError = true)) }
            )
        }
    }

    fun processTransaction(txId: Long, approve: Boolean, adminNote: String) {
        viewModelScope.launch {
            val result = repository.processTransactionByAdmin(txId, approve, adminNote)
            result.fold(
                onSuccess = { _events.emit(UiEvent.Message(it)) },
                onFailure = { _events.emit(UiEvent.Message(it.message ?: "Action failed", isError = true)) }
            )
        }
    }

    fun awardPrize(userPhone: String, tournamentTitle: String, amountCoins: Int, reason: String) {
        viewModelScope.launch {
            val result = repository.awardPrizeCoins(userPhone, tournamentTitle, amountCoins, reason)
            result.fold(
                onSuccess = { _events.emit(UiEvent.Message(it)) },
                onFailure = { _events.emit(UiEvent.Message(it.message ?: "Credit failed", isError = true)) }
            )
        }
    }

    fun updatePaymentConfig(upiId: String, qrDisplayName: String) {
        viewModelScope.launch {
            val result = repository.updatePaymentConfig(upiId, qrDisplayName)
            result.fold(
                onSuccess = { _events.emit(UiEvent.Message(it)) },
                onFailure = { _events.emit(UiEvent.Message(it.message ?: "Update failed", isError = true)) }
            )
        }
    }

    private data class CoreSlice(
        val auth: AuthSessionState,
        val tournaments: List<TournamentEntity>,
        val regs: List<RegistrationEntity>,
        val txs: List<WalletTransactionEntity>,
        val config: AppConfigEntity
    )

    private data class AdminSlice(
        val adminUnlocked: Boolean,
        val allTxs: List<WalletTransactionEntity>,
        val allUsers: List<UserEntity>,
        val allRegs: List<RegistrationEntity>,
        val busy: Boolean
    )
}
