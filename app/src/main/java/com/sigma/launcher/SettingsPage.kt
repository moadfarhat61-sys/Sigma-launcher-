package com.sigma.launcher

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*

object SettingsPage {
    fun attach(activity: Activity, parent: FrameLayout, menuItem: View) {
        val page = create(activity)
        page.visibility = View.GONE
        parent.addView(page, FrameLayout.LayoutParams(-1, -1))
        menuItem.setOnClickListener { page.visibility = View.VISIBLE }
    }

    private fun create(c: Activity): LinearLayout {
        val prefs = c.getSharedPreferences("settings", Context.MODE_PRIVATE)
        fun dp(v: Int) = (v * c.resources.displayMetrics.density).toInt()
        fun box(color: String, stroke: String) = GradientDrawable().apply {
            setColor(Color.parseColor(color))
            cornerRadius = dp(14).toFloat()
            setStroke(dp(1), Color.parseColor(stroke))
        }
        fun text(t: String, size: Float = 14f, color: String = "#FFFFFF") = TextView(c).apply {
            this.text = t
            textSize = size
            setTextColor(Color.parseColor(color))
        }

        val page = LinearLayout(c).apply {
            setBackgroundColor(Color.parseColor("#F50D0B16"))
            setPadding(dp(8), dp(8), dp(8), dp(8))
            isClickable = true
        }
        val side = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        val body = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        val scroll = ScrollView(c).apply { addView(body) }
        var card = body

        fun section(title: String) {
            card = LinearLayout(c).apply {
                orientation = LinearLayout.VERTICAL
                background = box("#17132B", "#7C3AED")
                setPadding(dp(14), dp(10), dp(14), dp(12))
            }
            card.addView(text(title, 13f, "#22D3EE"))
            body.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
        }

        fun title(name: String, desc: String) {
            card.addView(text(name, 15f).apply { setPadding(0, dp(12), 0, 0) })
            if (desc.isNotEmpty()) card.addView(text(desc, 11f, "#A5A0C0"))
        }

        fun toggle(name: String, desc: String, key: String, def: Boolean) {
            title(name, desc)
            card.addView(Switch(c).apply {
                isChecked = prefs.getBoolean(key, def)
                setOnCheckedChangeListener { _, on -> prefs.edit().putBoolean(key, on).apply() }
            }, LinearLayout.LayoutParams(-2, -2))
        }

        fun slider(name: String, desc: String, key: String, low: Int, high: Int, def: Int, unit: String) {
            title(name, desc)
            val now = prefs.getInt(key, def)
            val value = text("$now$unit", 12f, "#C4B5FD")
            val bar = SeekBar(c).apply {
                min = low
                max = high
                progress = now
            }
            bar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, user: Boolean) {
                    value.text = "$p$unit"
                    prefs.edit().putInt(key, p).apply()
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
            card.addView(value)
            card.addView(bar)
        }

        fun choice(name: String, key: String, options: List<String>) {
            title(name, "")
            val s = Spinner(c)
            s.adapter = ArrayAdapter(c, android.R.layout.simple_spinner_dropdown_item, options)
            s.setSelection(options.indexOf(prefs.getString(key, options[0])).coerceAtLeast(0))
            s.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(p: AdapterView<*>?, v: View?, i: Int, id: Long) {
                    prefs.edit().putString(key, options[i]).apply()
                }
                override fun onNothingSelected(p: AdapterView<*>?) {}
            }
            card.addView(s)
        }

        fun input(name: String, desc: String, key: String, def: String) {
            title(name, desc)
            val e = EditText(c)
            e.setText(prefs.getString(key, def))
            e.setSingleLine()
            e.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, d: Int) {}
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, d: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    prefs.edit().putString(key, s.toString()).apply()
                }
            })
            card.addView(e)
        }

        fun show(tab: String) {
            body.removeAllViews()
            scroll.scrollTo(0, 0)
            when (tab) {
                "Video" -> {
                    section("Video")
                    choice("Renderer", "renderer", listOf("Holy GL4ES", "Zink", "Freedreno", "MobileGlues"))
                    slider("Resolution", "", "resolution", 25, 100, 100, "%")
                    toggle("Fullscreen", "", "fullscreen", true)
                }
                "Control" -> {
                    section("Controls")
                    slider("Mouse sensitivity", "", "sensitivity", 25, 300, 100, "%")
                    slider("Button opacity", "", "opacity", 10, 100, 70, "%")
                    slider("Button size", "", "buttonSize", 50, 200, 100, "%")
                    toggle("Gyroscope", "", "gyro", false)
                }
                "Game" -> {
                    val info = ActivityManager.MemoryInfo()
                    (c.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(info)
                    val total = (info.totalMem / 1048576).toInt()
                    section("Java tweaks")
                    choice("Java runtime", "java", listOf("Auto", "Java 8", "Java 17", "Java 21"))
                    input("JVM arguments", "Change only if you know what you are doing", "jvmArgs", "")
                    slider("Memory allocation", "Free: ${info.availMem / 1048576} MB of $total MB",
                        "ram", 512, total, 2048, " MB")
                    toggle("Sandbox security manager", "Used when running .jar files", "sandbox", true)
                    section("Game menu")
                    toggle("Memory info", "Show live memory use", "memInfo", false)
                    toggle("Show FPS", "", "fps", true)
                    input("Memory prefix text", "", "memPrefix", "M:")
                    choice("Window position", "menuPos", listOf("Top Center", "Top Left", "Top Right"))
                    slider("Info refresh rate", "", "refresh", 100, 5000, 1000, " ms")
                    slider("Window opacity", "", "menuOpacity", 0, 100, 60, "%")
                    section("Screen recording")
                    toggle("Record button", "Small button in game", "recButton", false)
                    choice("Video quality", "recQuality", listOf("720p", "1080p", "1440p"))
                    choice("Video FPS", "recFps", listOf("30", "60", "120"))
                    toggle("Game sound", "Needs Android 10+", "recSound", true)
                    toggle("Microphone", "", "recMic", false)
                    toggle("Noise suppression", "", "noise", true)
                    choice("Bitrate", "bitrate", listOf("Low", "Medium", "High"))
                    toggle("Clip mode", "Keep the last seconds", "clip", false)
                    choice("Clip length", "clipLength", listOf("30 seconds", "60 seconds", "15 seconds"))
                }
                "Launcher" -> {
                    section("General")
                    choice("Language", "language", listOf("English", "Arabic"))
                    section("Downloads")
                    toggle("Check libraries", "Verify files after download", "checkLibs", true)
                    toggle("Check version list", "", "checkVersions", true)
                    toggle("Cache resource images", "", "cacheImages", false)
                    toggle("Resource name prefix", "", "namePrefix", true)
                    choice("Download source", "source", listOf("Default"))
                    slider("Download threads", "", "threads", 1, 64, 8, "")
                    section("Personalization")
                    toggle("Animations", "", "animations", true)
                    slider("Animation speed", "", "animSpeed", 100, 2000, 600, " ms")
                    slider("Page opacity", "", "pageOpacity", 20, 100, 100, "%")
                    section("Launcher")
                    toggle("Log output on launch", "", "showLog", false)
                    toggle("Quit launcher on game start", "", "quit", true)
                    toggle("Pre-release updates", "", "preRelease", false)
                    card.addView(Button(c).apply {
                        text = "Clear cache"
                        setOnClickListener {
                            c.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
                            Toast.makeText(c, "Cache cleared", Toast.LENGTH_SHORT).show()
                        }
                    })
                }
                "Experimental" -> {
                    section("Renderer")
                    toggle("Shader output", "Log converted shaders", "shaderLog", false)
                    toggle("Force big core", "Run rendering on the fastest core", "bigCore", false)
                    section("External support")
                    slider("TouchController vibration", "", "vibration", 0, 2000, 100, " ms")
                }
                "MobileGlues" -> {
                    section("Used only with the MobileGlues renderer")
                    choice("ANGLE", "angle", listOf("Always on", "Auto", "Off"))
                    choice("Ignore GL errors", "glErrors", listOf("Shader/program errors", "None", "All"))
                    choice("OpenGL version", "glVersion", listOf("4.0", "3.3", "4.6"))
                    choice("Shader cache", "shaderCache", listOf("256 MB", "128 MB", "512 MB"))
                    toggle("FSR 1 upscaling", "", "fsr", false)
                    toggle("ANGLE depth clear fix", "", "depthFix", false)
                    toggle("Compute shader", "", "compute", false)
                    toggle("Timer query", "", "timer", true)
                    toggle("Direct state access", "", "dsa", false)
                }
                "Theme" -> {
                    section("Theme")
                    choice("Glass style", "glass", listOf("Dark", "Light", "Off"))
                    slider("Glass opacity", "", "glassOpacity", 0, 100, 50, "%")
                    choice("Launcher theme", "theme", listOf("Sigma Purple", "Black"))
                    choice("Effects", "effects", listOf("Off", "Snow", "Embers"))
                    slider("Effect intensity", "", "intensity", 0, 300, 100, "%")
                    toggle("Effects over buttons", "", "effectsTop", false)
                    toggle("Light rain on title", "", "lightRain", true)
                }
            }
        }

        fun sideButton(name: String, click: () -> Unit) {
            side.addView(text(name, 14f).apply {
                setPadding(dp(12), dp(11), dp(8), dp(11))
                background = box("#17132B", "#2A2350")
                setOnClickListener { click() }
            }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(6) })
        }
        sideButton("✕  Close") { page.visibility = View.GONE }
        for (tab in listOf("Video", "Control", "Game", "Launcher", "Experimental", "MobileGlues", "Theme")) {
            sideButton(tab) { show(tab) }
        }

        page.addView(ScrollView(c).apply { addView(side) }, LinearLayout.LayoutParams(dp(140), -1))
        page.addView(scroll, LinearLayout.LayoutParams(0, -1, 1f).apply { marginStart = dp(8) })
        show("Video")
        return page
    }
}
