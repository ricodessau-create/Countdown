package de.ricodessau.countdown

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.View
import java.time.Duration
import java.time.ZonedDateTime
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

@SuppressLint("ViewConstructor")
class CountdownView(context: Context, private val offset: Duration) : View(context) {

    private class Spark(var x: Float, var y: Float, var vx: Float, var vy: Float, val color: Int) {
        var life = 1f
    }

    private val density = resources.displayMetrics.density
    private val gold = context.getColor(R.color.gold)
    private val ink = context.getColor(R.color.ink)
    private val muted = Color.parseColor("#B9BDD6")
    private val sparkColors = intArrayOf(
        gold, Color.parseColor("#FF5D73"), Color.parseColor("#5CE1E6"),
        Color.parseColor("#A78BFA"), Color.parseColor("#7EE787"), Color.WHITE,
    )

    private val bold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)
        fontFeatureSettings = "tnum"
    }
    private val plain = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }
    private val dot = Paint(Paint.ANTI_ALIAS_FLAG)

    private val stars = List(90) {
        Triple(Random.nextFloat(), Random.nextFloat(), Random.nextFloat() * 0.8f + 0.3f)
    }
    private val sparks = ArrayList<Spark>()
    private var lastFrame = 0L
    private var nextRocket = 0L

    override fun onDraw(canvas: Canvas) {
        val state = NewYear.at(ZonedDateTime.now().plus(offset))
        drawSky(canvas, state.isParty)
        when {
            state.isNewYearsDay -> drawGreeting(canvas, state)
            state.secondsLeft <= 10 -> drawFinal(canvas, state)
            else -> drawCountdown(canvas, state)
        }
        describe(state)
        postInvalidateOnAnimation()
    }

    private fun drawSky(canvas: Canvas, party: Boolean) {
        val now = System.nanoTime() / 1_000_000
        val dt = if (lastFrame == 0L) 0f else min((now - lastFrame) / 1000f, 0.05f)
        lastFrame = now

        dot.color = Color.parseColor("#8F96C4")
        for ((x, y, r) in stars) canvas.drawCircle(x * width, y * height, r * density, dot)

        if (party && now > nextRocket && ValueAnimator.areAnimatorsEnabled()) {
            explode(width * Random.nextDouble(0.1, 0.9).toFloat(), height * Random.nextDouble(0.08, 0.6).toFloat())
            nextRocket = now + Random.nextLong(300, 800)
        }

        val drag = 1f - 0.9f * dt
        for (s in sparks) {
            s.vy += 90 * density * dt
            s.vx *= drag
            s.vy *= drag
            s.x += s.vx * dt
            s.y += s.vy * dt
            s.life -= 0.6f * dt
            dot.color = s.color
            dot.alpha = (s.life.coerceIn(0f, 1f) * 255).toInt()
            canvas.drawCircle(s.x, s.y, 1.8f * density, dot)
        }
        sparks.removeAll { it.life <= 0f }
    }

    private fun explode(x: Float, y: Float) {
        if (sparks.size > 1500) return
        val color = sparkColors.random()
        repeat(70) {
            val angle = Random.nextFloat() * 6.2832f
            val speed = (40 + Random.nextFloat() * 210) * density
            sparks += Spark(x, y, cos(angle) * speed, sin(angle) * speed, color)
        }
    }

    private fun drawCountdown(canvas: Canvas, state: NewYear) {
        val unit = min(width / 4f, height / 2.4f)
        plain.color = ink
        plain.textSize = fit(plain, "Countdown bis ${state.nextYear}", unit * 0.3f, width * 0.85f)
        canvas.drawText("Countdown bis ${state.nextYear}", width / 2f, height / 2f - unit * 0.8f, plain)
        drawUnits(canvas, state.secondsLeft, height / 2f + unit * 0.2f, unit * 0.62f, gold)
    }

    private fun drawFinal(canvas: Canvas, state: NewYear) {
        bold.color = gold
        bold.textSize = min(width, height) * 0.7f
        val y = height / 2f - (bold.ascent() + bold.descent()) / 2
        canvas.drawText(state.secondsLeft.toString(), width / 2f, y, bold)
    }

    private fun drawGreeting(canvas: Canvas, state: NewYear) {
        val base = min(width / 4f, height / 4.2f)
        bold.color = gold
        bold.textSize = fit(bold, "Frohes neues", base * 0.9f, width * 0.88f)
        val line = bold.textSize * 1.1f
        canvas.drawText("Frohes neues", width / 2f, height / 2f - line * 0.9f, bold)
        canvas.drawText("Jahr ${state.currentYear}!", width / 2f, height / 2f + line * 0.1f, bold)
        plain.color = ink
        plain.textSize = base * 0.2f
        canvas.drawText("Bis ${state.nextYear} sind es noch", width / 2f, height / 2f + line * 0.75f, plain)
        drawUnits(canvas, state.secondsLeft, height / 2f + line * 0.75f + base * 0.6f, base * 0.38f, ink)
    }

    private fun drawUnits(canvas: Canvas, seconds: Long, baseline: Float, size: Float, color: Int) {
        val days = seconds / 86400
        val values = listOf(
            days.toString() to if (days == 1L) "Tag" else "Tage",
            two(seconds / 3600 % 24) to "Stunden",
            two(seconds / 60 % 60) to "Minuten",
            two(seconds % 60) to "Sekunden",
        )
        // Auf breiten Bildschirmen nicht zu weit auseinanderziehen.
        val column = min(width / 4.3f, size * 2.6f)
        bold.color = color
        bold.textSize = fit(bold, "000", size, column * 0.9f)
        val numberSize = bold.textSize
        plain.color = muted
        plain.textSize = fit(plain, "Sekunden", maxOf(numberSize * 0.3f, 13 * density), column * 0.9f)
        values.forEachIndexed { i, (number, label) ->
            val x = width / 2f + (i - 1.5f) * column
            canvas.drawText(number, x, baseline, bold)
            canvas.drawText(label, x, baseline + plain.textSize * 1.6f, plain)
        }
    }

    private fun fit(paint: Paint, text: String, wanted: Float, maxWidth: Float): Float {
        paint.textSize = wanted
        val measured = paint.measureText(text)
        return if (measured > maxWidth) wanted * maxWidth / measured else wanted
    }

    private fun two(n: Long) = n.toString().padStart(2, '0')

    /** Text für Screenreader, wechselt nur einmal pro Minute. */
    private fun describe(state: NewYear) {
        val s = state.secondsLeft
        val left = "Noch ${s / 86400} Tage, ${s / 3600 % 24} Stunden und ${s / 60 % 60} Minuten bis ${state.nextYear}"
        val text = if (state.isNewYearsDay) "Frohes neues Jahr ${state.currentYear}! $left" else left
        if (contentDescription != text) contentDescription = text
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN || event.actionMasked == MotionEvent.ACTION_POINTER_DOWN) {
            explode(event.getX(event.actionIndex), event.getY(event.actionIndex))
        }
        return true
    }
}
