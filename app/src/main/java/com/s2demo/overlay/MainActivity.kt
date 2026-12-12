
package com.s2demo.overlay

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.net.Uri
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.SeekBar

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
            setBackgroundColor(Color.rgb(20, 20, 25))
        }

        val title = TextView(this).apply {
            text = "S2 DEMO OVERLAY"
            textSize = 25f
            setTextColor(Color.GREEN)
        }

        layout.addView(title)

        fun addToggle(label: String) {
            val button = Button(this).apply {
                text = "$label: OFF"
                setOnClickListener {
                    text = if (text.toString().endsWith("OFF")) {
                        "$label: ON"
                    } else {
                        "$label: OFF"
                    }
                }
            }
            layout.addView(button)
        }

        addToggle("ESP Demo")
        addToggle("Wall Simulation")
        addToggle("Aim Assist Demo")
        addToggle("FOV Circle")

        val radius = TextView(this).apply {
            text = "FOV Radius"
            textSize = 18f
            setTextColor(Color.WHITE)
        }

        layout.addView(radius)

        val slider = SeekBar(this).apply {
            max = 300
            progress = 120
        }

        layout.addView(slider)

        val start = Button(this).apply {
            text = "ЗАПУСТИТЬ OVERLAY"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(
                        Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:$packageName")
                        )
                    )
                } else {
                    startService(
                        Intent(this@MainActivity, OverlayService::class.java)
                    )
                }
            }
        }

        layout.addView(start)
        setContentView(layout)
    }
}
