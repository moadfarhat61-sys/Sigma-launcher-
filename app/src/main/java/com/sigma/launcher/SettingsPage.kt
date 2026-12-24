package com.sigma.launcher

import android.app.*
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*

object SettingsPage {
    fun attach(a: Activity, parent: FrameLayout, menuItem: View) {
        val d = a.resources.displayMetrics.density
        fun dp(v: Int) = (v * d).toInt()
        val prefs = a.getSharedPreferences("settings", Context.MODE_PRIVATE)
        fun box(c: String) = GradientDrawable().apply {
            setColor(Color.parseColor(c))
            cornerRadius = dp(14).toFloat()
            setStroke(dp(1), Color.parseColor("#66F9A8D4"))
        }
        fun text(t: String, size: Float = 14f, c: String = "#FFFFFF") = TextView(a).apply {
            this.text = t
            textSize = size
            setTextColor(Color.parseColor(c))
        }
        val page = LinearLayout(a).apply {
            background = box("#F50B1026")
            setPadding(dp(8), dp(8), dp(8), dp(8))
            isClickable = true
            visibility = View.GONE
        }
        val side = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL }
        val body = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL }
        var card = body

        fun section(t: String) {
            card = LinearLayout(a).apply {
                orientation = LinearLayout.VERTICAL
                background = box("#D0111A33")
                setPadding(dp(14), dp(8), dp(14), dp(12))
            }
            card.addView(text(t, 13f, "#F9A8D4"))
            body.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
        }
        fun row(name: String, desc: String): LinearLayout {
            val r = LinearLayout(a).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, dp(12), 0, 0)
            }
            r.addView(text(name, 15f))
            if (desc.isNotEmpty()) r.addView(text(desc, 11f, "#A5A0C0"))
            card.addView(r)
            return r
        }
        fun sw(name: String, key: String, def: Boolean = false, desc: String = "") {
            row(name, desc).addView(Switch(a).apply {
                isChecked = prefs.getBoolean(key, def)
                setOnCheckedChangeListener { _, on -> prefs.edit().putBoolean(key, on).apply() }
            }, LinearLayout.LayoutParams(-2, -2))
        }
        fun bar(name: String, key: String, lo: Int, hi: Int, def: Int, unit: String, desc: String = "") {
            val r = row(name, desc)
            val now = prefs.getInt(key, def)
            val value = text("$now$unit", 12f, "#F9A8D4")
            val s = SeekBar(a).apply { min = lo; max = hi; progress = now }
            s.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(x: SeekBar?, p: Int, u: Boolean) {
                    value.text = "$p$unit"
                    prefs.edit().putInt(key, p).apply()
                }
                override fun onStartTrackingTouch(x: SeekBar?) {}
                override fun onStopTrackingTouch(x: SeekBar?) {}
            })
            r.addView(value)
            r.addView(s)
        }
        fun pick(name: String, key: String, vararg options: String) {
            val r = row(name, "")
            val value = text(prefs.getString(key, options[0]) ?: options[0], 12f, "#A5A0C0")
            r.addView(value)
            r.setOnClickListener {
                AlertDialog.Builder(a).setTitle(name)
                    .setSingleChoiceItems(arrayOf(*options), options.indexOf(value.text.toString())) { dialog, i ->
                        value.text = options[i]
                        prefs.edit().putString(key, options[i]).apply()
                        dialog.dismiss()
                    }.setNegativeButton("Cancel", null).show()
            }
        }
        fun field(name: String, key: String, def: String) {
            val e = EditText(a)
            e.setText(prefs.getString(key, def))
            e.setSingleLine()
            e.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, x: Int, y: Int, z: Int) {}
                override fun onTextChanged(s: CharSequence?, x: Int, y: Int, z: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    prefs.edit().putString(key, s.toString()).apply()
                }
            })
            row(name, "").addView(e, LinearLayout.LayoutParams(-1, -2))
        }
        fun act(name: String, desc: String, msg: String = "Coming soon") {
            row(name, desc).setOnClickListener { Toast.makeText(a, msg, Toast.LENGTH_SHORT).show() }
        }

        fun show(tab: String) {
            body.removeAllViews()
            when (tab) {
                "Video" -> {
                    section("Video Settings")
                    pick("Renderer", "renderer", "LTW (OpenGL ES 3)", "Kopper Zink (MC ≤ 26.2)",
                        "VirGLRenderer (MC ≤ 26.2)", "Freedreno", "Panfrost (Mali, MC ≤ 1.21.4)",
                        "MobileGlues (OpenGL 4.0, 1.17+)")
                    act("Local Renderer Import", "Import renderer plugins from your phone")
                    pick("Graphics API (26.2+)", "api", "Vulkan (experimental)", "OpenGL")
                    pick("Vulkan Driver", "vulkan", "Turnip", "System")
                    sw("Fullscreen Mode", "fullscreen", true, "Ignore the notch")
                    sw("Fullscreen (Non-Game)", "fullscreenMenu", true)
                    sw("Custom Resolution", "customRes")
                    field("Width", "resW", "2000")
                    field("Height", "resH", "720")
                    act("Apply Resolution", "", "Saved")
                    sw("Stretched", "stretched", true, "Fill the whole screen")
                    bar("Resolution Scaling", "resolution", 25, 100, 100, "%")
                    sw("Sustained Performance Mode", "sustained", false, "Limit peak performance to stay cool")
                    sw("Request Max Refresh Rate", "maxHz", true, "Uses a bit more battery")
                    sw("SFPEW Layer (MobileGlues)", "sfpewGlues", true, "For versions below 1.17")
                    sw("SFPEW Layer (Renderer Plugins)", "sfpewPlugins")
                    sw("Alternative Surface Rendering", "altSurface")
                    sw("V-Sync with Zink", "vsyncZink")
                    sw("System Vulkan Driver", "systemVulkan", false, "Use instead of Turnip on Adreno")
                }
                "Control" -> {
                    section("Touch controls")
                    bar("Mouse sensitivity", "sensitivity", 25, 300, 100, "%")
                    bar("Button opacity", "opacity", 10, 100, 70, "%")
                    bar("Button size", "buttonSize", 50, 200, 100, "%")
                    sw("Gyroscope", "gyro")
                    section("Controller settings")
                    act("Remap Controller Buttons", "Change the key bound to each button")
                    act("Reset Controller Mapping", "Restore default buttons")
                    bar("Joystick Deadzone", "deadzone", 0, 300, 100, "%", "Increase if the joystick drifts")
                }
                "Game" -> {
                    section("Java tweaks")
                    pick("Java runtime", "java", "Auto", "Java 8", "Java 17", "Java 21")
                    field("JVM arguments", "jvmArgs", "")
                    bar("Memory", "ram", 512, 8192, 2048, " MB")
                    sw("Sandbox security manager", "sandbox", true)
                    section("Game menu")
                    sw("Memory info", "memInfo")
                    sw("Show FPS", "fps", true)
                    field("Memory prefix", "memPrefix", "M:")
                    pick("Window position", "menuPos", "Top Center", "Top Left", "Top Right")
                    bar("Refresh rate", "refresh", 100, 5000, 1000, " ms")
                    bar("Window opacity", "menuOpacity", 0, 100, 60, "%")
                    section("Screen recording")
                    sw("Record button", "recButton")
                    pick("Video quality", "recQuality", "720p", "1080p")
                    pick("Video FPS", "recFps", "30", "60", "120")
                    sw("Game sound", "recSound", true)
                    sw("Microphone", "recMic")
                    sw("Noise suppression", "noise", true)
                    sw("Clip mode", "clip")
                    pick("Clip length", "clipLength", "30 seconds", "60 seconds")
                }
                "Launcher" -> {
                    section("General")
                    pick("Language", "language", "English", "Arabic")
                    section("Downloads")
                    sw("Check libraries", "checkLibs", true)
                    sw("Check version list", "checkVersions", true)
                    bar("Download threads", "threads", 1, 64, 8, "")
                    section("Personalization")
                    sw("Animations", "animations", true)
                    bar("Animation speed", "animSpeed", 100, 2000, 600, " ms")
                    bar("Page opacity", "pageOpacity", 20, 100, 100, "%")
                    sw("Log output on launch", "showLog")
                    sw("Quit launcher on game start", "quit", true)
                }
                "Experimental" -> {
                    section("Experimental")
                    sw("Shader output", "shaderLog")
                    sw("Force big core", "bigCore")
                    bar("TouchController vibration", "vibration", 0, 2000, 100, " ms")
                }
                "MobileGlues" -> {
                    section("MobileGlues")
                    pick("ANGLE", "angle", "Always on", "Auto", "Off")
                    pick("Ignore GL errors", "glErrors", "Shader errors", "None", "All")
                    pick("OpenGL version", "glVersion", "4.0", "3.3", "4.6")
                    pick("Shader cache", "shaderCache", "256 MB", "128 MB", "512 MB")
                    sw("FSR 1 upscaling", "fsr")
                    sw("ANGLE depth clear fix", "depthFix")
                    sw("Compute shader", "compute")
                    sw("Timer query", "timer", true)
                    sw("Direct state access", "dsa")
                }
                "Theme" -> {
                    section("Theme")
                    pick("Glass style", "glass", "Dark", "Light", "Off")
                    bar("Glass opacity", "glassOpacity", 0, 100, 50, "%")
                    pick("Effects", "effects", "Petals", "Snow", "Off")
                    bar("Effect intensity", "intensity", 0, 300, 100, "%")
                }
            }
        }
        for (tab in listOf("✕ Close", "Video", "Control", "Game", "Launcher", "Experimental", "MobileGlues", "Theme")) {
            side.addView(text(tab).apply {
                setPadding(dp(12), dp(11), dp(8), dp(11))
                background = box("#D0111A33")
                setOnClickListener { if (tab == "✕ Close") page.visibility = View.GONE else show(tab) }
            }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(6) })
        }
        page.addView(ScrollView(a).apply { addView(side) }, LinearLayout.LayoutParams(dp(130), -1))
        page.addView(ScrollView(a).apply { addView(body) },
            LinearLayout.LayoutParams(0, -1, 1f).apply { marginStart = dp(8) })
        show("Video")
        parent.addView(page, FrameLayout.LayoutParams(-1, -1))
        menuItem.setOnClickListener { page.visibility = View.VISIBLE }
    }
}
