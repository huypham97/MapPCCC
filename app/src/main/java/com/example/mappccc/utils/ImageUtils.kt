package com.example.mappccc.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.core.graphics.createBitmap
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory

fun byteArrayToBitmap(data: ByteArray): Bitmap? {
    return BitmapFactory.decodeByteArray(data, 0, data.size)
}

fun bitmapDescriptorFromVector(context: Context, @DrawableRes resId: Int): BitmapDescriptor? {
    return ContextCompat.getDrawable(context, resId)?.run {
        setBounds(0, 0, intrinsicWidth, intrinsicHeight)
        val bitmap = createBitmap(intrinsicWidth, intrinsicHeight)
        draw(Canvas(bitmap))
        BitmapDescriptorFactory.fromBitmap(bitmap)
    }
}