package com.example.appdevbhdormmanagementsystem

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.appdevbhdormmanagementsystem.database.*
import com.example.appdevbhdormmanagementsystem.domain.PaymentTotals
import com.example.appdevbhdormmanagementsystem.security.AuthRepository
import com.example.appdevbhdormmanagementsystem.security.PasswordHasher
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class DormPersistenceTest {
    private lateinit var db: AppDatabase
    private lateinit var repo: DormRepository
    private val context = ApplicationProvider.getApplicationContext<Context>()
    @Before fun prepare() { db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build(); repo = DormRepository(db) }
    @After fun close() { db.close(); AuthSession.signedIn = false }
    private suspend fun seed() {
        db.roomDao().insertRoom(RoomEntity("long", "L101", "Occupied", "4500.00", "0.00", "Long-term"))
        db.roomDao().insertRoom(RoomEntity("short", "S201", "Available", "0.00", "350.00", "Short-term"))
        db.tenantDao().insertTenant(TenantEntity("tenant", "Fictional Tenant", "L101", "09000000000", "Active"))
        db.inventoryDao().insertInventoryItem(InventoryItemEntity("stock", "Pillow", 5, 5))
    }
    @Test fun missingAdminDoesNotHaveAFallbackLogin() = runBlocking {
        assertFalse(AuthRepository(db).signIn("admin", "1234"))
    }
    @Test fun registrationHashesAndRejectsDuplicateUsernames() = runBlocking {
        val auth = AuthRepository(db)
        auth.register("reviewer", "PortfolioDemo!42")
        assertTrue(PasswordHasher.isEncoded(db.userDao().getUserByUsername("reviewer")!!.password))
        assertTrue(auth.signIn("reviewer", "PortfolioDemo!42"))
        assertFalse(auth.signIn("reviewer", "incorrect password"))
        try { auth.register("reviewer", "Different password 42!"); fail() } catch (_: IllegalArgumentException) { }
        assertTrue(auth.signIn("reviewer", "PortfolioDemo!42"))
    }
    @Test fun legacyPasswordUpgradesOnlyAfterCorrectLogin() = runBlocking {
        db.userDao().insertUser(UserEntity("legacy", "old password"))
        val auth = AuthRepository(db)
        assertFalse(auth.signIn("legacy", "wrong"))
        assertEquals("old password", db.userDao().getUserByUsername("legacy")!!.password)
        assertTrue(auth.signIn("legacy", "old password"))
        assertTrue(PasswordHasher.verify("old password", db.userDao().getUserByUsername("legacy")!!.password))
    }
    @Test fun invalidRegistrationCannotCreateAnAccount() = runBlocking {
        for (entry in listOf("a" to "PortfolioDemo!42", "valid" to "short")) {
            try { AuthRepository(db).register(entry.first, entry.second); fail() } catch (_: IllegalArgumentException) { }
        }
        assertTrue(db.userDao().getAllUsers().isEmpty())
    }
    @Test fun reservationsPersistAndCompleteOnce() = runBlocking {
        repo.reserve("Fictional Guest", "09000000000")
        val row = db.reservationDao().getAllReservations().single()
        repo.completeReservation(row.id)
        assertEquals("Completed", db.reservationDao().getAllReservations().single().status)
        try { repo.completeReservation(row.id); fail() } catch (_: IllegalArgumentException) { }
    }
    @Test fun shortCheckInWritesRoomStayPaymentAndLedgerTogether() = runBlocking {
        seed(); repo.checkIn("stay", "Fictional Guest", "short", 2, 10000)
        assertEquals("Occupied", db.roomDao().find("short")!!.status)
        assertEquals("stay", db.checkInOutDao().find("stay")!!.stayId)
        val payment = db.paymentDao().find("stay")!!
        assertEquals(350.0, payment.dailyRate, 0.0)
        assertEquals(60000L, PaymentTotals.forRecord(payment, db.paymentDao().transactionsFor("stay")).balance)
        repo.checkIn("stay", "Fictional Guest", "short", 2, 10000)
        assertEquals(1, db.checkInOutDao().getAllRecords().size)
        assertEquals(1, db.paymentDao().transactionsFor("stay").size)
    }
    @Test fun unavailableRoomAndInvalidPaymentCannotPartiallyCheckIn() = runBlocking {
        seed()
        try { repo.checkIn("bad", "Guest", "short", 2, 999999); fail() } catch (_: IllegalArgumentException) { }
        assertEquals("Available", db.roomDao().find("short")!!.status)
        assertTrue(db.checkInOutDao().getAllRecords().isEmpty()); assertTrue(db.paymentDao().getAllPayments().isEmpty())
        repo.checkIn("first", "Guest", "short", 2, 10000)
        try { repo.checkIn("second", "Other", "short", 2, 10000); fail() } catch (_: IllegalArgumentException) { }
        assertNull(db.paymentDao().find("second"))
    }
    @Test fun checkoutReleasesRoomWithoutRemovingOutstandingHistory() = runBlocking {
        seed(); repo.checkIn("stay", "Guest", "short", 2, 10000); repo.checkOut("stay")
        assertEquals("Available", db.roomDao().find("short")!!.status)
        assertEquals(2, db.checkInOutDao().getAllRecords().size)
        assertNotNull(db.paymentDao().find("stay"))
        try { repo.checkOut("stay"); fail() } catch (_: IllegalArgumentException) { }
        assertEquals(2, db.checkInOutDao().getAllRecords().size)
    }
    @Test fun rentAndAdditionalPaymentAreIdempotentAndExact() = runBlocking {
        seed(); repo.recordRent("rent", "tenant", 1, 100000, 50000); repo.recordRent("rent", "tenant", 1, 100000, 50000)
        assertEquals(2, db.paymentDao().transactionsFor("rent").size)
        repo.addPayment("rent", 300000, "request"); repo.addPayment("rent", 300000, "request")
        assertEquals(3, db.paymentDao().transactionsFor("rent").size)
        assertEquals("Paid", db.paymentDao().find("rent")!!.status)
        assertEquals(0L, PaymentTotals.forRecord(db.paymentDao().find("rent")!!, db.paymentDao().transactionsFor("rent")).balance)
    }
    @Test fun invalidPaymentsCannotChangeTheLedger() = runBlocking {
        seed(); repo.recordRent("rent", "tenant", 1, 100000, 0)
        for (amount in listOf(-1L,0L,99999999L)) {
            try { repo.addPayment("rent", amount, UUID.randomUUID().toString()); fail() } catch (_: IllegalArgumentException) { }
        }
        assertEquals(1, db.paymentDao().transactionsFor("rent").size)
        repo.addPayment("rent", 100, "key")
        try { repo.addPayment("rent", 200, "key"); fail() } catch (_: IllegalArgumentException) { }
        assertEquals(2, db.paymentDao().transactionsFor("rent").size)
    }
    @Test fun stockAssignmentsAndReturnsRemainConsistent() = runBlocking {
        seed(); repo.assignInventory("long", "stock", 2)
        assertEquals(3, db.inventoryDao().getAllInventory().single().availableQuantity)
        val assignment = db.roomDao().getRoomInventory("long").single()
        try { repo.assignInventory("long", "stock", 4); fail() } catch (_: IllegalArgumentException) { }
        assertEquals(2, db.roomDao().getRoomInventory("long").single().quantity)
        repo.returnInventory(assignment.autoId)
        assertEquals(5, db.inventoryDao().getAllInventory().single().availableQuantity)
        assertTrue(db.roomDao().getRoomInventory("long").isEmpty())
    }
    @Test fun invalidStockAssignmentRollsBackTheAddedStock() = runBlocking {
        seed()
        try { repo.addStock("Fan", 2, "missing-room", 1); fail() } catch (_: IllegalArgumentException) { }
        assertEquals(1, db.inventoryDao().getAllInventory().size)
    }
    @Test fun occupiedOrReferencedRecordsCannotBeDeleted() = runBlocking {
        seed()
        try { repo.deleteRoom("long"); fail() } catch (_: IllegalArgumentException) { }
        repo.assignInventory("long", "stock", 1)
        try { repo.deleteInventory("stock"); fail() } catch (_: IllegalArgumentException) { }
        repo.recordRent("rent", "tenant", 1, 0, 0)
        try { repo.deleteTenant("tenant"); fail() } catch (_: IllegalArgumentException) { }
        assertNotNull(db.roomDao().find("long")); assertEquals(1, db.tenantDao().getAllTenants().size)
    }
    @Test fun closingAndReopeningTheActualDatabasePreservesRecords() = runBlocking {
        val name = "portfolio_verify_" + UUID.randomUUID().toString() + ".db"
        val disk = Room.databaseBuilder(context, AppDatabase::class.java, name).build()
        try { DormRepository(disk).reserve("Restart Guest", "09000000000") } finally { disk.close() }
        val reopened = Room.databaseBuilder(context, AppDatabase::class.java, name).build()
        try { assertEquals("Restart Guest", reopened.reservationDao().getAllReservations().single().tenantName) }
        finally { reopened.close(); context.deleteDatabase(name) }
    }
}
