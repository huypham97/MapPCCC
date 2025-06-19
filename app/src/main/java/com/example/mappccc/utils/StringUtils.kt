package com.example.mappccc.utils

import java.text.DecimalFormat

object StringUtils {

    fun Int?.toFormattedDistance(): String {
        return this?.let { distanceInMeters ->
            when {
                distanceInMeters < NUM_1000 -> "$distanceInMeters m"
                else -> {
                    val distanceInKm = distanceInMeters / NUM_1000
                    val decimalFormat = DecimalFormat("#.#")
                    "${decimalFormat.format(distanceInKm)} km"
                }
            }
        } ?: Constant.EMPTY
    }

    fun Int?.toFormattedDuration(): String {
        return this?.let { totalSeconds ->
            when {
                totalSeconds <= 0 -> "0 giây"
                totalSeconds < 60 -> "$totalSeconds giây"
                totalSeconds < 3600 -> {
                    val minutes = totalSeconds / 60
                    "$minutes phút"
                }
                totalSeconds < 86400 -> { // < 24 hours
                    val hours = totalSeconds / 3600
                    val remainingSeconds = totalSeconds % 3600
                    val minutes = remainingSeconds / 60

                    when {
                        minutes > 0 -> "$hours giờ $minutes phút"
                        else -> "$hours giờ"
                    }
                }
                else -> { // >= 24 hours
                    val days = totalSeconds / 86400
                    val remainingSeconds = totalSeconds % 86400
                    val hours = remainingSeconds / 3600

                    when {
                        hours > 0 -> "$days ngày $hours giờ"
                        else -> "$days ngày"
                    }
                }
            }
        } ?: "0 giây"
    }

    const val NUM_1000 = 1000.0
}