package com.example.mappccc.utils

import java.text.DecimalFormat

object StringUtils {

    fun Int?.toFormattedDistanceKm(): String {
        return this?.let { distanceInMeters ->
            val distanceInKm = distanceInMeters / NUM_1000
            val decimalFormat = DecimalFormat("#.#")
            "${decimalFormat.format(distanceInKm)} km"
        } ?: ""
    }

    const val NUM_1000 = 1000.0
}