package com.example.appdevbhdormmanagementsystem.database

import androidx.room.withTransaction
import com.example.appdevbhdormmanagementsystem.BuildConfig
import com.example.appdevbhdormmanagementsystem.security.PasswordHasher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object PortfolioSeeder {
    suspend fun ensure(db: AppDatabase) {
        if (!BuildConfig.PORTFOLIO_DEMO) return
        if (db.userDao().getAllUsers().isNotEmpty()) return
        val password = withContext(Dispatchers.Default) { PasswordHasher.hash("PortfolioDemo!42") }
        db.withTransaction {
            if (db.userDao().getAllUsers().isNotEmpty()) return@withTransaction
            // Do not adopt or reset an existing workspace.
            check(db.roomDao().getAllRooms().isEmpty() && db.tenantDao().getAllTenants().isEmpty() && db.paymentDao().getAllPayments().isEmpty()) { "Existing data needs review before demo setup." }
            db.userDao().insertUser(UserEntity("demo", password))
            for (room in listOf(
                RoomEntity("demo-l101", "L101", "Occupied", "4500.00", "0.00", "Long-term"),
                RoomEntity("demo-l102", "L102", "Available", "4000.00", "0.00", "Long-term"),
                RoomEntity("demo-s201", "S201", "Occupied", "0.00", "300.00", "Short-term"),
                RoomEntity("demo-s202", "S202", "Available", "0.00", "350.00", "Short-term")
            )) db.roomDao().insertRoom(room)
            db.tenantDao().insertTenant(TenantEntity("demo-ana", "Ana Rivera (fictional)", "L101", "09000000001", "Active"))
            db.inventoryDao().insertInventoryItem(InventoryItemEntity("demo-pillow", "Pillow", 8, 6))
            db.inventoryDao().insertInventoryItem(InventoryItemEntity("demo-fan", "Electric fan", 4, 4))
            db.roomDao().insertRoomInventory(RoomInventoryItemEntity(roomId = "demo-l101", name = "Pillow", quantity = 2))
            db.reservationDao().insertReservation(ReservationEntity("demo-reservation", "Ben Santos (fictional)", "09000000002", "Long-term", "2026-12-17", "Pending"))
            db.checkInOutDao().insertRecord(CheckInOutRecordEntity("demo-stay", "Eli Cruz (fictional)", "S201", "2026-12-17", "Check-In", "Short-term", "demo-stay"))
            db.paymentDao().insertPayment(PaymentEntity("demo-rent", "demo-ana", "Ana Rivera (fictional)", "L101", 4500.0, 1, 0, 1000.0, 500.0, "2026-12-17", "Due", false))
            db.paymentDao().insertTransaction(TransactionEntity("demo-down", "demo-rent", "Ana Rivera (fictional)", 1000.0, "2026-12-17", "Initial Downpayment"))
            db.paymentDao().insertTransaction(TransactionEntity("demo-advance", "demo-rent", "Ana Rivera (fictional)", 500.0, "2026-12-17", "Advance Payment"))
            db.paymentDao().insertPayment(PaymentEntity("demo-stay", "SHORT_TERM:demo-stay", "Eli Cruz (fictional)", "S201", 0.0, 0, 3, 300.0, 0.0, "2026-12-17", "Due", true, 300.0))
            db.paymentDao().insertTransaction(TransactionEntity("demo-stay-down", "demo-stay", "Eli Cruz (fictional)", 300.0, "2026-12-17", "Initial Downpayment"))
        }
    }
}
