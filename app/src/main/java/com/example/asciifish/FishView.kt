package com.example.asciifish

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.MotionEvent
import android.view.View
import android.view.animation.AnimationUtils
import kotlin.math.abs
import kotlin.random.Random

class FishView(context: Context) : View(context) {
    private data class Fish(var x: Float, var y: Float, var vx: Float, var vy: Float, var flip: Boolean = false, var scaredUntil: Long = 0)
    private val prefs = context.getSharedPreferences("fish_settings", Context.MODE_PRIVATE)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = android.graphics.Typeface.MONOSPACE }
    private val fish = mutableListOf<Fish>()
    private val chars = ">(((o>"
    private var lastTime = 0L
    private var hueOffset = 0f
    private val density = resources.displayMetrics.density

    init {
        isClickable = true
        postInvalidateOnAnimation()
    }

    private fun refreshFish() {
        val target = if (prefs.getInt("mode", 2) == 0) 1 else prefs.getInt("count", 5).coerceIn(1, 20)
        while (fish.size < target) {
            fish.add(Fish(
                Random.nextFloat() * (width.coerceAtLeast(1)),
                Random.nextFloat() * (height.coerceAtLeast(1)),
                (Random.nextFloat() * 2f + 0.6f) * if (Random.nextBoolean()) 1 else -1,
                (Random.nextFloat() - 0.5f) * 0.45f
            ))
        }
        while (fish.size > target) fish.removeAt(fish.lastIndex)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        refreshFish()
        val now = System.currentTimeMillis()
        val dt = if (lastTime == 0L) 0.016f else ((now - lastTime) / 1000f).coerceIn(0f, 0.05f)
        lastTime = now
        hueOffset = (hueOffset + dt * 32f) % 360f

        val textSize = prefs.getInt("size", 28).coerceIn(16, 52) * density
        val speedScale = prefs.getInt("speed", 35).coerceIn(10, 100) / 35f
        paint.textSize = textSize
        paint.strokeWidth = 1f
        val charWidth = paint.measureText("M")
        val fishWidth = charWidth * chars.length

        fish.forEachIndexed { index, f ->
            val frightened = now < f.scaredUntil
            f.x += f.vx * speedScale * (if (frightened) 3.2f else 1f) * 60f * dt * density
            f.y += f.vy * 60f * dt * density
            if (f.x < 0 || f.x + fishWidth > width) {
                f.vx = -f.vx
                f.flip = !f.flip
                f.x = f.x.coerceIn(0f, (width - fishWidth).coerceAtLeast(0f))
            }
            if (f.y < 0 || f.y > height - textSize) f.vy = -f.vy

            val text = if (f.flip) ">" + chars.drop(1).reversed() else chars
            val baseX = f.x
            val baseline = f.y + textSize
            val gradient = prefs.getBoolean("gradient", false)
            for (i in text.indices) {
                paint.color = if (!gradient) Color.WHITE else {
                    val hsv = floatArrayOf((hueOffset + i * (260f / text.length) + index * 23f) % 360f, 0.78f, 1f)
                    Color.HSVToColor(hsv)
                }
                canvas.drawText(text[i].toString(), baseX + i * charWidth, baseline, paint)
            }
        }
        postInvalidateOnAnimation()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val now = System.currentTimeMillis()
            val nearest = fish.minByOrNull { abs(it.x - event.x) + abs(it.y - event.y) }
            nearest?.let {
                it.scaredUntil = now + 650
                it.vx = if (it.x < event.x) -abs(it.vx) else abs(it.vx)
                it.vy = if (it.y < event.y) -1.5f else 1.5f
            }
            return true
        }
        return true
    }
}
