package com.demo.huynhtanphat_k234111414_m01

import java.text.NumberFormat
import java.util.Locale

object Money {
    private val fmt: NumberFormat = NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }

    fun format(value: Double): String = "$" + fmt.format(value)
}