package com.sigma.launcher

import android.content.Context
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.os.Build
import android.widget.ImageView

class Scene(context: Context) : ImageView(context) {
    init {
        scaleType = ScaleType.CENTER_CROP
        setBackgroundColor(Color.parseColor("#1E1A4D"))
        val id = resources.getIdentifier("background", "raw", context.packageName)
        if (id != 0 && Build.VERSION.SDK_INT >= 28) {
            val image = ImageDecoder.decodeDrawable(ImageDecoder.createSource(resources, id))
            setImageDrawable(image)
            (image as? AnimatedImageDrawable)?.start()
        }
    }
}
