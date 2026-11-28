package org.mnweather.widget

import org.mnweather.data.Units
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.widget.RemoteViews
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.mnweather.MainActivity
import org.mnweather.R
import org.mnweather.data.AppLang
import org.mnweather.data.Condition
import org.mnweather.data.Day
import org.mnweather.data.Landmark
import org.mnweather.data.Landmarks
import org.mnweather.data.SettingsStore
import org.mnweather.data.TempBand
import org.mnweather.data.WeatherData
import org.mnweather.data.WeatherRepository
import org.mnweather.data.displayName
import org.mnweather.data.trimmedTo
import org.mnweather.data.zone
import org.mnweather.i18n.Strings
import org.mnweather.i18n.stringsFor
import org.mnweather.source.FetchException
import org.mnweather.ui.scene.SceneSpec
import org.mnweather.ui.scene.drawConditionIcon
import org.mnweather.ui.scene.drawScene
import java.time.Instant
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Home-screen widgets. Each shows the saved weather for the app's place, drawn over the
 * same weather picture as the app. The clock is Android's own TextClock, so it keeps time
 * without the app running.
 *
 * They redraw whenever the app refreshes. On their own, Android wakes them about every
 * 30 minutes; if the saved weather is older than that, they download fresh weather first.
 */
abstract class WeatherWidget(internal val kind: WidgetKind) : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val pending = goAsync()
        Widgets.scope.launch {
            try {
                Widgets.render(context)
                withTimeoutOrNull(REFRESH_TIMEOUT_MILLIS) { Widgets.refreshIfStale(context) }
            } finally {
                pending.finish()
            }
        }
    }

    /** Resized on the home screen: redraw the picture at the new size. */
    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, options: Bundle) {
        Widgets.update(context)
    }

    private companion object {
        /** Well inside the time Android gives a background broadcast. */
        const val REFRESH_TIMEOUT_MILLIS = 20_000L
    }
}

class ClockWidget : WeatherWidget(WidgetKind.CLOCK)

class TodayWidget : WeatherWidget(WidgetKind.TODAY)

class ForecastWidget : WeatherWidget(WidgetKind.FORECAST)

enum class WidgetKind(val layout: Int, val defaultWidthDp: Int, val defaultHeightDp: Int) {
    CLOCK(R.layout.widget_clock, 320, 160),
    TODAY(R.layout.widget_today, 160, 160),
    FORECAST(R.layout.widget_forecast, 320, 160),
}

object Widgets {
    internal val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val providers = listOf(
        ClockWidget::class.java to WidgetKind.CLOCK,
        TodayWidget::class.java to WidgetKind.TODAY,
        ForecastWidget::class.java to WidgetKind.FORECAST,
    )

    /** Redraws every widget from the saved weather, off the main thread. */
    fun update(context: Context) {
        val app = context.applicationContext
        scope.launch { render(app) }
    }

    /** Downloads new weather if what's saved is old, then redraws. */
    internal suspend fun refreshIfStale(context: Context) {
        val store = SettingsStore(context)
        val settings = store.load()
        if (!settings.onboarded) return
        val saved = store.loadWeather(settings.place.id, settings.source)
        if (saved != null && System.currentTimeMillis() - saved.fetchedAtMillis < STALE_MILLIS) return
        val weather = try {
            WeatherRepository(store, accuKey = { settings.accuKey }).fetch(settings.place, settings)
        } catch (_: FetchException) {
            return
        }
        store.saveWeather(settings.place.id, weather)
        render(context)
    }

    internal fun render(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val data = WidgetData.load(context)
        for ((provider, kind) in providers) {
            for (id in manager.getAppWidgetIds(ComponentName(context, provider))) {
                manager.updateAppWidget(id, views(context, manager, id, kind, data))
            }
        }
    }

    private const val STALE_MILLIS = 30 * 60 * 1000L
}

/** Everything a widget shows, read once per redraw. */
private class WidgetData(
    val strings: Strings,
    val lang: AppLang,
    val placeName: String,
    val landmark: Landmark,
    val weather: WeatherData?,
    val today: Day?,
    val units: Units,
) {
    companion object {
        fun load(context: Context): WidgetData {
            val store = SettingsStore(context)
            val settings = store.load()
            // Widgets lay text out horizontally, so traditional script falls back to Cyrillic there.
            val lang = if (settings.lang == AppLang.TRADITIONAL) AppLang.CYRILLIC else settings.lang
            val weather = if (settings.onboarded) {
                store.loadWeather(settings.place.id, settings.source)?.trimmedTo(System.currentTimeMillis())
            } else {
                null
            }
            return WidgetData(
                strings = stringsFor(lang),
                lang = lang,
                placeName = settings.place.displayName(lang),
                landmark = Landmarks.forPlace(settings.place),
                weather = weather,
                today = weather?.daily?.firstOrNull(),
                units = settings.units,
            )
        }
    }
}

private fun views(context: Context, manager: AppWidgetManager, id: Int, kind: WidgetKind, data: WidgetData): RemoteViews {
    val views = RemoteViews(context.packageName, kind.layout)
    val density = context.resources.displayMetrics.density
    val (widthPx, heightPx) = sizePx(manager.getAppWidgetOptions(id), kind, density)
    val weather = data.weather
    val s = data.strings

    val base = weather?.let {
        SceneSpec(it.current.condition, TempBand.of(it.current.tempC), it.current.isDay, data.landmark)
    } ?: SceneSpec(Condition.CLEAR, TempBand.MILD, isDay = true, landmark = data.landmark)
    val spec = when (kind) {
        // The clock and date fill the left and the temperature the right, so the building
        // and the sun or moon stand in the open middle.
        WidgetKind.CLOCK -> base.copy(buildingX = 0.5f, sunX = 0.56f)
        // The temperature fills the top left, so the building stands to the right.
        WidgetKind.TODAY -> base.copy(buildingX = 0.7f)
        // Rows of days cover the whole picture, so no building.
        WidgetKind.FORECAST -> base.copy(showBuilding = false)
    }
    views.setImageViewBitmap(
        R.id.widget_background,
        background(spec, widthPx, heightPx, cornerRadiusPx(context, density), density, dim = kind == WidgetKind.FORECAST),
    )

    val launch = PendingIntent.getActivity(
        context,
        0,
        Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )
    views.setOnClickPendingIntent(R.id.widget_root, launch)

    if (weather == null) {
        views.setTextViewText(R.id.widget_temp, "")
        views.setTextViewText(R.id.widget_condition, s.widgetEmpty)
        views.setTextViewText(R.id.widget_place, "")
        if (kind != WidgetKind.FORECAST) views.setTextViewText(R.id.widget_range, "")
        if (kind == WidgetKind.FORECAST) for (cell in dayCells) cell.clear(views)
        views.setContentDescription(R.id.widget_root, s.widgetEmpty)
        return views
    }

    val c = weather.current
    val u = data.units
    val temp = u.tempText(c.tempC)
    val condition = s.conditions.getValue(c.condition)
    views.setTextViewText(R.id.widget_temp, temp)
    views.setTextViewText(R.id.widget_condition, condition)
    views.setTextViewText(R.id.widget_place, data.placeName)
    val range = data.today?.let { "↑ ${u.tempText(it.maxC)}  ↓ ${u.tempText(it.minC)}" }.orEmpty()
    if (kind != WidgetKind.FORECAST) views.setTextViewText(R.id.widget_range, range)
    // Only the forecast has an icon: on the others the picture itself shows the weather.
    if (kind == WidgetKind.FORECAST) views.setImageViewBitmap(R.id.widget_icon, icon(c.condition, c.isDay, 32, density))
    views.setContentDescription(R.id.widget_root, listOf(data.placeName, temp, condition, range).joinToString(", "))

    if (kind == WidgetKind.FORECAST) {
        val zone = weather.zone()
        val todayDate = Instant.now().atZone(zone).toLocalDate()
        dayCells.forEachIndexed { i, cell ->
            val day = weather.daily.getOrNull(i) ?: return@forEachIndexed cell.clear(views)
            val date = Instant.ofEpochSecond(day.epochSec).atZone(zone).toLocalDate()
            val name = if (date == todayDate) s.today else shortWeekday(s, data.lang, date.dayOfWeek.value - 1)
            views.setTextViewText(cell.name, name)
            views.setImageViewBitmap(cell.icon, icon(day.condition, true, 28, density))
            views.setTextViewText(cell.high, u.tempText(day.maxC))
            views.setTextViewText(cell.low, u.tempText(day.minC))
        }
    }
    return views
}

/** English weekday names are cut to three letters to fit; Mongolian ones are already short. */
private fun shortWeekday(s: Strings, lang: AppLang, index: Int): String =
    s.weekdays[index].let { if (lang == AppLang.ENGLISH) it.take(3) else it }

private class DayCell(val name: Int, val icon: Int, val high: Int, val low: Int) {
    fun clear(views: RemoteViews) {
        views.setTextViewText(name, "")
        views.setTextViewText(high, "")
        views.setTextViewText(low, "")
        views.setImageViewBitmap(icon, null)
    }
}

private val dayCells = listOf(
    DayCell(R.id.day1_name, R.id.day1_icon, R.id.day1_high, R.id.day1_low),
    DayCell(R.id.day2_name, R.id.day2_icon, R.id.day2_high, R.id.day2_low),
    DayCell(R.id.day3_name, R.id.day3_icon, R.id.day3_high, R.id.day3_low),
    DayCell(R.id.day4_name, R.id.day4_icon, R.id.day4_high, R.id.day4_low),
    DayCell(R.id.day5_name, R.id.day5_icon, R.id.day5_high, R.id.day5_low),
)

/**
 * The widget's size on the home screen in pixels. Android reports a range; in portrait the
 * width is the smaller value and the height the larger. Capped so the picture stays small.
 */
private fun sizePx(options: Bundle, kind: WidgetKind, density: Float): Pair<Int, Int> {
    val widthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH).takeIf { it > 0 } ?: kind.defaultWidthDp
    val heightDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT).takeIf { it > 0 } ?: kind.defaultHeightDp
    var w = widthDp * density
    var h = heightDp * density
    val scale = min(1f, MAX_BITMAP_PX / maxOf(w, h))
    w *= scale
    h *= scale
    return w.roundToInt().coerceAtLeast(1) to h.roundToInt().coerceAtLeast(1)
}

private const val MAX_BITMAP_PX = 900f

/** The launcher's widget corner radius on Android 12 and later, so the picture's corners match. */
private fun cornerRadiusPx(context: Context, density: Float): Float =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.resources.getDimension(android.R.dimen.system_app_widget_background_radius)
    } else {
        16 * density
    }

private fun bitmap(width: Int, height: Int, density: Float, block: DrawScope.() -> Unit): Bitmap {
    val image = ImageBitmap(width, height)
    CanvasDrawScope().draw(Density(density), LayoutDirection.Ltr, Canvas(image), Size(width.toFloat(), height.toFloat()), block)
    return image.asAndroidBitmap()
}

/** A still frame of the weather picture with rounded corners, shaded where the text sits. */
private fun background(spec: SceneSpec, width: Int, height: Int, radius: Float, density: Float, dim: Boolean): Bitmap =
    bitmap(width, height, density) {
        val clip = Path().apply { addRoundRect(RoundRect(0f, 0f, size.width, size.height, CornerRadius(radius))) }
        clipPath(clip) {
            drawScene(spec, 0.2f)
            if (dim) {
                // The forecast's rows of text sit over the whole picture.
                drawRect(Color.Black.copy(alpha = 0.42f))
            } else {
                drawRect(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.3f),
                        0.55f to Color.Transparent,
                    ),
                )
            }
        }
    }

private fun icon(condition: Condition, isDay: Boolean, sizeDp: Int, density: Float): Bitmap {
    val px = (sizeDp * density).roundToInt()
    return bitmap(px, px, density) { drawConditionIcon(condition, isDay, onLight = false) }
}
