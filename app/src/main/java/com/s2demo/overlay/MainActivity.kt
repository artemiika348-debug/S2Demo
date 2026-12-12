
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

    private var esp = true
    private var wall = true
    private var aim = true
    private var fov = true
    private var radius = 150

    private lateinit var status: TextView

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

        status = TextView(this).apply {
            text = "Overlay settings"
            textSize = 16f
            setTextColor(Color.WHITE)
        }
        layout.addView(status)

        fun updateOverlay() {
            if (Settings.canDrawOverlays(this)) {
                val intent = Intent(this, OverlayService::class.java).apply {
                    putExtra("esp", esp)
                    putExtra("wall", wall)
                    putExtra("aim", aim)
                    putExtra("fov", fov)
                    putExtra("radius", radius.toFloat())
                }
                startService(intent)
            }
        }

        fun addToggle(label: String, get: () -> Boolean, set: (Boolean) -> Unit) {
            val button = Button(this)
            fun refresh() {
                button.text = "$label: ${if (get()) "ON" else "OFF"}"
            }
            refresh()
            button.setOnClickListener {
                set(!get())
                refresh()
                updateOverlay()
            }
            layout.addView(button)
        }

        addToggle("ESP Demo", { esp }, { esp = it })
        addToggle("Wall Simulation", { wall }, { wall = it })
        addToggle("Aim Assist Demo", { aim }, { aim = it })
        addToggle("FOV Circle", { fov }, { fov = it })

        val radiusLabel = TextView(this).apply {
            text = "FOV Radius: $radius"
            textSize = 18f
            setTextColor(Color.WHITE)
        }
        layout.addView(radiusLabel)

        val slider = SeekBar(this).apply {
            max = 300
            progress = radius
        }
        slider.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    radius = progress
                    radiusLabel.text = "FOV Radius: $radius"
                    updateOverlay()
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            }
        )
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
                    updateOverlay()
                    status.text = "Demo overlay running"
                }
            }
        }
        layout.addView(start)

        setContentView(layout)
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized && Settings.canDrawOverlays(this)) {
            status.text = "Overlay permission granted"
        }
    }
}
