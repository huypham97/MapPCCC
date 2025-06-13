package com.example.mappccc.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Route(
    val points: List<Location>,
    val distance: Double,
    val duration: Long,
) : Parcelable