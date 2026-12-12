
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

    private var showEsp = true
    private var showWall = true
    private var showAim = true
    private var showFov = true
    private var fovRadius = 150f

    override fun onCreate() {
        super.onCreate()

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        overlay = object : View(this) {
            private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

            override fun onDraw(canvas: Canvas) {
                super.onDraw(canvas)

                val cx = width / 2f
                val cy = height / 2f

                if (showFov) {
                    paint.color = Color.CYAN
                    paint.style = Paint.Style.STROKE
                    paint.strokeWidth = 3f
                    canvas.drawCircle(cx, cy, fovRadius, paint)
                }

                val targets = listOf(
                    Pair(cx - 180f, cy - 120f),
                    Pair(cx + 170f, cy - 60f),
                    Pair(cx + 40f, cy + 180f)
                )

                targets.forEachIndexed { index, point ->
                    val (x, y) = point

                    if (showEsp) {
                        paint.color = Color.GREEN
                        paint.style = Paint.Style.STROKE
                        paint.strokeWidth = 4f
                        canvas.drawRect(
                            x - 35f, y - 65f,
                            x + 35f, y + 65f,
                            paint
                        )

                        paint.color = Color.WHITE
                        paint.textSize = 26f
                        canvas.drawText(
                            "TARGET ${index + 1}",
                            x - 55f, y - 78f, paint
                        )
                    }

                    if (showWall) {
                        paint.color = Color.MAGENTA
                        paint.style = Paint.Style.STROKE
                        paint.strokeWidth = 2f
                        canvas.drawRect(
                            x - 42f, y - 72f,
                            x + 42f, y + 72f,
                            paint
                        )
                    }

                    if (showAim) {
                        paint.color = Color.RED
                        paint.style = Paint.Style.FILL
                        canvas.drawCircle(x, y, 7f, paint)
                    }
                }

                if (showAim) {
                    paint.color = Color.YELLOW
                    paint.strokeWidth = 3f
                    canvas.drawLine(
                        cx, cy,
                        cx - 180f, cy - 120f,
                        paint
                    )
                }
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

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {
        showEsp = intent?.getBooleanExtra("esp", showEsp) ?: showEsp
        showWall = intent?.getBooleanExtra("wall", showWall) ?: showWall
        showAim = intent?.getBooleanExtra("aim", showAim) ?: showAim
        showFov = intent?.getBooleanExtra("fov", showFov) ?: showFov
        fovRadius = intent?.getFloatExtra("radius", fovRadius) ?: fovRadius

        overlay?.invalidate()
        return START_STICKY
    }

    override fun onDestroy() {
        overlay?.let { windowManager.removeView(it) }
        overlay = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
