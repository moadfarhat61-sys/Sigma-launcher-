package com.sigma.launcher

import android.app.Activity
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import org.json.JSONObject
import java.net.URL

object VersionsPage {
    fun close(parent: FrameLayout) {
        parent.findViewWithTag<View>("versions")?.let { parent.removeView(it) }
    }

    fun open(a: Activity, parent: FrameLayout, spinner: Spinner) {
        close(parent)
        fun dp(v: Int) = (v * a.resources.displayMetrics.density).toInt()
        fun box(c: String) = GradientDrawable().apply {
            setColor(Color.parseColor(c))
            cornerRadius = dp(14).toFloat()
            setStroke(dp(1), Color.parseColor("#66F9A8D4"))
        }
        fun button(t: String) = TextView(a).apply {
            text = t
            textSize = 13f
            setTextColor(Color.WHITE)
            setPadding(dp(10), dp(10), dp(10), dp(10))
            background = box("#D0111A33")
        }
        val page = LinearLayout(a).apply {
            tag = "versions"
            background = box("#F50B1026")
            setPadding(dp(8), dp(8), dp(8), dp(8))
            isClickable = true
        }
        val left = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL }
        val tabs = LinearLayout(a)
        val list = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL }
        val search = EditText(a).apply {
            hint = "Search"
            setSingleLine()
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
        }
        var all = listOf<JSONObject>()
        var type = "release"

        fun fill() {
            list.removeAllViews()
            all.filter { it.getString("type") == type && it.getString("id").contains(search.text.toString()) }
                .take(100)
                .forEach { v ->
                    val id = v.getString("id")
                    val date = v.getString("releaseTime").take(19).replace("T", " ")
                    list.addView(button("🟩  $id\n$date").apply {
                        setOnClickListener {
                            val old = spinner.adapter
                            val ids = mutableListOf(id)
                            if (old != null) for (i in 0 until old.count) {
                                val x = old.getItem(i).toString()
                                if (x != id) ids.add(x)
                            }
                            spinner.adapter = ArrayAdapter(a, android.R.layout.simple_spinner_dropdown_item, ids)
                            close(parent)
                        }
                    }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(6) })
                }
        }

        listOf("RELEASE" to "release", "SNAPSHOT" to "snapshot", "BETA" to "old_beta", "ALPHA" to "old_alpha")
            .forEach { (name, id) ->
                tabs.addView(button(name).apply { setOnClickListener { type = id; fill() } },
                    LinearLayout.LayoutParams(0, -2, 1f))
            }
        left.addView(tabs)
        left.addView(ScrollView(a).apply { addView(list) }, LinearLayout.LayoutParams(-1, 0, 1f))

        val right = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL }
        right.addView(search)
        right.addView(View(a), LinearLayout.LayoutParams(-1, 0, 1f))
        right.addView(button("Return").apply { setOnClickListener { close(parent) } },
            LinearLayout.LayoutParams(-1, -2))

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, x: Int, y: Int, z: Int) {}
            override fun onTextChanged(s: CharSequence?, x: Int, y: Int, z: Int) {}
            override fun afterTextChanged(s: Editable?) = fill()
        })
        page.addView(left, LinearLayout.LayoutParams(0, -1, 1f))
        page.addView(right, LinearLayout.LayoutParams(dp(150), -1).apply { marginStart = dp(8) })
        parent.addView(page, parent.childCount - 1, FrameLayout.LayoutParams(-1, -1))

        Thread {
            try {
                val json = URL("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json").readText()
                val array = JSONObject(json).getJSONArray("versions")
                val result = (0 until array.length()).map { array.getJSONObject(it) }
                a.runOnUiThread { all = result; fill() }
            } catch (e: Exception) {
                a.runOnUiThread { Toast.makeText(a, "No internet", Toast.LENGTH_SHORT).show() }
            }
        }.start()
    }
}
