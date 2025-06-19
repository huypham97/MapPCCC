package com.example.mappccc.ui.home.model

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import com.example.mappccc.R

data class LocationButtonState(
    @DrawableRes val iconRes: Int,
    @ColorRes val tintColorRes: Int,
    val isEnabled: Boolean
) {
    companion object {
        fun fromPermissionStatus(hasPermission: Boolean): LocationButtonState {
            return if (hasPermission) {
                LocationButtonState(
                    iconRes = R.drawable.ic_my_location,
                    tintColorRes = R.color.color_007aff,
                    isEnabled = true,
                )
            } else {
                LocationButtonState(
                    iconRes = R.drawable.ic_my_location_disabled,
                    tintColorRes = R.color.color_ff3b30,
                    isEnabled = false,
                )
            }
        }
    }
}