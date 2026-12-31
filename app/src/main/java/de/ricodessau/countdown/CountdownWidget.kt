package de.ricodessau.countdown

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.time.ZonedDateTime

class CountdownWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) = refresh(context)

    companion object {
        fun views(context: Context): RemoteViews {
            val state = NewYear.at(ZonedDateTime.now())
            val unit = if (state.daysLeft == 1L) "Tag" else "Tage"
            return RemoteViews(context.packageName, R.layout.countdown_widget).apply {
                setTextViewText(R.id.widget_number, state.daysLeft.toString())
                setTextViewText(R.id.widget_label, "$unit bis ${state.nextYear}")
                setOnClickPendingIntent(
                    R.id.widget_root,
                    PendingIntent.getActivity(
                        context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE,
                    ),
                )
            }
        }

        fun refresh(context: Context) {
            AppWidgetManager.getInstance(context)
                .updateAppWidget(ComponentName(context, CountdownWidget::class.java), views(context))
        }
    }
}
