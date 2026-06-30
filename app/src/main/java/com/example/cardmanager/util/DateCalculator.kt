package com.example.cardmanager.util

import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class BillingInfo(
    val daysUntilStatement: Int,
    val daysUntilDue: Int,
    val statementDate: LocalDate,
    val dueDate: LocalDate
)

enum class BillingUrgency { CRITICAL, HIGH, MEDIUM, LOW }

object DateCalculator {

    fun calculate(statementDay: Int, gracePeriodDays: Int): BillingInfo {
        val today = LocalDate.now()
        val day   = statementDay.coerceIn(1, 28)

        val statDate = if (today.dayOfMonth < day) {
            today.withDayOfMonth(day)
        } else {
            today.plusMonths(1).withDayOfMonth(day)
        }
        val dueDate = statDate.plusDays(gracePeriodDays.toLong())

        return BillingInfo(
            daysUntilStatement = ChronoUnit.DAYS.between(today, statDate).toInt(),
            daysUntilDue       = ChronoUnit.DAYS.between(today, dueDate).toInt(),
            statementDate      = statDate,
            dueDate            = dueDate
        )
    }

    fun urgency(daysUntilStatement: Int): BillingUrgency = when {
        daysUntilStatement <= 1 -> BillingUrgency.CRITICAL
        daysUntilStatement <= 3 -> BillingUrgency.HIGH
        daysUntilStatement <= 7 -> BillingUrgency.MEDIUM
        else                    -> BillingUrgency.LOW
    }
}
