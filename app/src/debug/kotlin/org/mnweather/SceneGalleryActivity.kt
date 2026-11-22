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
 * Pages: bands (temperature, day), night (temperature, night), conditions,
 * landmarks (day), landmarks-night, landmarks-snow, usa, usa-night.
 */
class SceneGalleryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val usa = Landmark.entries.dropWhile { it != Landmark.STATUE_OF_LIBERTY }.takeWhile { it != Landmark.TOWN }
        val specs = when (intent.getStringExtra("page")) {
            "night" -> TempBand.entries.map { SceneSpec(Condition.CLEAR, it, isDay = false) }
            "conditions" -> Condition.entries.map { SceneSpec(it, TempBand.MILD, isDay = true) }
            "landmarks" -> Landmark.entries.map { SceneSpec(Condition.PARTLY_CLOUDY, TempBand.MILD, isDay = true, it) }
            "landmarks-night" -> Landmark.entries.map { SceneSpec(Condition.CLEAR, TempBand.COOL, isDay = false, it) }
            "usa" -> usa.map { SceneSpec(Condition.PARTLY_CLOUDY, TempBand.MILD, isDay = true, it) }
            "usa-night" -> usa.map { SceneSpec(Condition.CLEAR, TempBand.COOL, isDay = false, it) }
            "landmarks-snow" -> Landmark.entries.map { SceneSpec(Condition.SNOW, TempBand.FREEZING, isDay = true, it) }
            else -> TempBand.entries.map { SceneSpec(Condition.CLEAR, it, isDay = true) }
        }
        setContent {
            Column(
                Modifier.fillMaxSize().background(Color.Black).safeDrawingPadding(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                specs.chunked(3).forEach { row ->
                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        row.forEach { spec ->
                            Box(Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(12.dp))) {
                                WeatherScene(spec, Modifier.fillMaxSize(), animated = false)
                                Text(
                                    when {
                                        intent.getStringExtra("page") == "conditions" -> spec.condition.name
                                        intent.getStringExtra("page").orEmpty().let { it.startsWith("landmarks") || it.startsWith("usa") } -> spec.landmark.name
                                        else -> spec.band.name
                                    },
                                    color = Color.White,
                                    fontSize = 10.sp,
                                )
                            }
                        }
                        repeat(3 - row.size) { Box(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}
