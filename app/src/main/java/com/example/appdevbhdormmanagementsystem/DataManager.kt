package com.example.appdevbhdormmanagementsystem

// UI models only. Persistent records are loaded from Room rather than global lists.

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
    var isShortTerm: Boolean = false,
    var dailyRate: Double = 0.0,
    var ledgerTransactions: List<Transaction> = emptyList()
) {
    val totalAmountNeeded: Double get() = com.example.appdevbhdormmanagementsystem.domain.Money.asDouble(
        com.example.appdevbhdormmanagementsystem.domain.Money.total(com.example.appdevbhdormmanagementsystem.domain.Money.fromStored(if (isShortTerm) dailyRate else monthlyRate), if (isShortTerm) daysToStay else monthsToStay))
    
    fun getTotalPaid(): Double {
        val money = com.example.appdevbhdormmanagementsystem.domain.Money
        val additional = ledgerTransactions.filter { it.paymentId == id && it.type !in com.example.appdevbhdormmanagementsystem.domain.PaymentTotals.INITIAL_TYPES }
            .fold(0L) { sum, row -> Math.addExact(sum, money.fromStored(row.amount)) }
        return money.asDouble(Math.addExact(Math.addExact(money.fromStored(downpayment), money.fromStored(advancePayment)), additional))
    }

    val balance: Double get() {
        val money = com.example.appdevbhdormmanagementsystem.domain.Money
        return money.asDouble(money.fromStored(totalAmountNeeded) - money.fromStored(getTotalPaid()))
    }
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
    var availableQuantity: Int,
    var locations: String = ""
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
