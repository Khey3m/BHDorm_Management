package com.example.appdevbhdormmanagementsystem

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.appdevbhdormmanagementsystem.database.AppDatabase
import com.example.appdevbhdormmanagementsystem.domain.PaymentTotals
import com.example.appdevbhdormmanagementsystem.security.AuthRepository
import com.example.appdevbhdormmanagementsystem.security.PasswordHasher
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class DatabaseMigrationTest {
    @Test fun versionOneDataSurvivesUpgradeAndLegacyPasswordIsHashedOnLogin() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val name = "portfolio_migration_" + UUID.randomUUID().toString() + ".db"
        context.openOrCreateDatabase(name, 0, null).use { old ->
            val sql = InstrumentationRegistry.getInstrumentation().context.assets.open("schema-v1.sql").bufferedReader().use { it.readText() }
            sql.split(';').filter { it.isNotBlank() }.forEach { old.execSQL(it) }
            old.execSQL("INSERT INTO users VALUES ('legacy','old password')")
            old.execSQL("INSERT INTO rooms VALUES ('r','101','Available','4500.00','0.00','Long-term')")
            old.execSQL("INSERT INTO payments VALUES ('p','t','Fictional Tenant','101',4500,1,0,1000,0,'2026-12-17','Due',0)")
            old.execSQL("INSERT INTO payments VALUES ('old-stay','s','Fictional Guest','S201',0,0,3,100,0,'2026-12-17','Due',1)")
            old.version = 1
        }
        val migrated = Room.databaseBuilder(context, AppDatabase::class.java, name).addMigrations(AppDatabase.MIGRATION_1_2).build()
        try {
            assertEquals("101", migrated.roomDao().find("r")!!.number)
            assertEquals(1000.0, migrated.paymentDao().find("p")!!.downpayment, 0.0)
            assertEquals(0.0, migrated.paymentDao().find("p")!!.dailyRate, 0.0)
            assertEquals("Needs review", PaymentTotals.forRecord(migrated.paymentDao().find("old-stay")!!, emptyList()).status)
            assertTrue(AuthRepository(migrated).signIn("legacy", "old password"))
            assertTrue(PasswordHasher.isEncoded(migrated.userDao().getUserByUsername("legacy")!!.password))
            assertEquals(2, migrated.openHelper.readableDatabase.version)
        } finally { migrated.close(); context.deleteDatabase(name) }
    }
}
