package org.mnweather

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import org.mnweather.widget.ClockWidget
import org.mnweather.widget.ForecastWidget
import org.mnweather.widget.TodayWidget
import org.mnweather.widget.Widgets

/**
 * Debug builds only: hosts the three widgets the way a launcher does, for checking them
 * without placing them by hand. Binding needs permission once:
 *   adb shell appwidget grantbind --package org.mnweather
 *   adb shell am start -n org.mnweather/.WidgetPreviewActivity
 * With --ez background_refresh true, it deletes the saved weather and sends the widgets the
 * update Android sends every 30 minutes, to check that they download weather on their own.
 */
class WidgetPreviewActivity : ComponentActivity() {
    private lateinit var host: AppWidgetHost
    private val ids = mutableListOf<Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        host = AppWidgetHost(this, HOST_ID)
        val manager = AppWidgetManager.getInstance(this)
        val density = resources.displayMetrics.density
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(38, 50, 72))
            setPadding((16 * density).toInt(), (48 * density).toInt(), (16 * density).toInt(), 0)
        }
        listOf(ClockWidget::class.java to (360 to 180), TodayWidget::class.java to (180 to 180), ForecastWidget::class.java to (360 to 180))
            .forEach { (provider, size) ->
                val id = host.allocateAppWidgetId()
                if (!manager.bindAppWidgetIdIfAllowed(id, ComponentName(this, provider))) {
                    column.addView(TextView(this).apply { text = "Run: adb shell appwidget grantbind --package org.mnweather" })
                    host.deleteAppWidgetId(id)
                    return@forEach
                }
                ids += id
                val (w, h) = size
                manager.updateAppWidgetOptions(
                    id,
                    Bundle().apply {
                        putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, w)
                        putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, w)
                        putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, h)
                        putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, h)
                    },
                )
                val view = host.createView(this, id, manager.getAppWidgetInfo(id))
                column.addView(
                    view,
                    LinearLayout.LayoutParams((w * density).toInt(), (h * density).toInt()).apply {
                        bottomMargin = (16 * density).toInt()
                    },
                )
            }
        setContentView(column)
        if (intent.getBooleanExtra("background_refresh", false)) {
            filesDir.resolve("weather").deleteRecursively()
            sendBroadcast(
                Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                    .setComponent(ComponentName(this, ClockWidget::class.java))
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids.toIntArray()),
            )
        } else {
            Widgets.update(this)
        }
    }

    override fun onStart() {
        super.onStart()
        host.startListening()
    }

    override fun onStop() {
        super.onStop()
        host.stopListening()
    }

    override fun onDestroy() {
        ids.forEach(host::deleteAppWidgetId)
        super.onDestroy()
    }

    private companion object {
        const val HOST_ID = 4711
    }
}
