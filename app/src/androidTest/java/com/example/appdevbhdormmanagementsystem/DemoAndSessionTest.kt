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
        ActivityScenario.launch<DashboardActivity>(Intent(context, DashboardActivity::class.java)).use { scenario ->
            // A finished dashboard cannot expose its views; MainActivity receives the cleared task.
            assertEquals(androidx.lifecycle.Lifecycle.State.DESTROYED, scenario.state)
        }
    }
}
