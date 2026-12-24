package com.sigma.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.pm.ActivityInfo
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.SystemClock
import android.view.*
import android.widget.*
import org.json.JSONObject
import java.net.URL
import kotlin.math.sin

class Petals(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(c: Canvas) {
        val t = (SystemClock.uptimeMillis() % 600000) / 1000f
        for (i in 0..34) {
            val fall = (t * (0.05f + i % 5 * 0.012f) + i * 0.137f) % 1f
            val x = (i * 0.618f % 1f) * width + sin(t + i) * 30
            val y = fall * height
            paint.color = Color.parseColor(if (i % 2 == 0) "#CCF9A8D4" else "#CCF472B6")
            c.save()
            c.rotate(t * 60 + i * 40, x, y)
            c.drawOval(x - 9, y - 5, x + 9, y + 5, paint)
            c.restore()
        }
        postInvalidateOnAnimation()
    }
}

class MainActivity : Activity() {
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun glass(color: String = "#D0111A33", stroke: String = "#66F9A8D4") = GradientDrawable().apply {
        setColor(Color.parseColor(color))
        cornerRadius = dp(18).toFloat()
        setStroke(dp(1), Color.parseColor(stroke))
    }

    private fun label(t: String, size: Float, color: String = "#FFFFFF") = TextView(this).apply {
        text = t
        textSize = size
        setTextColor(Color.parseColor(color))
        gravity = Gravity.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }

    private fun soon() = Toast.makeText(this, "Coming soon", Toast.LENGTH_SHORT).show()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        val prefs = getPreferences(Context.MODE_PRIVATE)

        val root = FrameLayout(this).apply { layoutDirection = View.LAYOUT_DIRECTION_LTR }
        root.addView(Scene(this))
        root.addView(Petals(this))
        val screen = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            fitsSystemWindows = true
        }
        root.addView(screen)

        // top bar
        val top = LinearLayout(this).apply {
            background = glass()
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(4), dp(12), dp(4))
        }
        val avatar = label("Σ", 20f).apply { background = glass("#EC4899", "#FFFFFF") }
        top.addView(avatar, LinearLayout.LayoutParams(dp(38), dp(38)))
        val account = label("", 12f).apply {
            gravity = Gravity.START
            setPadding(dp(10), 0, 0, 0)
            text = "${prefs.getString("player", "Player")}\nOffline account"
        }
        account.setOnClickListener {
            val input = EditText(this)
            input.setText(prefs.getString("player", "Player"))
            AlertDialog.Builder(this).setTitle("Player name").setView(input)
                .setPositiveButton("Save") { _, _ ->
                    val name = input.text.toString().trim().ifEmpty { "Player" }
                    prefs.edit().putString("player", name).apply()
                    account.text = "$name\nOffline account"
                }.show()
        }
        top.addView(account)
        top.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
        val skins = label("👕 Skins", 12f).apply { setOnClickListener { soon() } }
        top.addView(skins, LinearLayout.LayoutParams(dp(80), -1))
        val gear = label("⚙", 26f)
        top.addView(gear, LinearLayout.LayoutParams(dp(44), -1))
        screen.addView(top, LinearLayout.LayoutParams(-1, dp(50)).apply {
            setMargins(dp(8), dp(6), dp(8), dp(6))
        })

        val row = LinearLayout(this)
        screen.addView(row, LinearLayout.LayoutParams(-1, 0, 1f))

        // left menu
        val menu = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = glass()
            setPadding(dp(5), dp(5), dp(5), dp(5))
        }
        row.addView(menu, LinearLayout.LayoutParams(dp(82), -1).apply { setMargins(dp(8), 0, 0, dp(8)) })
        val items = listOf("🏠\nHome", "📦\nVersions", "🧩\nMods", "🎮\nControls", "📁\nFolder")
            .map { label(it, 11f) }
        items.forEach { menu.addView(it, LinearLayout.LayoutParams(-1, 0, 1f)) }
        items[0].background = glass("#66EC4899")

        val content = FrameLayout(this)
        row.addView(content, LinearLayout.LayoutParams(0, -1, 1f).apply {
            setMargins(dp(8), 0, dp(8), dp(8))
        })

        val title = label("SIGMA LAUNCHER", 34f).apply {
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
            setShadowLayer(20f, 0f, 6f, Color.parseColor("#EC4899"))
        }
        content.addView(title, FrameLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })

        // bottom bar
        val bottom = LinearLayout(this).apply {
            background = glass()
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(8), dp(8), dp(8))
        }
        bottom.addView(label("🌸", 26f))
        val versions = Spinner(this)
        bottom.addView(versions, LinearLayout.LayoutParams(dp(150), -1).apply { marginStart = dp(8) })
        val versionGear = label("⚙", 24f).apply { setOnClickListener { gear.performClick() } }
        bottom.addView(versionGear, LinearLayout.LayoutParams(dp(44), -1))
        bottom.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
        val play = label("LOADING...", 18f).apply { background = glass("#EC4899", "#FFFFFF") }
        bottom.addView(play, LinearLayout.LayoutParams(dp(170), -1))
        content.addView(bottom, FrameLayout.LayoutParams(-1, dp(68), Gravity.BOTTOM))

        setContentView(root)
        SettingsPage.attach(this, content, gear)

        fun home() { content.getChildAt(content.childCount - 1).visibility = View.GONE }
        items[0].setOnClickListener { home(); VersionsPage.close(content) }
        items[1].setOnClickListener { home(); VersionsPage.open(this, content, versions) }
        items[2].setOnClickListener { soon() }
        items[3].setOnClickListener { soon() }
        items[4].setOnClickListener {
            Toast.makeText(this, getExternalFilesDir(null)?.path, Toast.LENGTH_LONG).show()
        }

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
                    play.text = "Launch Game"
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
