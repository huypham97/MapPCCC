package com.example.mappccc.utils

import com.bumptech.glide.load.model.GlideUrl
import com.bumptech.glide.load.model.LazyHeaders
import com.example.mappccc.utils.Constant

object Common {

    fun handleGlideUrl(url: String): GlideUrl =
        GlideUrl(url, LazyHeaders.Builder().addHeader("Referer", NetworkConstants.BASE_URL).build())

}
