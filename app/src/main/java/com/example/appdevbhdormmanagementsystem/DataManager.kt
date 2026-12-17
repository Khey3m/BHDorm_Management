package com.example.appdevbhdormmanagementsystem

object DataManager {
    val tenants = mutableListOf<Tenant>()
    val rooms = mutableListOf<Room>()
    val payments = mutableListOf<Payment>()
    val transactions = mutableListOf<Transaction>()
    val inventory = mutableListOf<InventoryItem>()
    val checkInOutRecords = mutableListOf<CheckInOutRecord>()
    val reservations = mutableListOf<Reservation>()
    val users = mutableMapOf("admin" to "1234") // Default user
}

data class Tenant(
    val id: String,
    var name: String,
    var roomNumber: String,
    var contact: String,
    var status: String = "Active"
)

data class Room(
    val id: String,
    var number: String,
    var status: String, // "Available", "Occupied", "Reserved"
    var monthlyRate: String,
    var dailyRate: String = "0",
    var roomType: String, // "Long-term" or "Short-term"
    var items: MutableList<RoomInventoryItem> = mutableListOf()
)

data class RoomInventoryItem(
    val name: String,
    var quantity: Int
)

data class Payment(
    val id: String,
    var tenantId: String,
    var tenantName: String,
    var roomNumber: String,
    var monthlyRate: Double,
    var monthsToStay: Int,
    var daysToStay: Int = 0,
    var downpayment: Double, // Initial downpayment
    var advancePayment: Double, // Initial advance
    var date: String,
    var status: String,
    var isShortTerm: Boolean = false
) {
    val totalAmountNeeded: Double get() = if (isShortTerm) (monthlyRate * daysToStay / 30.0) else (monthlyRate * monthsToStay)
    
    fun getTotalPaid(): Double {
        val additionalPaid = DataManager.transactions
            .filter { it.paymentId == id }
            .sumOf { it.amount }
        return downpayment + advancePayment + additionalPaid
    }

    val balance: Double get() = totalAmountNeeded - getTotalPaid()
}

data class Transaction(
    val id: String,
    val paymentId: String,
    val tenantName: String,
    val amount: Double,
    val date: String,
    val type: String // e.g., "Monthly Rent", "Additional Payment", "Extension"
)

data class InventoryItem(
    val id: String,
    var name: String,
    var totalQuantity: Int,
    var availableQuantity: Int
)

data class Reservation(
    val id: String,
    var tenantName: String,
    var contact: String,
    var preferredRoomType: String? = null,
    var date: String,
    var status: String = "Pending"
)

data class CheckInOutRecord(
    val id: String,
    var tenantName: String,
    var room: String,
    var date: String,
    var type: String,
    var stayType: String = "Long-term"
)
