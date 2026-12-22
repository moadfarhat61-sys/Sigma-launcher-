package com.sigma.launcher

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import org.json.JSONObject
import java.net.URL

class MainActivity : Activity() {
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun round(vararg colors: Int) = GradientDrawable(
        GradientDrawable.Orientation.LEFT_RIGHT, colors
    ).apply { cornerRadius = dp(16).toFloat() }

    private fun label(t: String, size: Float, color: String) = TextView(this).apply {
        text = t
        textSize = size
        setTextColor(Color.parseColor(color))
        gravity = Gravity.CENTER
    }

    private fun LinearLayout.put(v: View, h: Int = -2, top: Int = 0) {
        addView(v, LinearLayout.LayoutParams(-1, h).apply { topMargin = dp(top) })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val card = Color.parseColor("#1C2230")

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(32), dp(32), dp(32), dp(32))
            setBackgroundColor(Color.parseColor("#0E1117"))
        }

        val logo = label("Σ", 56f, "#FFFFFF").apply {
            background = round(Color.parseColor("#7C3AED"), Color.parseColor("#2563EB"))
        }
        layout.addView(logo, LinearLayout.LayoutParams(dp(96), dp(96)))

        val title = label("Sigma Launcher", 30f, "#FFFFFF")
        title.typeface = Typeface.DEFAULT_BOLD
        layout.put(title, top = 16)
        layout.put(label("Minecraft Java", 14f, "#8B93A7"), top = 4)
        layout.put(label("اختار الإصدار ▾", 14f, "#8B93A7"), top = 40)

        val versions = Spinner(this).apply {
            background = round(card, card)
            setPopupBackgroundDrawable(round(card, card))
            setPadding(dp(16), 0, dp(16), 0)
        }
        layout.put(versions, dp(56), 8)

        val play = Button(this).apply {
            text = "جاري التحميل..."
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            background = round(Color.parseColor("#16A34A"), Color.parseColor("#22C55E"))
            stateListAnimator = null
            isEnabled = false
        }
        layout.put(play, dp(64), 16)
        setContentView(layout)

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
                    play.text = "▶  العب"
                    play.isEnabled = true
                    play.setOnClickListener {
                        Toast.makeText(this, "اخترت ${versions.selectedItem}", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread { play.text = "ما فيش نت" }
            }
        }.start()
    }
}
