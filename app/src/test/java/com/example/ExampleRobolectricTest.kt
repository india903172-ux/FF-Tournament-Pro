package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.SessionManager
import com.example.data.local.TournamentCategory
import com.example.data.local.TournamentStatus
import com.example.data.repository.TournamentRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var repository: TournamentRepository

    @Before
    fun setup() = runBlocking {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = TournamentRepository(context, db, SessionManager(context))
        repository.ensureSeeded()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `app name matches Free Fire Tournament App`() {
        val appName = context.getString(R.string.app_name)
        assertEquals("Free Fire Tournament App", appName)
    }

    @Test
    fun `signup blocks duplicate phone number and starts wallet at 0 coins`() = runBlocking {
        val first = repository.registerUser("9876543210", "pass123", "11223344", "TigerPro")
        assertTrue(first.isSuccess)
        assertEquals(0, first.getOrThrow().walletCoins)

        val duplicate = repository.registerUser("9876543210", "otherpass", "99887766", "TigerTwo")
        assertTrue(duplicate.isFailure)
    }

    @Test
    fun `seeded tournaments match Battle Royale, Lone Wolf, and Craftland specs`() = runBlocking {
        val list = repository.allTournaments.first()
        assertEquals(12, list.size)
        assertTrue(list.all { it.maxPlayers == 30 })
        assertTrue(list.all { it.status == TournamentStatus.UPCOMING.name })
        assertTrue(list.all { it.scheduledTimeText == "Upcoming 8:00 PM" })

        val br = list.filter { it.category == TournamentCategory.BATTLE_ROYALE.name }
        assertEquals(4, br.size)
        assertEquals(listOf(10, 12, 16, 20), br.map { it.entryCoins })
        assertEquals(listOf(5, 6, 8, 10), br.map { it.perKillCoins })
        assertEquals(listOf(50, 60, 80, 100), br.map { it.booyahCoins })

        val lw = list.filter { it.category == TournamentCategory.LONE_WOLF.name }
        assertEquals(4, lw.size)
        assertTrue(lw.all { it.perKillCoins == 0 })
        assertEquals(listOf(15, 12, 21, 30), lw.map { it.booyahCoins })

        val cl = list.filter { it.category == TournamentCategory.CRAFTLAND.name }
        assertEquals(4, cl.size)
        assertTrue(cl.all { it.perKillCoins == 0 })
        assertEquals(listOf(15, 12, 21, 30), cl.map { it.booyahCoins })
    }

    @Test
    fun `wallet enforces min 10 add and min 50 withdraw and admin approval flow`() = runBlocking {
        repository.registerUser("9123456789", "secret", "55667788", "AlphaFF")

        val tooSmallAdd = repository.requestAddCoins("9123456789", 5, "UTR12345")
        assertTrue(tooSmallAdd.isFailure)

        val validAdd = repository.requestAddCoins("9123456789", 60, "UTR998877")
        assertTrue(validAdd.isSuccess)

        val txId = repository.allTransactions.first().first().id
        val approved = repository.processTransactionByAdmin(txId, approve = true, adminNote = "Verified")
        assertTrue(approved.isSuccess)
        assertEquals(60, repository.observeUser("9123456789").first()?.walletCoins)

        val tooSmallWithdraw = repository.requestWithdraw("9123456789", 40, "PAYTM_UPI", "alpha@upi")
        assertTrue(tooSmallWithdraw.isFailure)

        val validWithdraw = repository.requestWithdraw("9123456789", 50, "PLAY_STORE", "9123456789")
        assertTrue(validWithdraw.isSuccess)
        assertEquals(10, repository.observeUser("9123456789").first()?.walletCoins)
    }

    @Test
    fun `admin key verification works accurately`() = runBlocking {
        assertFalse(repository.verifyAndUnlockAdmin("wrong-key"))
        assertTrue(repository.verifyAndUnlockAdmin(TournamentRepository.ADMIN_CONTROL_KEY))
    }
}
