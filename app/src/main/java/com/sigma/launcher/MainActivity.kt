package com.sigma.launcher

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.*
import android.widget.*
import org.json.JSONObject
import java.net.URL

class MainActivity : Activity() {
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun box(c: String, stroke: String? = null) = GradientDrawable().apply {
        setColor(Color.parseColor(c))
        cornerRadius = dp(14).toFloat()
        if (stroke != null) setStroke(dp(2), Color.parseColor(stroke))
    }

    private fun label(t: String, size: Float, c: String = "#FFFFFF") = TextView(this).apply {
        text = t
        textSize = size
        setTextColor(Color.parseColor(c))
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE

        val root = LinearLayout(this).apply {
            layoutDirection = View.LAYOUT_DIRECTION_LTR
            setBackgroundColor(Color.parseColor("#0D0B16"))
            fitsSystemWindows = true
        }
        val menu = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), dp(8), dp(10), dp(8))
        }
        menu.addView(label("Σ  Player", 18f))
        menu.addView(label("Offline", 11f, "#22D3EE"))

        val title = label("SIGMA", 54f).apply {
            letterSpacing = 0.2f
            gravity = Gravity.CENTER
            setShadowLayer(24f, 0f, 8f, Color.parseColor("#22D3EE"))
        }
        val subtitle = label("LAUNCHER", 16f, "#C4B5FD").apply { gravity = Gravity.CENTER }

        val names = listOf("▶  Play", "📦  Installations", "🎨  Skins", "📰  News", "⚙  Settings")
        val items = mutableListOf<TextView>()
        names.forEachIndexed { i, name ->
            val item = label(name, 13f)
            item.gravity = Gravity.CENTER_VERTICAL
            item.setPadding(dp(12), 0, 0, 0)
            item.background = if (i == 0) box("#2A1760", "#22D3EE") else box("#00000000")
            item.setOnClickListener {
                items.forEach { it.background = box("#00000000") }
                item.background = box("#2A1760", "#22D3EE")
                title.text = if (i == 0) "SIGMA" else name.substringAfter("  ").uppercase()
                title.textSize = if (i == 0) 54f else 30f
                subtitle.text = if (i == 0) "LAUNCHER" else "COMING SOON"
            }
            items.add(item)
            menu.addView(item, LinearLayout.LayoutParams(-1, dp(38)).apply { topMargin = dp(4) })
        }

        val main = FrameLayout(this)
        main.addView(Scene(this))

        val header = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        header.addView(title)
        header.addView(subtitle)
        main.addView(header, FrameLayout.LayoutParams(-1, -2).apply { topMargin = dp(64) })

        val top = LinearLayout(this)
        for (name in listOf("FILES", "SERVERS")) {
            val b = label(name, 13f)
            b.gravity = Gravity.CENTER
            b.background = box("#AA17132B", "#7C3AED")
            b.setOnClickListener { Toast.makeText(this, "Coming soon", Toast.LENGTH_SHORT).show() }
            top.addView(b, LinearLayout.LayoutParams(dp(100), dp(40)).apply { marginStart = dp(10) })
        }
        main.addView(top, FrameLayout.LayoutParams(-2, -2, Gravity.TOP or Gravity.RIGHT).apply {
            setMargins(0, dp(12), dp(14), 0)
        })

        val versions = Spinner(this)
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = box("#DD17132B", "#7C3AED")
            setPadding(dp(14), dp(6), dp(10), dp(2))
        }
        card.addView(label("Selected Version", 11f, "#A5A0C0"))
        card.addView(versions, LinearLayout.LayoutParams(-1, dp(40)))

        val play = label("LOADING...", 24f).apply {
            gravity = Gravity.CENTER
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.parseColor("#06B6D4"), Color.parseColor("#8B5CF6"))
            ).apply {
                cornerRadius = dp(14).toFloat()
                setStroke(dp(2), Color.parseColor("#A5F3FC"))
            }
        }

        val bottom = LinearLayout(this)
        bottom.addView(card, LinearLayout.LayoutParams(0, dp(68), 1f))
        bottom.addView(play, LinearLayout.LayoutParams(dp(210), dp(68)).apply { marginStart = dp(16) })
        main.addView(bottom, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM).apply {
            setMargins(dp(20), 0, dp(20), dp(14))
        })

        root.addView(ScrollView(this).apply { addView(menu) }, LinearLayout.LayoutParams(dp(180), -1))
        root.addView(main, LinearLayout.LayoutParams(0, -1, 1f))
        setContentView(root)
        SettingsPage.attach(this, main, items[4])

        val prefs = getPreferences(Context.MODE_PRIVATE)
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
                    versions.setSelection(list.indexOf(prefs.getString("version", "")).coerceAtLeast(0))
                    play.text = "PLAY"
                    play.setOnClickListener {
                        val v = versions.selectedItem.toString()
                        prefs.edit().putString("version", v).apply()
                        Downloader.start(this, v, play)
                    }
                }
            } catch (e: Exception) {
                runOnUiThread { play.text = "NO INTERNET" }
            }
        }.start()
    }
}
