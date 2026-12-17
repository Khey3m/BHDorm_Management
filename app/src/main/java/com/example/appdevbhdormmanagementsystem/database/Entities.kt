package com.example.appdevbhdormmanagementsystem.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val username: String,
    val password: String
)

@Entity(tableName = "tenants")
data class TenantEntity(
    @PrimaryKey val id: String,
    val name: String,
    val roomNumber: String,
    val contact: String,
    val status: String
)

@Entity(tableName = "rooms")
data class RoomEntity(
    @PrimaryKey val id: String,
    val number: String,
    val status: String,
    val monthlyRate: String,
    val dailyRate: String,
    val roomType: String
)

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey val id: String,
    val tenantId: String,
    val tenantName: String,
    val roomNumber: String,
    val monthlyRate: Double,
    val monthsToStay: Int,
    val daysToStay: Int,
    val downpayment: Double,
    val advancePayment: Double,
    val date: String,
    val status: String,
    val isShortTerm: Boolean,
    @ColumnInfo(defaultValue = "0") val dailyRate: Double = 0.0
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val paymentId: String,
    val tenantName: String,
    val amount: Double,
    val date: String,
    val type: String
)

@Entity(tableName = "inventory")
data class InventoryItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val totalQuantity: Int,
    val availableQuantity: Int
)

@Entity(tableName = "reservations")
data class ReservationEntity(
    @PrimaryKey val id: String,
    val tenantName: String,
    val contact: String,
    val preferredRoomType: String?,
    val date: String,
    val status: String
)

@Entity(tableName = "check_in_out")
data class CheckInOutRecordEntity(
    @PrimaryKey val id: String,
    val tenantName: String,
    val room: String,
    val date: String,
    val type: String,
    val stayType: String,
    @ColumnInfo(defaultValue = "''") val stayId: String = ""
)

@Entity(tableName = "room_inventory")
data class RoomInventoryItemEntity(
    @PrimaryKey(autoGenerate = true) val autoId: Int = 0,
    val roomId: String,
    val name: String,
    val quantity: Int
)
