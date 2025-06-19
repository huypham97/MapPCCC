package com.example.mappccc.utils

import java.text.DecimalFormat

object StringUtils {

    fun Int?.toFormattedDistanceKm(): String {
        return this?.let { distanceInMeters ->
            val distanceInKm = distanceInMeters / NUM_1000
            val decimalFormat = DecimalFormat("#.#")
            "${decimalFormat.format(distanceInKm)} km"
        } ?: Constant.EMPTY
    }

    fun Int?.toFormattedDurationMin(): String {
        return this?.let { seconds ->
            when {
                seconds <= 0 -> "0 phút"
                seconds < 60 -> "< 1 phút"
                seconds < 3600 -> "${seconds / 60} phút"
                else -> {
                    val hours = seconds / 3600
                    val minutes = (seconds % 3600) / 60
                    when {
                        minutes > 0 -> "$hours giờ $minutes phút"
                        else -> "$hours giờ"
                    }
                }
            }
        } ?: "0 phút"
    }

    const val NUM_1000 = 1000.0
}