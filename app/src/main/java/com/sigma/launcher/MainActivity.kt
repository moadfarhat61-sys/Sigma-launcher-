package com.sigma.launcher

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this)
        layout.gravity = Gravity.CENTER
        val play = Button(this)
        play.text = "العب"
        layout.addView(play)
        setContentView(layout)
    }
}
