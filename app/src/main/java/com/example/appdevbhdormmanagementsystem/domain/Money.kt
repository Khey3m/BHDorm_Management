package com.example.appdevbhdormmanagementsystem.domain

import java.math.BigDecimal
import java.math.RoundingMode

object Money {
    private const val MAX = 1_000_000_000_000L
    fun parse(value: String): Long {
        require(value.trim().matches(Regex("[0-9]+(?:\\.[0-9]{1,2})?"))) { "Enter a non-negative amount with at most two decimal places." }
        val result = try { BigDecimal(value.trim()).movePointRight(2).longValueExact() }
            catch (_: ArithmeticException) { throw IllegalArgumentException("Amount is too large.") }
        require(result in 0..MAX) { "Amount is too large." }
        return result
    }
    fun fromStored(value: Double): Long {
        require(value.isFinite() && value >= 0) { "Invalid stored amount." }
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact().also { require(it in 0..MAX) }
    }
    fun asDouble(value: Long) = BigDecimal.valueOf(value, 2).toDouble()
    fun text(value: Long) = BigDecimal.valueOf(value, 2).toPlainString()
    fun total(rate: Long, periods: Int): Long {
        require(rate in 0..MAX) { "Enter a valid rate." }
        require(periods in 1..1200) { "Enter a valid stay duration." }
        return Math.multiplyExact(rate, periods.toLong()).also { require(it <= MAX) { "Total is too large." } }
    }
}
