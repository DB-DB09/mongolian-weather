package org.mnweather

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.mnweather.data.Condition
import org.mnweather.data.Landmark
import org.mnweather.data.TempBand
import org.mnweather.ui.scene.SceneSpec
import org.mnweather.ui.scene.WeatherScene

/**
 * Debug builds only: every picture on one screen, for reviewing the artwork.
 *   adb shell am start -n org.mnweather/.SceneGalleryActivity --es page bands
 * Pages: bands (temperature, day), night (temperature, night), conditions, and
 * landmarks, ten per screen: --ei part 0 to 14, plus --ez night true or --ez snow true.
 * One landmark in nine kinds of weather: --es page one --es landmark GANDAN
 * One landmark at home-screen width by day, night and in snow: --es page wide --es landmark GANDAN
 */
class SceneGalleryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val page = intent.getStringExtra("page").orEmpty()
        // Landmarks: ten per screen. --ei part N picks the screen, --ez night / --ez snow the weather.
        val part = intent.getIntExtra("part", 0)
        val night = intent.getBooleanExtra("night", false)
        val snow = intent.getBooleanExtra("snow", false)
        val specs = when (page) {
            "night" -> TempBand.entries.map { SceneSpec(Condition.CLEAR, it, isDay = false) }
            "conditions" -> Condition.entries.map { SceneSpec(it, TempBand.MILD, isDay = true) }
            "landmarks" -> Landmark.entries.chunked(10).getOrElse(part) { emptyList() }.map {
                when {
                    snow -> SceneSpec(Condition.SNOW, TempBand.FREEZING, isDay = true, it)
                    night -> SceneSpec(Condition.CLEAR, TempBand.COOL, isDay = false, it)
                    else -> SceneSpec(Condition.PARTLY_CLOUDY, TempBand.MILD, isDay = true, it)
                }
            }
            "wide" -> {
                val l = Landmark.valueOf(intent.getStringExtra("landmark") ?: "GER")
                listOf(
                    SceneSpec(Condition.PARTLY_CLOUDY, TempBand.MILD, isDay = true, l),
                    SceneSpec(Condition.CLEAR, TempBand.COOL, isDay = false, l),
                    SceneSpec(Condition.SNOW, TempBand.FREEZING, isDay = true, l),
                )
            }
            "one" -> {
                val l = Landmark.valueOf(intent.getStringExtra("landmark") ?: "GER")
                listOf(
                    SceneSpec(Condition.CLEAR, TempBand.MILD, isDay = true, l),
                    SceneSpec(Condition.PARTLY_CLOUDY, TempBand.HOT, isDay = true, l),
                    SceneSpec(Condition.CLOUDY, TempBand.COOL, isDay = true, l),
                    SceneSpec(Condition.RAIN, TempBand.MILD, isDay = true, l),
                    SceneSpec(Condition.SNOW, TempBand.FREEZING, isDay = true, l),
                    SceneSpec(Condition.FOG, TempBand.COLD, isDay = true, l),
                    SceneSpec(Condition.CLEAR, TempBand.COOL, isDay = false, l),
                    SceneSpec(Condition.CLEAR, TempBand.FREEZING, isDay = false, l),
                    SceneSpec(Condition.THUNDERSTORM, TempBand.WARM, isDay = false, l),
                )
            }
            else -> TempBand.entries.map { SceneSpec(Condition.CLEAR, it, isDay = true) }
        }
        setContent {
            Column(
                Modifier.fillMaxSize().background(Color.Black).safeDrawingPadding(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                val perRow = when (page) { "wide" -> 1; "landmarks" -> 2; else -> 3 }
                specs.chunked(perRow).forEach { row ->
                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        row.forEach { spec ->
                            Box(Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(12.dp))) {
                                WeatherScene(spec, Modifier.fillMaxSize(), animated = false)
                                Text(
                                    when (page) {
                                        "conditions" -> spec.condition.name
                                        "landmarks" -> spec.landmark.name
                                        "one", "wide" -> "${spec.condition.name} ${spec.band.name}${if (spec.isDay) "" else " night"}"
                                        else -> spec.band.name
                                    },
                                    color = Color.White,
                                    fontSize = 10.sp,
                                )
                            }
                        }
                        repeat(perRow - row.size) { Box(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}
