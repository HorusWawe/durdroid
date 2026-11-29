package dev.durdroid.trojanhorse

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.ViewConfiguration
import kotlin.random.Random

class MainActivity : Activity() {
    private lateinit var effectView: GlitchView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        effectView = GlitchView()
        setContentView(effectView)
        enterImmersiveMode()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) enterImmersiveMode()
    }

    private fun enterImmersiveMode() {
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            )
    }

    // Back, Home and the system's emergency navigation remain available.
    override fun onBackPressed() {
        super.onBackPressed()
    }

    private inner class GlitchView : View(this@MainActivity) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val random = Random.Default
        private var taps = 0
        private var phase = 0f
        private var lastTap = 0L
        private val density = resources.displayMetrics.density
        private val slop = ViewConfiguration.get(this@MainActivity).scaledTouchSlop

        init {
            isFocusable = true
            isClickable = true
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val w = width.toFloat()
            val h = height.toFloat()
            canvas.drawColor(Color.rgb(5, 7, 12))

            // Subtle scanlines and animated color bands create a simulated display fault.
            paint.color = Color.argb(35, 40, 220, 180)
            paint.strokeWidth = density
            var y = 0f
            while (y < h) {
                canvas.drawLine(0f, y, w, y, paint)
                y += 5f * density
            }

            val bandCount = (3 + taps.coerceAtMost(9))
            repeat(bandCount) { index ->
                val bandY = ((index * 97f + phase * (index + 1) * 13f) % h)
                val bandHeight = (2 + random.nextInt(14)) * density
                paint.color = when (index % 3) {
                    0 -> Color.argb(45, 255, 30, 70)
                    1 -> Color.argb(40, 0, 220, 255)
                    else -> Color.argb(35, 200, 80, 255)
                }
                canvas.drawRect(0f, bandY, w, bandY + bandHeight, paint)
            }

            val title = "SYSTEM FAILURE"
            paint.color = Color.rgb(255, 65, 85)
            paint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            paint.textSize = 25f * density
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText(title, w / 2f, h * 0.36f, paint)

            paint.color = Color.WHITE
            paint.textSize = 13f * density
            canvas.drawText("DISPLAY RESPONSE ERROR", w / 2f, h * 0.36f + 32f * density, paint)
            canvas.drawText("Touch input detected: $taps", w / 2f, h * 0.48f, paint)

            paint.color = Color.rgb(150, 165, 180)
            paint.textSize = 11f * density
            canvas.drawText("SIMULATION ONLY  •  TAP TO TRIGGER GLITCH", w / 2f, h * 0.57f, paint)

            // Small randomized visual artifacts; no system settings or data are changed.
            repeat((2 + taps.coerceAtMost(12))) {
                val x = random.nextFloat() * w
                val artifactY = random.nextFloat() * h
                val artifactW = (8 + random.nextInt(70)) * density
                paint.color = Color.argb(80, random.nextInt(80, 256), random.nextInt(80, 256), 255)
                canvas.drawRect(x, artifactY, (x + artifactW).coerceAtMost(w), artifactY + 2f * density, paint)
            }
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> return true
                MotionEvent.ACTION_UP -> {
                    val now = System.currentTimeMillis()
                    if (now - lastTap > 80L) {
                        taps = (taps + 1).coerceAtMost(999)
                        phase += 1f
                        lastTap = now
                        invalidate()
                    }
                    performClick()
                    return true
                }
            }
            return true
        }

        override fun performClick(): Boolean {
            super.performClick()
            return true
        }
    }
}
