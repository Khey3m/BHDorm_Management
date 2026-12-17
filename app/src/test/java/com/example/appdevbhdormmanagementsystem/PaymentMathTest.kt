package com.example.appdevbhdormmanagementsystem

import com.example.appdevbhdormmanagementsystem.domain.Money
import com.example.appdevbhdormmanagementsystem.domain.PaymentTotals
import com.example.appdevbhdormmanagementsystem.database.PaymentEntity
import com.example.appdevbhdormmanagementsystem.database.TransactionEntity
import org.junit.Assert.*
import org.junit.Test

class PaymentMathTest {
    private val rent = PaymentEntity("p", "t", "Fictional Tenant", "101", 4500.0, 1, 0, 1000.0, 500.0, "2026-12-17", "Due", false)
    @Test fun moneyUsesExactMinorUnits() {
        assertEquals(10L, Money.parse("0.10")); assertEquals(20L, Money.parse("0.20"))
        assertEquals("0.30", Money.text(Money.parse("0.10") + Money.parse("0.20")))
        assertEquals(90030L, Money.total(Money.parse("300.10"), 3))
    }
    @Test fun invalidAmountsAndDurationsAreRejected() {
        for (value in listOf("-1", "NaN", "Infinity", "1.001", "1e4", "", "abc")) {
            try { Money.parse(value); fail(value) } catch (_: IllegalArgumentException) { }
        }
        for (period in listOf(-1, 0, 1201)) {
            try { Money.total(100, period); fail("period $period") } catch (_: IllegalArgumentException) { }
        }
    }
    @Test fun initialTransactionRowsAreNotCountedTwice() {
        val rows = listOf(TransactionEntity("a", "p", "Tenant", 1000.0, "date", "Initial Downpayment"), TransactionEntity("b", "p", "Tenant", 500.0, "date", "Advance Payment"))
        val result = PaymentTotals.forRecord(rent, rows)
        assertEquals(150000L, result.paid); assertEquals(300000L, result.balance)
    }
    @Test fun additionalPaymentsCountOnlyForTheirOwnRecord() {
        val rows = listOf(TransactionEntity("a", "p", "Tenant", 3000.0, "date", "Additional Payment"), TransactionEntity("b", "other", "Other", 9000.0, "date", "Additional Payment"))
        val result = PaymentTotals.forRecord(rent, rows)
        assertEquals(0L, result.balance); assertEquals("Paid", result.status)
    }
    @Test fun shortStaysUseDailyRateRatherThanMonthlyDivision() {
        val stay = rent.copy(isShortTerm = true, monthlyRate = 0.0, dailyRate = 350.0, monthsToStay = 0, daysToStay = 2, downpayment = 100.0, advancePayment = 0.0)
        val result = PaymentTotals.forRecord(stay, emptyList())
        assertEquals(70000L, result.total); assertEquals(60000L, result.balance)
    }
    @Test fun legacyShortStayWithoutASavedRateRequiresReview() {
        val result = PaymentTotals.forRecord(rent.copy(isShortTerm = true, dailyRate = 0.0, daysToStay = 3), emptyList())
        assertTrue(result.needsReview)
        assertEquals("Needs review", result.status)
    }
}
