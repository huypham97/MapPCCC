package com.example.mappccc.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory

fun byteArrayToBitmap(data: ByteArray): Bitmap? {
    return BitmapFactory.decodeByteArray(data, 0, data.size)
}