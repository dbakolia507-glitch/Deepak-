package com.example.util

import java.util.Locale
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

object FormatUtils {

    private val SUFFIXES = arrayOf(
        "", "K", "M", "B", "T", "Aa", "Bb", "Cc", "Dd", "Ee", "Ff", "Gg", "Hh", "Ii", "Jj"
    )

    fun formatCurrency(amount: Double): String {
        if (amount < 0) return "$0"
        if (amount < 1000) {
            return String.format(Locale.US, "$%.0f", amount)
        }

        val exp = (log10(amount) / 3).toInt()
        val index = exp.coerceAtMost(SUFFIXES.size - 1)
        val value = amount / 10.0.pow((index * 3).toDouble())

        return if (value < 10) {
            String.format(Locale.US, "$%.2f%s", value, SUFFIXES[index])
        } else if (value < 100) {
            String.format(Locale.US, "$%.1f%s", value, SUFFIXES[index])
        } else {
            String.format(Locale.US, "$%.0f%s", value, SUFFIXES[index])
        }
    }

    fun formatNumber(amount: Double): String {
        return formatCurrency(amount).replace("$", "")
    }

    fun formatTime(seconds: Long): String {
        if (seconds <= 0) return "00:00"
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        val s = seconds % 60
        return if (h > 0) {
            String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
        } else {
            String.format(Locale.US, "%02d:%02d", m, s)
        }
    }
}
