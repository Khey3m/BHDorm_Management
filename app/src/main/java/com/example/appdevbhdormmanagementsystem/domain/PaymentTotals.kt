package com.example.appdevbhdormmanagementsystem.domain

import com.example.appdevbhdormmanagementsystem.database.PaymentEntity
import com.example.appdevbhdormmanagementsystem.database.TransactionEntity

data class PaymentTotals(val total: Long, val paid: Long, val needsReview: Boolean = false) {
    val balance get() = total - paid
    val status get() = if (needsReview) "Needs review" else if (balance <= 0) "Paid" else "Due"
    companion object {
        val INITIAL_TYPES = setOf("Initial Downpayment", "Advance Payment")
        fun forRecord(payment: PaymentEntity, transactions: List<TransactionEntity>): PaymentTotals {
            val rate = Money.fromStored(if (payment.isShortTerm) payment.dailyRate else payment.monthlyRate)
            val periods = if (payment.isShortTerm) payment.daysToStay else payment.monthsToStay
            val needsReview = rate <= 0 || periods !in 1..1200
            val total = if (needsReview) 0 else Money.total(rate, periods)
            val initial = Math.addExact(Money.fromStored(payment.downpayment), Money.fromStored(payment.advancePayment))
            val additional = transactions.filter { it.paymentId == payment.id && it.type !in INITIAL_TYPES }
                .fold(0L) { sum, row -> Math.addExact(sum, Money.fromStored(row.amount)) }
            return PaymentTotals(total, Math.addExact(initial, additional), needsReview)
        }
    }
}
