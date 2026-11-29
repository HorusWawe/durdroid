package dev.durdroid.trojanhorse

import android.app.Activity
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import kotlin.random.Random

class MainActivity : Activity() {
    private lateinit var demo: DemoView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        demo = DemoView()
        setContentView(demo)
        enterImmersiveMode()
    }
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) enterImmersiveMode()
    }
    @Suppress("DEPRECATION")
    private fun enterImmersiveMode() {
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
    }

    private inner class DemoView : View(this@MainActivity) {
        private val p = Paint(Paint.ANTI_ALIAS_FLAG)
        private val rng = Random.Default
        private val d = resources.displayMetrics.density
        private var taps = 0
        private var frame = 0
        private var mode = 0
        private var pulse = 0f
        init { isClickable = true; isFocusable = true }

        override fun onDraw(c: Canvas) {
            super.onDraw(c)
            val w = width.toFloat()
            val h = height.toFloat()
            frame++
            pulse += 0.08f
            c.drawColor(Color.rgb(4, 7, 13))
            when (mode) {
                0 -> scanlines(c, w, h)
                1 -> colorShift(c, w, h)
                else -> terminal(c, w, h)
            }
            header(c, w, h)
            status(c, w, h)
            controls(c, w, h)
            postInvalidateDelayed(90L)
        }

        private fun scanlines(c: Canvas, w: Float, h: Float) {
            p.strokeWidth = d
            p.color = Color.argb(24, 50, 230, 190)
            var y = 0f
            while (y < h) { c.drawLine(0f, y, w, y, p); y += 5f * d }
            repeat(7 + taps.coerceAtMost(15)) { i ->
                val by = ((i * 113f + frame * (i % 3 + 1) * 2.2f) % h)
                p.color = when (i % 3) {
                    0 -> Color.argb(65, 255, 35, 75)
                    1 -> Color.argb(55, 0, 220, 255)
                    else -> Color.argb(48, 180, 65, 255)
                }
                val bh = (2 + rng.nextInt(16)) * d
                c.drawRect(0f, by, w, by + bh, p)
            }
        }

        private fun colorShift(c: Canvas, w: Float, h: Float) {
            val stripe = w / 8f
            val colors = intArrayOf(
                Color.rgb(255,30,70), Color.rgb(255,150,20), Color.rgb(240,230,30),
                Color.rgb(30,220,110), Color.rgb(20,190,255), Color.rgb(65,70,255),
                Color.rgb(180,55,230), Color.WHITE
            )
            for (i in colors.indices) {
                p.color = colors[i]; p.alpha = 35
                val offset = kotlin.math.sin(pulse + i).toFloat() * 12f * d
                c.drawRect(i * stripe + offset, h * 0.2f, (i + 1) * stripe, h * 0.8f, p)
            }
            p.alpha = 255
            repeat(18) {
                p.color = Color.argb(45, 255, 255, 255)
                val y = rng.nextFloat() * h
                c.drawRect(0f, y, w, y + rng.nextInt(1, 5) * d, p)
            }
        }

        private fun terminal(c: Canvas, w: Float, h: Float) {
            p.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            p.textSize = 12f * d
            val lines = arrayOf(
                "> initializing display diagnostic...",
                "> input channel: unstable",
                "> framebuffer checksum: mismatch",
                "> recovery status: SIMULATED",
                "> no device data was modified"
            )
            lines.forEachIndexed { i, line ->
                p.color = if (i == 2) Color.rgb(255,85,100) else Color.rgb(70,230,170)
                c.drawText(line, 18f * d, h * 0.30f + i * 25f * d, p)
            }
            p.color = Color.argb(80, 60, 255, 170)
            c.drawRect(14f*d, h*0.22f, w-14f*d, h*0.22f+1f*d, p)
        }

        private fun header(c: Canvas, w: Float, h: Float) {
            p.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            p.textAlign = Paint.Align.CENTER
            p.textSize = 10f*d
            p.color = Color.rgb(110,135,155)
            c.drawText("DURDROID / DISPLAY DIAGNOSTIC", w/2f, 35f*d, p)
            p.textSize = 25f*d
            p.color = Color.rgb(255,65,85)
            c.drawText(if (mode == 2) "FAULT CONSOLE" else "SYSTEM FAILURE", w/2f, h*0.16f, p)
            p.textSize = 11f*d
            p.color = Color.WHITE
            c.drawText("VISUAL SIMULATION / MODE " + (mode + 1), w/2f, h*0.16f+23f*d, p)
        }

        private fun status(c: Canvas, w: Float, h: Float) {
            p.textAlign = Paint.Align.CENTER
            p.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            p.textSize = 13f*d
            p.color = Color.WHITE
            c.drawText("TOUCH EVENTS: " + taps, w/2f, h*0.88f, p)
            p.textSize = 10f*d
            p.color = Color.rgb(130,150,165)
            c.drawText("Tap screen to inject a visual glitch", w/2f, h*0.88f+20f*d, p)
        }

        private fun controls(c: Canvas, w: Float, h: Float) {
            val top = h - 66f*d
            val gap = 8f*d
            val bw = (w - 4f*gap - 32f*d) / 3f
            val labels = arrayOf("MODE", "RESET", "EXIT")
            for (i in 0..2) {
                val left = 16f*d + i*(bw+gap)
                p.color = if (i == 2) Color.rgb(115,25,42) else Color.rgb(20,35,48)
                c.drawRoundRect(left,top,left+bw,top+44f*d,8f*d,8f*d,p)
                p.style = Paint.Style.STROKE; p.strokeWidth = d
                p.color = if (i == 2) Color.rgb(255,85,105) else Color.rgb(50,190,175)
                c.drawRoundRect(left,top,left+bw,top+44f*d,8f*d,8f*d,p)
                p.style = Paint.Style.FILL
                p.textAlign = Paint.Align.CENTER
                p.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                p.textSize = 11f*d; p.color = Color.WHITE
                c.drawText(labels[i],left+bw/2f,top+27f*d,p)
            }
        }

        override fun onTouchEvent(e: MotionEvent): Boolean {
            if (e.actionMasked != MotionEvent.ACTION_UP) return true
            val w = width.toFloat(); val h = height.toFloat()
            val top = h - 66f*d; val gap = 8f*d
            val bw = (w - 4f*gap - 32f*d) / 3f
            if (e.y in top..(top+44f*d)) {
                when {
                    e.x < 16f*d+bw -> mode = (mode+1)%3
                    e.x < 24f*d+2f*bw+gap -> { taps=0; frame=0 }
                    else -> { finish(); return true }
                }
            } else {
                taps = (taps+1).coerceAtMost(999)
                pulse += 1f
            }
            performClick()
            invalidate()
            return true
        }
        override fun performClick(): Boolean { super.performClick(); return true }
    }
}
