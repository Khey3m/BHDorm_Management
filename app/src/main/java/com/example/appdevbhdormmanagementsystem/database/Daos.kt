package com.example.appdevbhdormmanagementsystem.database

import androidx.room.*

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Query("SELECT * FROM users")
    suspend fun getAllUsers(): List<UserEntity>
}

@Dao
interface TenantDao {
    @Query("SELECT * FROM tenants")
    suspend fun getAllTenants(): List<TenantEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTenant(tenant: TenantEntity)

    @Delete
    suspend fun deleteTenant(tenant: TenantEntity)
}

@Dao
interface RoomDao {
    @Query("SELECT * FROM rooms WHERE id = :id")
    suspend fun find(id: String): RoomEntity?
    @Query("SELECT * FROM room_inventory WHERE autoId = :id")
    suspend fun inventoryAssignment(id: Int): RoomInventoryItemEntity?
    @Query("SELECT * FROM room_inventory")
    suspend fun allAssignments(): List<RoomInventoryItemEntity>
    @Query("SELECT * FROM rooms")
    suspend fun getAllRooms(): List<RoomEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoom(room: RoomEntity)

    @Delete
    suspend fun deleteRoom(room: RoomEntity)

    @Query("SELECT * FROM room_inventory WHERE roomId = :roomId")
    suspend fun getRoomInventory(roomId: String): List<RoomInventoryItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoomInventory(item: RoomInventoryItemEntity)
    
    @Delete
    suspend fun deleteRoomInventory(item: RoomInventoryItemEntity)
}

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments WHERE id = :id")
    suspend fun find(id: String): PaymentEntity?
    @Query("SELECT * FROM transactions WHERE paymentId = :paymentId ORDER BY rowid")
    suspend fun transactionsFor(paymentId: String): List<TransactionEntity>
    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun transaction(id: String): TransactionEntity?
    @Query("DELETE FROM transactions WHERE paymentId = :paymentId")
    suspend fun deleteTransactionsFor(paymentId: String)
    @Query("SELECT * FROM payments")
    suspend fun getAllPayments(): List<PaymentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity)

    @Delete
    suspend fun deletePayment(payment: PaymentEntity)

    @Query("SELECT * FROM transactions")
    suspend fun getAllTransactions(): List<TransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)
}

@Dao
interface InventoryDao {
    @Query("SELECT * FROM inventory")
    suspend fun getAllInventory(): List<InventoryItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventoryItem(item: InventoryItemEntity)

    @Delete
    suspend fun deleteInventoryItem(item: InventoryItemEntity)
}

@Dao
interface ReservationDao {
    @Query("SELECT * FROM reservations ORDER BY rowid")
    suspend fun getAllReservations(): List<ReservationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReservation(reservation: ReservationEntity)

    @Delete
    suspend fun deleteReservation(reservation: ReservationEntity)
}

@Dao
interface CheckInOutDao {
    @Query("SELECT * FROM check_in_out WHERE id = :id")
    suspend fun find(id: String): CheckInOutRecordEntity?
    @Query("SELECT * FROM check_in_out ORDER BY rowid")
    suspend fun getAllRecords(): List<CheckInOutRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: CheckInOutRecordEntity)

    @Delete
    suspend fun deleteRecord(record: CheckInOutRecordEntity)
}
