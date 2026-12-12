
package com.s2demo.overlay

import android.app.Service
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.View
import android.view.WindowManager

class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var overlay: View? = null

    override fun onCreate() {
        super.onCreate()

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        overlay = object : View(this) {
            private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

            override fun onDraw(canvas: Canvas) {
                super.onDraw(canvas)

                val cx = width / 2f
                val cy = height / 2f

                // FOV circle
                paint.color = Color.CYAN
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 3f
                canvas.drawCircle(cx, cy, 150f, paint)

                // Virtual targets
                val targets = listOf(
                    Pair(cx - 180f, cy - 120f),
                    Pair(cx + 170f, cy - 60f),
                    Pair(cx + 40f, cy + 180f)
                )

                targets.forEachIndexed { index, point ->
                    val (x, y) = point

                    // ESP box
                    paint.color = Color.GREEN
                    paint.style = Paint.Style.STROKE
                    paint.strokeWidth = 4f

                    canvas.drawRect(
                        x - 35f, y - 65f,
                        x + 35f, y + 65f,
                        paint
                    )

                    // Target marker
                    paint.color = Color.RED
                    paint.style = Paint.Style.FILL
                    canvas.drawCircle(x, y, 7f, paint)

                    // Label
                    paint.color = Color.WHITE
                    paint.textSize = 26f
                    canvas.drawText("TARGET ${index + 1}", x - 55f, y - 78f, paint)
                }

                // Demo aim line
                paint.color = Color.YELLOW
                paint.strokeWidth = 3f
                canvas.drawLine(cx, cy, cx - 180f, cy - 120f, paint)
            }
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
        }

        windowManager.addView(overlay, params)
    }

    override fun onDestroy() {
        overlay?.let { windowManager.removeView(it) }
        overlay = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
