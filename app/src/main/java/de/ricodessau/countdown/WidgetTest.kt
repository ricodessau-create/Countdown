package de.ricodessau.countdown
import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.*
class WidgetTest : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val d = resources.displayMetrics.density
        val l = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setBackgroundColor(0xFF777777.toInt()) }
        for ((w, h) in listOf(160 to 160, 130 to 60, 320 to 160)) {
            val f = FrameLayout(this)
            f.addView(CountdownWidget.views(this).apply(applicationContext, f))
            l.addView(f, LinearLayout.LayoutParams((w * d).toInt(), (h * d).toInt()).apply { bottomMargin = 60 })
        }
        l.addView(ImageView(this).apply { setImageResource(R.mipmap.ic_launcher) }, LinearLayout.LayoutParams((96 * d).toInt(), (96 * d).toInt()))
        setContentView(l)
    }
}
