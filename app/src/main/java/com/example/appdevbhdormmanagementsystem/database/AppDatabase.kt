package com.example.appdevbhdormmanagementsystem.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserEntity::class,
        TenantEntity::class,
        RoomEntity::class,
        PaymentEntity::class,
        TransactionEntity::class,
        InventoryItemEntity::class,
        ReservationEntity::class,
        CheckInOutRecordEntity::class,
        RoomInventoryItemEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun tenantDao(): TenantDao
    abstract fun roomDao(): RoomDao
    abstract fun paymentDao(): PaymentDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun reservationDao(): ReservationDao
    abstract fun checkInOutDao(): CheckInOutDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE payments ADD COLUMN dailyRate REAL NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE check_in_out ADD COLUMN stayId TEXT NOT NULL DEFAULT ''")
            }
        }
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "dorm_management_db"
                ).addMigrations(MIGRATION_1_2).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
