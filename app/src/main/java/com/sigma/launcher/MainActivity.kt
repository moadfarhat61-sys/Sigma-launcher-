package com.sigma.launcher

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import org.json.JSONObject
import java.net.URL

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER
        layout.setPadding(60, 60, 60, 60)

        val title = TextView(this)
        title.text = "Sigma Launcher"
        title.textSize = 32f
        title.gravity = Gravity.CENTER
        val versions = Spinner(this)
        val play = Button(this)
        play.text = "جاري التحميل..."
        play.isEnabled = false

        layout.addView(title)
        layout.addView(versions)
        layout.addView(play)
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
                    play.text = "العب"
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
