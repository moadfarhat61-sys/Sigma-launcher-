package com.sigma.launcher

import android.content.Context
import android.graphics.*
import android.os.SystemClock
import android.view.View
import kotlin.math.abs
import kotlin.math.sin

class Scene(context: Context) : View(context) {
    private val p = Paint()
    private var sky: Shader? = null
    private var glow: Shader? = null
    private val stars = java.util.Random(7).let { r ->
        List(90) { floatArrayOf(r.nextFloat(), r.nextFloat() * 0.6f, r.nextFloat() * 6f) }
    }

    private fun c(s: String) = Color.parseColor(s)

    private fun box(cv: Canvas, x: Float, y: Float, w: Float, h: Float, color: String) {
        p.color = c(color)
        cv.drawRect(x, y, x + w, y + h, p)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        sky = LinearGradient(0f, 0f, 0f, h.toFloat(),
            intArrayOf(c("#050314"), c("#1E0F4D"), c("#7C3AED"), c("#F472B6")),
            null, Shader.TileMode.CLAMP)
        glow = RadialGradient(w * 0.2f, h * 0.45f, maxOf(1f, h * 0.6f),
            c("#99F0ABFC"), Color.TRANSPARENT, Shader.TileMode.CLAMP)
    }

    override fun onDraw(cv: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val t = (SystemClock.uptimeMillis() % 600000) / 1000f

        p.color = Color.BLACK
        p.shader = sky
        cv.drawRect(0f, 0f, w, h, p)
        p.shader = glow
        cv.drawRect(0f, 0f, w, h, p)
        p.shader = null

        for (s in stars) {
            p.color = Color.argb((140 + 100 * sin(t * 2 + s[2])).toInt(), 255, 255, 255)
            cv.drawRect(s[0] * w, s[1] * h, s[0] * w + 4, s[1] * h + 4, p)
        }

        // aurora
        val step = w / 60f
        for (k in 0..2) {
            val color = listOf("#22D3EE", "#34D399", "#A78BFA")[k]
            for (i in 0..60) {
                val y = h * (0.12f + 0.08f * k) + sin(i * 0.12f + t * 0.7f + k * 2) * h * 0.06f
                for (layer in 1..3) {
                    p.color = c(color)
                    p.alpha = 16
                    cv.drawRect(i * step, y, i * step + step, y + h * 0.05f * layer, p)
                }
            }
        }

        // clouds
        for (i in 0..3) {
            val x = ((i * 0.37f + t * 0.008f * (i + 2)) % 1.3f - 0.15f) * w
            val y = h * (0.3f + 0.07f * i)
            box(cv, x, y, w * 0.11f, h * 0.035f, "#33FFFFFF")
            box(cv, x + w * 0.025f, y - h * 0.025f, w * 0.055f, h * 0.025f, "#33FFFFFF")
        }

        // far hills
        val s = h / 18f
        var x = 0f
        var n = 0
        while (x < w) {
            val top = h * 0.68f + sin(n * 0.55f) * s * 1.5f
            box(cv, x, (top / s).toInt() * s, s + 1, h, "#3B1C78")
            x += s
            n++
        }

        // main mountain
        val cx = w * 0.2f
        val peak = h * 0.55f
        for (i in -14..14) {
            val top = peak + maxOf(0, abs(i) - 2) * s * 0.8f
            box(cv, cx + i * s - s / 2, top, s + 1, h, "#1A0F3D")
            if (abs(i) < 7) box(cv, cx + i * s - s / 2, top, s + 1, s * 0.6f, "#C4B5FD")
        }

        // hero
        val u = h * 0.012f
        val bob = sin(t * 2) * u * 0.4f
        val y = peak + bob
        for (j in 0..8) {
            val wave = sin(t * 5 - j * 0.7f) * u * j * 0.3f
            box(cv, cx - 3 * u - j * 1.6f * u, y - 13 * u + wave, 1.8f * u, 1.8f * u, "#F472B6")
        }
        box(cv, cx - 2.6f * u, peak - 6 * u, 2.2f * u, 6 * u, "#2E2A55")
        box(cv, cx + 0.4f * u, peak - 6 * u, 2.2f * u, 6 * u, "#2E2A55")
        box(cv, cx - 2.6f * u, peak - u, 2.6f * u, u, "#22D3EE")
        box(cv, cx + 0.4f * u, peak - u, 2.6f * u, u, "#22D3EE")
        box(cv, cx - 3 * u, y - 13 * u, 6 * u, 7 * u, "#7C3AED")
        box(cv, cx - 3 * u, y - 7.5f * u, 6 * u, u, "#22D3EE")
        box(cv, cx - 4.8f * u, y - 13 * u, 1.8f * u, 6 * u, "#5B21B6")
        box(cv, cx + 3 * u, y - 13 * u, 1.8f * u, 6 * u, "#5B21B6")
        box(cv, cx - 3.5f * u, y - 20 * u, 7 * u, 7 * u, "#4C1D95")
        box(cv, cx - 2.2f * u, y - 18.5f * u, 5.7f * u, 4.5f * u, "#0F0A1F")
        box(cv, cx - 1.4f * u, y - 17.5f * u, 5.4f * u, 2.6f * u, "#5522D3EE")
        box(cv, cx - u, y - 17 * u, 4.5f * u, 1.5f * u, "#67E8F9")

        // fireflies
        for (i in 0..24) {
            val fx = (i * 0.618f % 1f) * w + sin(t + i) * 20
            val fy = h - ((t * (0.02f + i % 5 * 0.006f) + i * 0.13f) % 0.6f) * h
            box(cv, fx - 4, fy - 4, 12f, 12f, "#33FDE68A")
            box(cv, fx, fy, 4f, 4f, "#FDE68A")
        }

        postInvalidateOnAnimation()
    }
}
