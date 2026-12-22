package com.sigma.launcher

import android.app.Activity
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import org.json.JSONObject
import java.net.URL

class MainActivity : Activity() {
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun box(c: String) = GradientDrawable().apply {
        setColor(Color.parseColor(c))
        cornerRadius = dp(12).toFloat()
    }

    private fun label(t: String, size: Float, c: String = "#FFFFFF") = TextView(this).apply {
        text = t
        textSize = size
        setTextColor(Color.parseColor(c))
        gravity = Gravity.CENTER
    }

    private fun column(bg: String) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(Color.parseColor(bg))
        setPadding(dp(16), dp(16), dp(16), dp(16))
    }

    private fun LinearLayout.put(v: View, h: Int = -2, top: Int = 0) {
        addView(v, LinearLayout.LayoutParams(-1, h).apply { topMargin = dp(top) })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE

        val root = LinearLayout(this).apply {
            layoutDirection = View.LAYOUT_DIRECTION_LTR
            setBackgroundColor(Color.parseColor("#0E1117"))
            fitsSystemWindows = true
        }
        val menu = column("#151A23")
        val center = column("#0E1117").apply { gravity = Gravity.CENTER }
        val side = column("#151A23")

        val pageTitle = label("Σ", 72f, "#8B5CF6")
        val pageText = label("Welcome to Sigma Launcher", 18f, "#8B93A7")
        center.put(pageTitle)
        center.put(pageText, top = 8)

        menu.put(label("Σ Sigma", 22f))
        val pages = listOf(
            "🏠  Home" to "Welcome to Sigma Launcher",
            "🧩  Mods" to "Mods coming soon",
            "🎮  Controls" to "Touch controls coming soon",
            "👤  Account" to "Sign in coming soon",
            "⚙️  Settings" to "Settings coming soon"
        )
        val items = mutableListOf<TextView>()
        pages.forEachIndexed { i, page ->
            val item = label(page.first, 15f)
            item.background = box(if (i == 0) "#7C3AED" else "#1C2230")
            item.setOnClickListener {
                items.forEach { it.background = box("#1C2230") }
                item.background = box("#7C3AED")
                pageTitle.text = if (i == 0) "Σ" else page.first
                pageTitle.textSize = if (i == 0) 72f else 28f
                pageText.text = page.second
            }
            items.add(item)
            menu.put(item, dp(42), 8)
        }

        val versions = Spinner(this).apply {
            background = box("#1C2230")
            setPopupBackgroundDrawable(box("#1C2230"))
        }
        val play = Button(this).apply {
            text = "Loading..."
            textSize = 20f
            setTextColor(Color.WHITE)
            background = box("#16A34A")
            stateListAnimator = null
            isEnabled = false
        }
        side.put(label("Version", 14f, "#8B93A7"))
        side.put(versions, dp(52), 8)
        side.addView(View(this), LinearLayout.LayoutParams(-1, 0, 1f))
        side.put(play, dp(64))

        root.addView(ScrollView(this).apply { addView(menu) }, LinearLayout.LayoutParams(dp(180), -1))
        root.addView(center, LinearLayout.LayoutParams(0, -1, 1f))
        root.addView(side, LinearLayout.LayoutParams(dp(220), -1))
        setContentView(root)

        Thread {
            try {
                val json = URL("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json").readText()
                val all = JSONObject(json).getJSONArray("versions")
                val list = (0 until all.length())
                    .map { all.getJSONObject(it) }
                    .filter { it.getString("type") == "release" }
                    .map { it.getString("id") }
                runOnUiThread {
                    versions.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, list)
                    play.text = "▶  PLAY"
                    play.isEnabled = true
                    play.setOnClickListener {
                        Toast.makeText(this, "Selected ${versions.selectedItem}", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread { play.text = "No internet" }
            }
        }.start()
    }
}
