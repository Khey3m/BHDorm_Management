package com.example.appdevbhdormmanagementsystem.database

import androidx.room.withTransaction
import com.example.appdevbhdormmanagementsystem.domain.Money
import com.example.appdevbhdormmanagementsystem.domain.PaymentTotals
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class DormRepository(private val db: AppDatabase) {
    private fun date() = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date())

    suspend fun saveRoom(id: String, number: String, type: String, monthly: String, daily: String, status: String) = db.withTransaction {
        require(number.isNotBlank() && number.trim().length <= 30) { "Enter a room number (up to 30 characters)." }
        require(type in listOf("Long-term", "Short-term") && status in listOf("Available", "Occupied", "Reserved")) { "Choose a valid room type and status." }
        val rooms = db.roomDao().getAllRooms()
        require(rooms.none { it.id != id && it.number.equals(number.trim(), true) }) { "That room number already exists." }
        val old = rooms.singleOrNull { it.id == id }
        if (old != null) {
            val occupied = db.tenantDao().getAllTenants().any { it.roomNumber == old.number } || activeStays().any { it.room == old.number }
            require(!occupied || (status == "Occupied" && type == old.roomType && number.trim() == old.number)) { "An occupied room must keep its number, type, and occupied status." }
            if (number.trim() != old.number) require(db.paymentDao().getAllPayments().none { it.roomNumber == old.number } && db.checkInOutDao().getAllRecords().none { it.room == old.number }) { "Room numbers with history cannot be changed." }
        }
        val month = Money.parse(monthly.ifBlank { "0" }); val day = Money.parse(daily.ifBlank { "0" })
        require(if (type == "Long-term") month > 0 else day > 0) { "Enter a positive rate for this room type." }
        db.roomDao().insertRoom(RoomEntity(id, number.trim(), status, Money.text(month), Money.text(day), type))
    }

    suspend fun saveTenant(id: String, name: String, contact: String, roomNumber: String) = db.withTransaction {
        require(name.isNotBlank() && contact.isNotBlank()) { "Enter the tenant name and contact." }
        val tenants = db.tenantDao().getAllTenants()
        val old = tenants.singleOrNull { it.id == id }
        val room = db.roomDao().getAllRooms().singleOrNull { it.number == roomNumber } ?: error("Choose an available room.")
        require(room.roomType == "Long-term" && (room.status == "Available" || old?.roomNumber == room.number)) { "That room is no longer available." }
        require(tenants.none { it.id != id && it.roomNumber == room.number }) { "That room already has a tenant." }
        if (old != null && old.roomNumber != room.number) {
            val previous = db.roomDao().getAllRooms().singleOrNull { it.number == old.roomNumber } ?: error("Previous room needs review.")
            db.roomDao().insertRoom(previous.copy(status = "Available"))
        }
        db.tenantDao().insertTenant(TenantEntity(id, name.trim(), room.number, contact.trim(), old?.status ?: "Active"))
        db.roomDao().insertRoom(room.copy(status = "Occupied"))
    }

    suspend fun deleteTenant(id: String) = db.withTransaction {
        val tenant = db.tenantDao().getAllTenants().singleOrNull { it.id == id } ?: return@withTransaction
        require(db.paymentDao().getAllPayments().none { it.tenantId == id }) { "This tenant has payment history. Keep the record for review." }
        val room = db.roomDao().getAllRooms().singleOrNull { it.number == tenant.roomNumber }
        if (room != null) db.roomDao().insertRoom(room.copy(status = "Available"))
        db.tenantDao().deleteTenant(tenant)
    }

    suspend fun addStock(name: String, quantity: Int, roomId: String?, assignment: Int) = db.withTransaction {
        require(name.isNotBlank() && quantity in 1..100_000) { "Enter an item name and a positive stock quantity." }
        require(assignment in 0..quantity && (roomId != null || assignment == 0)) { "Assignment must not exceed the added stock." }
        val old = db.inventoryDao().getAllInventory().singleOrNull { it.name.equals(name.trim(), true) }
        val item = if (old == null) InventoryItemEntity(UUID.randomUUID().toString(), name.trim(), quantity, quantity)
            else old.copy(totalQuantity = Math.addExact(old.totalQuantity, quantity), availableQuantity = Math.addExact(old.availableQuantity, quantity))
        db.inventoryDao().insertInventoryItem(item)
        if (roomId != null && assignment > 0) assignInventory(roomId, item.id, assignment)
    }

    suspend fun deleteInventory(id: String) = db.withTransaction {
        val item = db.inventoryDao().getAllInventory().singleOrNull { it.id == id } ?: return@withTransaction
        require(item.availableQuantity == item.totalQuantity && db.roomDao().allAssignments().none { it.name.equals(item.name, true) }) { "Return all assigned items before deleting stock." }
        db.inventoryDao().deleteInventoryItem(item)
    }

    private suspend fun activeStays(): List<CheckInOutRecordEntity> {
        val records = db.checkInOutDao().getAllRecords()
        val completed = records.filter { it.type == "Check-Out" }.map { it.stayId }.toSet()
        return records.filter { it.type == "Check-In" && it.stayId !in completed }
    }

    suspend fun reserve(name: String, contact: String) {
        require(name.isNotBlank() && contact.isNotBlank()) { "Enter a guest name and contact." }
        db.reservationDao().insertReservation(ReservationEntity(UUID.randomUUID().toString(), name.trim(), contact.trim(), null, date(), "Pending"))
    }

    suspend fun completeReservation(id: String) = db.withTransaction {
        val row = db.reservationDao().getAllReservations().singleOrNull { it.id == id } ?: error("Reservation no longer exists.")
        require(row.status == "Pending") { "Reservation already reviewed." }
        db.reservationDao().insertReservation(row.copy(status = "Completed"))
    }

    suspend fun checkIn(requestId: String, name: String, roomId: String, days: Int, paid: Long): String = db.withTransaction {
        require(name.isNotBlank() && days in 1..30) { "Enter a guest name and 1–30 days." }
        val existing = db.checkInOutDao().find(requestId)
        if (existing != null) {
            val previous = db.paymentDao().find(requestId) ?: error("Stay needs review.")
            require(existing.tenantName == name.trim() && previous.daysToStay == days && Money.fromStored(previous.downpayment) == paid && db.roomDao().find(roomId)?.number == existing.room) { "This check-in request was already used for different details." }
            return@withTransaction existing.id
        }
        val room = db.roomDao().find(roomId) ?: error("Room no longer exists.")
        require(room.status == "Available" && room.roomType == "Short-term") { "Choose an available short-term room." }
        val rate = Money.parse(room.dailyRate)
        require(rate > 0) { "Set a valid daily rate first." }
        val total = Money.total(rate, days)
        require(paid in 0..total) { "Payment must be between zero and the stay total." }
        db.checkInOutDao().insertRecord(CheckInOutRecordEntity(requestId, name.trim(), room.number, date(), "Check-In", "Short-term", requestId))
        db.roomDao().insertRoom(room.copy(status = "Occupied"))
        val payment = PaymentEntity(requestId, "SHORT_TERM:$requestId", name.trim(), room.number, 0.0, 0, days, Money.asDouble(paid), 0.0, date(), if (paid == total) "Paid" else "Due", true, Money.asDouble(rate))
        db.paymentDao().insertPayment(payment)
        if (paid > 0) db.paymentDao().insertTransaction(TransactionEntity(UUID.randomUUID().toString(), requestId, name.trim(), Money.asDouble(paid), date(), "Initial Downpayment"))
        requestId
    }

    suspend fun checkOut(recordId: String) = db.withTransaction {
        val record = db.checkInOutDao().find(recordId) ?: error("Stay no longer exists.")
        require(record.type == "Check-In" && record.stayId.isNotBlank()) { "This record cannot be checked out automatically." }
        require(db.checkInOutDao().getAllRecords().none { it.stayId == record.stayId && it.type == "Check-Out" }) { "Stay already checked out." }
        val room = db.roomDao().getAllRooms().singleOrNull { it.number == record.room } ?: error("Room needs review.")
        require(room.status == "Occupied") { "Room status changed. Refresh first." }
        db.checkInOutDao().insertRecord(record.copy(id = UUID.randomUUID().toString(), date = date(), type = "Check-Out"))
        db.roomDao().insertRoom(room.copy(status = "Available"))
        // Payment history and any remaining balance are retained after departure.
    }

    suspend fun recordRent(requestId: String, tenantId: String, months: Int, down: Long, advance: Long): String = db.withTransaction {
        val existing = db.paymentDao().find(requestId)
        if (existing != null) {
            require(existing.tenantId == tenantId && existing.monthsToStay == months && Money.fromStored(existing.downpayment) == down && Money.fromStored(existing.advancePayment) == advance) { "Payment request already used for different details." }
            return@withTransaction existing.id
        }
        val tenant = db.tenantDao().getAllTenants().singleOrNull { it.id == tenantId } ?: error("Tenant no longer exists.")
        val room = db.roomDao().getAllRooms().singleOrNull { it.number == tenant.roomNumber } ?: error("Room needs review.")
        require(room.roomType == "Long-term") { "Use check-in for short-term stays." }
        val rate = Money.parse(room.monthlyRate)
        require(rate > 0 && down >= 0 && advance >= 0) { "Enter valid non-negative amounts." }
        val total = Money.total(rate, months)
        val paid = Math.addExact(down, advance)
        require(paid <= total) { "Initial payments exceed the rent total." }
        val payment = PaymentEntity(requestId, tenant.id, tenant.name, room.number, Money.asDouble(rate), months, 0, Money.asDouble(down), Money.asDouble(advance), date(), if (paid == total) "Paid" else "Due", false)
        db.paymentDao().insertPayment(payment)
        for ((amount, type) in listOf(down to "Initial Downpayment", advance to "Advance Payment")) {
            if (amount > 0) db.paymentDao().insertTransaction(TransactionEntity(UUID.randomUUID().toString(), requestId, tenant.name, Money.asDouble(amount), date(), type))
        }
        requestId
    }

    suspend fun addPayment(paymentId: String, amount: Long, requestId: String): PaymentTotals = db.withTransaction {
        val payment = db.paymentDao().find(paymentId) ?: error("Payment no longer exists.")
        val existing = db.paymentDao().transaction(requestId)
        if (existing != null) {
            require(existing.paymentId == paymentId && Money.fromStored(existing.amount) == amount) { "Request was already used for different details." }
            return@withTransaction PaymentTotals.forRecord(payment, db.paymentDao().transactionsFor(paymentId))
        }
        val before = PaymentTotals.forRecord(payment, db.paymentDao().transactionsFor(paymentId))
        require(!before.needsReview) { "This older record is missing a rate or duration. Review the original record before recording more payments." }
        require(amount > 0 && amount <= before.balance) { "Enter an amount greater than zero and no more than the remaining balance." }
        db.paymentDao().insertTransaction(TransactionEntity(requestId, paymentId, payment.tenantName, Money.asDouble(amount), date(), "Additional Payment"))
        val after = PaymentTotals.forRecord(payment, db.paymentDao().transactionsFor(paymentId))
        db.paymentDao().insertPayment(payment.copy(status = after.status))
        after
    }

    suspend fun deletePayment(id: String) = db.withTransaction {
        val row = db.paymentDao().find(id) ?: return@withTransaction
        require(activeStays().none { it.stayId == id }) { "Keep payment records while a guest is checked in." }
        db.paymentDao().deleteTransactionsFor(id)
        db.paymentDao().deletePayment(row)
    }

    suspend fun assignInventory(roomId: String, itemId: String, quantity: Int) = db.withTransaction {
        require(quantity > 0) { "Enter a positive quantity." }
        require(db.roomDao().find(roomId) != null) { "Room no longer exists." }
        val item = db.inventoryDao().getAllInventory().singleOrNull { it.id == itemId } ?: error("Inventory item no longer exists.")
        require(quantity <= item.availableQuantity) { "Not enough items available. Refresh and try again." }
        val old = db.roomDao().getRoomInventory(roomId).singleOrNull { it.name.equals(item.name, true) }
        db.roomDao().insertRoomInventory(old?.copy(quantity = Math.addExact(old.quantity, quantity)) ?: RoomInventoryItemEntity(roomId = roomId, name = item.name, quantity = quantity))
        db.inventoryDao().insertInventoryItem(item.copy(availableQuantity = item.availableQuantity - quantity))
    }

    suspend fun returnInventory(assignmentId: Int) = db.withTransaction {
        val assignment = db.roomDao().inventoryAssignment(assignmentId) ?: error("Assignment no longer exists.")
        val item = db.inventoryDao().getAllInventory().singleOrNull { it.name.equals(assignment.name, true) } ?: error("Inventory needs review.")
        val available = Math.addExact(item.availableQuantity, assignment.quantity)
        require(available <= item.totalQuantity) { "Inventory totals need review." }
        db.inventoryDao().insertInventoryItem(item.copy(availableQuantity = available))
        db.roomDao().deleteRoomInventory(assignment)
    }

    suspend fun deleteRoom(id: String) = db.withTransaction {
        val room = db.roomDao().find(id) ?: return@withTransaction
        require(room.status == "Available" && db.roomDao().getRoomInventory(id).isEmpty() && db.tenantDao().getAllTenants().none { it.roomNumber == room.number }) { "Release occupants and assigned inventory before deleting this room." }
        require(db.paymentDao().getAllPayments().none { it.roomNumber == room.number } && db.checkInOutDao().getAllRecords().none { it.room == room.number }) { "This room has history. Keep it for review." }
        db.roomDao().deleteRoom(room)
    }
}
