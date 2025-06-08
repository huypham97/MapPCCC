package com.example.mappccc.utils

import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import com.bumptech.glide.load.model.GlideUrl
import com.bumptech.glide.load.model.LazyHeaders
import com.example.mappccc.MapPCCCApplication

object CommonUtils {

    fun handleGlideUrl(url: String): GlideUrl =
        GlideUrl(
            url,
            LazyHeaders.Builder().addHeader("Referer", NetworkConstants.BASE_URL).build(),
        )

    fun getString(@StringRes id: Int): String {
        return MapPCCCApplication.appContext.getString(id)
    }

    fun getColor(@ColorRes id: Int): Int {
        return ContextCompat.getColor(MapPCCCApplication.appContext, id)
    }
}
