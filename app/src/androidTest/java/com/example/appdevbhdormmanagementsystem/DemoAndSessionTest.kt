package com.example.appdevbhdormmanagementsystem

import android.content.Context
import android.content.Intent
import androidx.room.Room
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.appdevbhdormmanagementsystem.database.*
import com.example.appdevbhdormmanagementsystem.domain.PaymentTotals
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DemoAndSessionTest {
    @Test fun demoSetupIsExplicitAndDoesNotResetExistingChanges() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        try {
            PortfolioSeeder.ensure(db)
            if (BuildConfig.PORTFOLIO_DEMO) {
                assertEquals(4, db.roomDao().getAllRooms().size)
                assertEquals(300000L, PaymentTotals.forRecord(db.paymentDao().find("demo-rent")!!, db.paymentDao().transactionsFor("demo-rent")).balance)
                DormRepository(db).reserve("Preserved Guest", "09000000000")
                PortfolioSeeder.ensure(db)
                assertEquals(2, db.reservationDao().getAllReservations().size)
            } else assertTrue(db.userDao().getAllUsers().isEmpty())
        } finally { db.close() }
    }
    @Test fun protectedActivityFinishesWithoutAnAuthenticatedSession() {
        AuthSession.signedIn = false
        val context = ApplicationProvider.getApplicationContext<Context>()
        val screens = listOf(AddInventoryItemActivity::class.java, AddReservationActivity::class.java,
            AddRoomActivity::class.java, AddTenantActivity::class.java, CheckInOutActivity::class.java,
            DashboardActivity::class.java, InventoryActivity::class.java, PaymentDetailsActivity::class.java,
            PaymentsActivity::class.java, RecordPaymentActivity::class.java, RoomDetailsActivity::class.java,
            RoomsActivity::class.java, ShortTermCheckInActivity::class.java, TenantsActivity::class.java)
        for (screen in screens) ActivityScenario.launch<ProtectedActivity>(Intent(context, screen)).use { scenario ->
            // Verify registration and the sign-in gate for every protected destination.
            assertEquals(screen.simpleName, androidx.lifecycle.Lifecycle.State.DESTROYED, scenario.state)
        }
    }
}
