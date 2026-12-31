package de.ricodessau.countdown

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.View
import android.view.WindowInsets
import java.time.Duration
import java.time.ZonedDateTime
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/** Zeichnet die ganze App im Look der RicoDessau-Familie. */
@SuppressLint("ViewConstructor")
class CountdownView(context: Context, private val offset: Duration) : View(context) {

    private class Spark(var x: Float, var y: Float, var vx: Float, var vy: Float, val color: Int) {
        var life = 1f
    }

    private val density = resources.displayMetrics.density
    private val night = context.getColor(R.color.background)
    private val panel = context.getColor(R.color.panel)
    private val border = context.getColor(R.color.border)
    private val ink = context.getColor(R.color.ink)
    private val muted = context.getColor(R.color.muted)
    private val purple = context.getColor(R.color.purple)
    private val blue = context.getColor(R.color.blue)
    private val cyan = context.getColor(R.color.cyan)
    private val lilac = context.getColor(R.color.lilac)
    private val sparkColors = intArrayOf(purple, blue, cyan, lilac, Color.WHITE)

    /** Große Schrift im Familien-Verlauf. */
    private val display = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)
        fontFeatureSettings = "tnum"
    }
    private val plain = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }
    private val brand = Paint(Paint.ANTI_ALIAS_FLAG)
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val glow = Paint()
    private val dot = Paint(Paint.ANTI_ALIAS_FLAG)
    private val box = RectF()

    private val symbolFill = LinearGradient(
        0f, 0f, dp(34), dp(34),
        context.getColor(R.color.symbol_top), context.getColor(R.color.symbol_bottom), Shader.TileMode.CLAMP,
    )
    private val symbolBorder = context.getColor(R.color.symbol_border)
    private val orbit = LinearGradient(dp(-22), 0f, dp(22), 0f, purple, cyan, Shader.TileMode.CLAMP)
    private val brandFont = Typeface.create("sans-serif-black", Typeface.NORMAL)
    private val symbolFont = Typeface.create("sans-serif-black", Typeface.ITALIC)

    private var glows = emptyList<Shader>()
    private val stars = List(90) {
        Triple(Random.nextFloat(), Random.nextFloat(), Random.nextFloat() * 0.8f + 0.3f)
    }
    private val sparks = ArrayList<Spark>()
    private var lastFrame = 0L
    private var nextRocket = 0L

    private fun dp(value: Int) = value * density
    private val centerX get() = (paddingLeft + width - paddingRight) / 2f
    private val centerY get() = (paddingTop + height - paddingBottom) / 2f
    private val innerWidth get() = (width - paddingLeft - paddingRight).toFloat()
    private val innerHeight get() = (height - paddingTop - paddingBottom).toFloat()

    @Suppress("DEPRECATION") // Die neuen Insets gibt es erst ab Android 11.
    override fun onApplyWindowInsets(insets: WindowInsets): WindowInsets {
        setPadding(
            insets.systemWindowInsetLeft, insets.systemWindowInsetTop,
            insets.systemWindowInsetRight, insets.systemWindowInsetBottom,
        )
        updateShaders()
        return insets
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) = updateShaders()

    private fun updateShaders() {
        if (width == 0 || height == 0) return
        val reach = min(innerWidth / 2f, innerHeight * 0.7f)
        display.shader = LinearGradient(
            centerX - reach, 0f, centerX + reach, 0f,
            intArrayOf(purple, blue, cyan), null, Shader.TileMode.CLAMP,
        )
        val size = max(width, height).toFloat()
        glows = listOf(
            RadialGradient(
                width * 0.8f, height * 0.25f, size * 0.55f,
                Color.argb(120, 75, 60, 190), Color.TRANSPARENT, Shader.TileMode.CLAMP,
            ),
            RadialGradient(
                width * 0.1f, height * 0.9f, size * 0.45f,
                Color.argb(70, 40, 110, 200), Color.TRANSPARENT, Shader.TileMode.CLAMP,
            ),
        )
    }

    override fun onDraw(canvas: Canvas) {
        val state = NewYear.at(ZonedDateTime.now().plus(offset))
        drawSky(canvas, state.isParty)
        drawBrand(canvas)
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

        canvas.drawColor(night)
        for (shader in glows) {
            glow.shader = shader
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), glow)
        }
        dot.color = muted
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

    /** Markenzeichen mit Orbit-Ring und Schriftzug, wie in der Titelleiste von Andromeda. */
    private fun drawBrand(canvas: Canvas) {
        val size = dp(34)
        canvas.save()
        canvas.translate(paddingLeft + dp(18), paddingTop + dp(14))

        box.set(0f, 0f, size, size)
        fill.shader = symbolFill
        canvas.drawRoundRect(box, dp(10), dp(10), fill)
        fill.shader = null

        canvas.save()
        canvas.clipRect(box)
        canvas.translate(size / 2, size / 2)
        canvas.rotate(-28f)
        box.set(-dp(22), -dp(8), dp(22), dp(8))
        stroke.color = Color.WHITE // volle Deckkraft für den Verlauf
        stroke.shader = orbit
        stroke.strokeWidth = dp(2)
        canvas.drawOval(box, stroke)
        stroke.shader = null
        canvas.restore()

        brand.typeface = symbolFont
        brand.textAlign = Paint.Align.CENTER
        brand.letterSpacing = 0f
        brand.textSize = dp(22)
        brand.color = ink
        canvas.drawText("C", size / 2, size / 2 - (brand.ascent() + brand.descent()) / 2, brand)

        box.set(0f, 0f, size, size)
        stroke.color = symbolBorder
        stroke.strokeWidth = density
        canvas.drawRoundRect(box, dp(10), dp(10), stroke)

        brand.typeface = brandFont
        brand.textAlign = Paint.Align.LEFT
        brand.letterSpacing = 0.18f
        brand.textSize = dp(13)
        canvas.drawText("COUNTDOWN", size + dp(11), dp(15), brand)
        brand.letterSpacing = 0.3f
        brand.textSize = dp(10)
        brand.color = lilac
        canvas.drawText("RICODESSAU", size + dp(11), dp(29), brand)
        canvas.restore()
    }

    private fun drawCountdown(canvas: Canvas, state: NewYear) {
        val column = min((innerWidth - dp(28)) / 4f, innerHeight * 0.4f)
        val title = "Countdown bis ${state.nextYear}"
        plain.textSize = fit(plain, title, column * 0.32f, innerWidth * 0.85f)
        val titleSize = plain.textSize
        val top = centerY - (titleSize * 1.9f + column * TILE_RATIO) / 2
        plain.color = ink
        canvas.drawText(title, centerX, top + titleSize, plain)
        drawUnits(canvas, state.secondsLeft, top + titleSize * 1.9f, column)
    }

    private fun drawFinal(canvas: Canvas, state: NewYear) {
        display.textSize = min(innerWidth, innerHeight) * 0.7f
        val y = centerY - (display.ascent() + display.descent()) / 2
        canvas.drawText(state.secondsLeft.toString(), centerX, y, display)
    }

    private fun drawGreeting(canvas: Canvas, state: NewYear) {
        val column = min((innerWidth - dp(28)) / 4f, innerHeight * 0.26f)
        display.textSize = fit(display, "Frohes neues", innerHeight * 0.17f, innerWidth * 0.88f)
        val big = display.textSize
        val small = max(big * 0.26f, dp(15))
        val top = centerY - (big * 2.15f + small * 2.2f + column * TILE_RATIO) / 2
        canvas.drawText("Frohes neues", centerX, top + big * 0.8f, display)
        canvas.drawText("Jahr ${state.currentYear}!", centerX, top + big * 1.88f, display)
        plain.color = ink
        plain.textSize = small
        canvas.drawText("Bis ${state.nextYear} sind es noch", centerX, top + big * 2.15f + small * 1.2f, plain)
        drawUnits(canvas, state.secondsLeft, top + big * 2.15f + small * 2.2f, column)
    }

    /** Vier Kacheln nebeneinander, jede [column] breit inklusive Abstand. */
    private fun drawUnits(canvas: Canvas, seconds: Long, top: Float, column: Float) {
        val days = seconds / 86400
        val values = listOf(
            days.toString() to if (days == 1L) "Tag" else "Tage",
            two(seconds / 3600 % 24) to "Stunden",
            two(seconds / 60 % 60) to "Minuten",
            two(seconds % 60) to "Sekunden",
        )
        val tile = column - dp(8)
        val tileHeight = column * TILE_RATIO
        display.textSize = fit(display, "000", column * 0.52f, tile * 0.84f)
        plain.textSize = fit(plain, "Sekunden", max(column * 0.15f, dp(13)), tile * 0.86f)
        plain.color = muted
        values.forEachIndexed { i, (number, label) ->
            val x = centerX + (i - 1.5f) * column
            box.set(x - tile / 2, top, x + tile / 2, top + tileHeight)
            fill.color = panel
            canvas.drawRoundRect(box, dp(14), dp(14), fill)
            stroke.color = border
            stroke.strokeWidth = density
            canvas.drawRoundRect(box, dp(14), dp(14), stroke)
            canvas.drawText(number, x, top + tileHeight * 0.58f, display)
            canvas.drawText(label, x, top + tileHeight * 0.83f, plain)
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

    private companion object {
        const val TILE_RATIO = 1.05f
    }
}
