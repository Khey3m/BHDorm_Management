package com.example.appdevbhdormmanagementsystem.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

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
    version = 1,
    exportSchema = false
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
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "dorm_management_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
