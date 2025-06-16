package com.example.mappccc.ui.home.model

import android.os.Parcelable
import com.example.mappccc.ui.direction.DirectionBottomSheetFragment.Companion.DIRECT_FROM_CURRENT_LOCATION_TYPE
import com.google.android.gms.maps.model.LatLng
import kotlinx.parcelize.Parcelize

@Parcelize
data class DirectionsResult(
    val destination: LatLng? = null,
    val distance: Int = -1,
    val duration: Int = -1,
    val destinationName: String? = null,
    val type: String = DIRECT_FROM_CURRENT_LOCATION_TYPE,
) : Parcelable