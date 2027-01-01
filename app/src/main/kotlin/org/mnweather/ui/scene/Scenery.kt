package org.mnweather.ui.scene

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import org.mnweather.data.Condition
import org.mnweather.data.Landmark
import org.mnweather.data.TempBand
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.sin

/*
 * Everything around the building, so the picture is a place rather than one building on
 * empty hills: mountains, a distant city or steppe camp, trees that follow the season,
 * herds, streets with traffic, and birds. Things further away are smaller and fade
 * toward the sky's color.
 */

/** What kind of place surrounds the building. WILD has nothing around it: the picture is a landscape itself. */
internal enum class Setting { STEPPE, ULAANBAATAR, CITY, COUNTRYSIDE, WILD }

internal val Landmark.setting: Setting
    get() = when (this) {
        Landmark.GER, Landmark.CHINGGIS_STATUE, Landmark.ERDENE_ZUU, Landmark.DEER_STONES,
        Landmark.TURTLE_ROCK, Landmark.MANZUSHIR, Landmark.AMARBAYASGALANT, Landmark.URAN_TOGOO, Landmark.TAIKHAR_ROCK,
        Landmark.SHAMBHALA, Landmark.ALTAI_PEAKS, Landmark.EAGLE_HUNTER, Landmark.OTGONTENGER, Landmark.BURKHAN_KHALDUN,
        Landmark.ALTAN_OVOO, Landmark.HOT_SPRINGS, Landmark.ORDOS_MAUSOLEUM, Landmark.ERENHOT_DINOSAURS -> Setting.STEPPE
        Landmark.ZAISAN, Landmark.GANDAN, Landmark.GOVERNMENT_PALACE, Landmark.BLUE_SKY_TOWER,
        // Darkhan looks much the same: apartment blocks, a power station and hills.
        // So do Erdenet, Ulan-Ude and Kyzyl.
        Landmark.MORIN_KHUUR,
        Landmark.CHOIJIN_LAMA, Landmark.BOGD_KHAN_PALACE, Landmark.SUKHBAATAR_STATUE, Landmark.ERDENET_MINE, Landmark.LENIN_HEAD,
        Landmark.CENTRE_OF_ASIA -> Setting.ULAANBAATAR
        Landmark.TORII, Landmark.WINDMILL, Landmark.STONEHENGE -> Setting.COUNTRYSIDE
        Landmark.ORKHON_WATERFALL, Landmark.KHUVSGUL_LAKE, Landmark.REINDEER_CAMP, Landmark.FLAMING_CLIFFS, Landmark.KHONGOR_DUNES,
        Landmark.TSAGAAN_SUVARGA, Landmark.GAZELLES, Landmark.TAKHI, Landmark.BAIKAL, Landmark.GREAT_WALL,
        Landmark.POTALA, Landmark.PANDA, Landmark.GOLDEN_PAVILION, Landmark.ANGKOR_WAT, Landmark.BOROBUDUR,
        Landmark.PETRA, Landmark.CLIFFS_OF_MOHER, Landmark.MONT_SAINT_MICHEL, Landmark.SANTORINI, Landmark.NEUSCHWANSTEIN,
        Landmark.MATTERHORN, Landmark.FJORD, Landmark.HALLGRIMSKIRKJA, Landmark.PYRAMIDS, Landmark.KILIMANJARO,
        Landmark.BAOBABS, Landmark.MOUNT_RUSHMORE, Landmark.MONUMENT_VALLEY, Landmark.DENALI, Landmark.NIAGARA,
        Landmark.MORAINE_LAKE, Landmark.CHICHEN_ITZA, Landmark.MOAI, Landmark.MACHU_PICCHU, Landmark.ULURU,
        Landmark.PENGUINS -> Setting.WILD
        else -> Setting.CITY
    }

/**
 * How far the building reaches left and right of its centre, in building units
 * (a tenth of the picture's shorter side). Things in front keep clear of it.
 */
internal val Landmark.reach: Pair<Float, Float>
    get() = when (this) {
        Landmark.GER -> 1.3f to 1.9f // with its solar panel
        Landmark.MOSQUE, Landmark.BRANDENBURG_GATE -> 1.75f to 1.75f
        Landmark.TEMPLE_OF_HEAVEN -> 2.1f to 2.1f // the hall, drawn a quarter larger
        Landmark.LUJIAZUI -> 1.2f to 4.6f
        Landmark.SAINT_BASILS -> 1.75f to 7.6f // with the Kremlin to its right
        Landmark.PAGODA, Landmark.SPACE_NEEDLE, Landmark.BAYTEREK -> 1.0f to 1.0f
        Landmark.ONION_DOMES, Landmark.STATUE_OF_LIBERTY, Landmark.TOKYO_TOWER, Landmark.CHINGGIS_STATUE -> 1.4f to 1.4f
        Landmark.COLOSSEUM, Landmark.PALMS, Landmark.TOWN, Landmark.GATEWAY_ARCH -> 1.9f to 1.9f
        Landmark.BIG_BEN -> 0.6f to 2.1f
        Landmark.EIFFEL_TOWER -> 1.2f to 0.9f
        Landmark.GOLDEN_GATE -> 5.2f to 6.2f
        Landmark.CAPITOL -> 2.1f to 2.1f
        Landmark.WILLIS_TOWER -> 1.4f to 1.7f
        Landmark.SKYLINE -> 1.8f to 1.3f
        Landmark.TORII -> 0.8f to 3.7f
        Landmark.N_SEOUL_TOWER, Landmark.ZAISAN -> 2.2f to 2.2f
        Landmark.GANDAN -> 2.15f to 2.15f
        Landmark.GOVERNMENT_PALACE -> 2.4f to 2.4f
        Landmark.BLUE_SKY_TOWER -> 1.7f to 1.7f
        Landmark.MORIN_KHUUR -> 1.0f to 1.0f
        Landmark.ERDENE_ZUU -> 2.5f to 2.5f
        Landmark.DEER_STONES -> 2.0f to 2.0f
        Landmark.KOREAN_PALACE_GATE, Landmark.SAGRADA_FAMILIA, Landmark.BURJ_KHALIFA -> 1.6f to 1.6f
        Landmark.CANAL_HOUSES -> 1.9f to 2.1f
        Landmark.WINDMILL -> 2.6f to 2.7f
        Landmark.TAIPEI_101, Landmark.PETRONAS, Landmark.CANTON_TOWER -> 1.9f to 1.9f
        Landmark.BROOKLYN_BRIDGE, Landmark.RUSSKY_BRIDGE, Landmark.HOLLYWOOD -> 3.5f to 4.4f
        else -> 2.6f to 2.6f
    }

/** Water runs along the ground in front of these, so nothing stands there. */
private val Landmark.waterfront: Boolean
    get() = this == Landmark.CANAL_HOUSES || this in onWater

/** Water fills the whole front of these. */
private val onWater = setOf(
    Landmark.GOLDEN_GATE, Landmark.LUJIAZUI,
    Landmark.KHUVSGUL_LAKE, Landmark.BAIKAL, Landmark.HONG_KONG, Landmark.TIANJIN_EYE, Landmark.PETER_AND_PAUL,
    Landmark.RUSSKY_BRIDGE, Landmark.GOLDEN_PAVILION, Landmark.ANGKOR_WAT, Landmark.WAT_ARUN, Landmark.MARINA_BAY,
    Landmark.TURTLE_TOWER, Landmark.TOWER_BRIDGE, Landmark.CLIFFS_OF_MOHER, Landmark.MONT_SAINT_MICHEL, Landmark.BELEM_TOWER,
    Landmark.VENICE, Landmark.SANTORINI, Landmark.PRAGUE, Landmark.BUDAPEST_PARLIAMENT, Landmark.NYHAVN,
    Landmark.STOCKHOLM_CITY_HALL, Landmark.FJORD, Landmark.TABLE_MOUNTAIN, Landmark.BROOKLYN_BRIDGE, Landmark.CN_TOWER,
    Landmark.NIAGARA, Landmark.MORAINE_LAKE, Landmark.CHRIST_REDEEMER, Landmark.SYDNEY_OPERA,
    Landmark.SKY_TOWER, Landmark.PENGUINS,
)

/** A range of high, snowy mountains runs behind these. */
private val alpine = setOf(
    Landmark.ALTAI_PEAKS, Landmark.EAGLE_HUNTER, Landmark.OTGONTENGER, Landmark.KHUVSGUL_LAKE, Landmark.BAIKAL,
    Landmark.POTALA, Landmark.ASCENSION_CATHEDRAL, Landmark.BOUDHANATH, Landmark.AZADI_TOWER, Landmark.NEUSCHWANSTEIN,
    Landmark.MATTERHORN, Landmark.FJORD, Landmark.KOUTOUBIA, Landmark.DENALI, Landmark.MORAINE_LAKE,
)

/** Sand or red earth lies around these, whatever the season. */
internal val onSand = setOf(
    Landmark.ERENHOT_DINOSAURS,
    Landmark.FLAMING_CLIFFS, Landmark.KHONGOR_DUNES, Landmark.TSAGAAN_SUVARGA, Landmark.SHAMBHALA, Landmark.PYRAMIDS,
    Landmark.PETRA, Landmark.MONUMENT_VALLEY, Landmark.ULURU, Landmark.KINGDOM_CENTRE, Landmark.LAS_VEGAS,
    Landmark.REGISTAN, Landmark.YASAWI, Landmark.KOUTOUBIA, Landmark.BAOBABS, Landmark.KILIMANJARO,
)

// ---- The land's shape, shared with drawHill so things stand on the hills ----

internal class Hill(val base: Float, val amp: Float, val waves: Float, val phase: Float)

internal val FarHill = Hill(0.70f, 0.040f, 1.3f, 0.2f)
internal val NearHill = Hill(0.76f, 0.028f, 2.1f, 1.7f)
internal val Ground = Hill(0.84f, 0.012f, 1.7f, 3.1f)

/** The hill's top edge at this x, in pixels. */
internal fun DrawScope.hillY(hill: Hill, x: Float): Float =
    size.height * hill.base + min(size.width, size.height) * 1.15f * hill.amp *
        sin(2 * PI.toFloat() * hill.waves * (x / size.width) + hill.phase)

// ---- Colors ----

/** The color things fade toward with distance: the sky near the horizon. */
private fun hazeColor(spec: SceneSpec): Color = when {
    !spec.isDay -> Color(0xFF1E2A48)
    spec.condition.isOvercast -> Color(0xFF9AA5B2)
    spec.band == TempBand.HOT -> Color(0xFFE6D6B0)
    else -> Color(0xFFB9D3EC)
}

/** A color under today's sky and light, faded by [haze] (0 near, 1 lost in the distance). */
private fun tone(argb: Long, spec: SceneSpec, haze: Float = 0f): Color {
    var c = Color(argb)
    if (spec.condition.isOvercast) c = lerp(c, Color(0xFF6B7380), 0.2f)
    if (!spec.isDay) c = lerp(c, Color(0xFF0B1226), 0.62f)
    return if (haze > 0f) lerp(c, hazeColor(spec), haze) else c
}

private val Lamp = Color(0xFFFFC56B)

/** Snow lies on the ground: falling snow, or a freezing day. */
private fun snowy(spec: SceneSpec) =
    spec.band <= TempBand.FREEZING || spec.condition == Condition.SNOW || spec.condition == Condition.HEAVY_SNOW

private fun fr(v: Float): Float = v - floor(v)

/** A repeatable random number in 0..1 for item [i] of a set. */
private fun rnd(i: Int, salt: Float = 0f) = fr(sin(i * 12.9898f + salt * 78.233f) * 43758.547f)

// ---- Layers, from the back ----

/** Mountains along the horizon, behind the far hill, capped with snow except in summer. */
internal fun DrawScope.drawMountains(spec: SceneSpec) {
    if (spec.landmark in alpine) return alpineRange(spec)
    if (spec.landmark.setting != Setting.STEPPE && spec.landmark.setting != Setting.ULAANBAATAR) return
    val u = min(size.width, size.height)
    val baseY = size.height * 0.74f
    val rock = tone(0xFF6F7F8C, spec, 0.55f)
    val snow = tone(0xFFF4F7FA, spec, 0.3f)
    val capped = spec.band <= TempBand.COOL || snowy(spec)
    // Peaks every so often, of different heights; neighbours share their feet.
    val peaks = (0..7).map { i ->
        val x = (i / 7f + (rnd(i) - 0.5f) * 0.08f) * size.width
        Offset(x, baseY - u * (0.09f + 0.09f * rnd(i, 1f)))
    }
    val path = Path().apply {
        moveTo(0f, size.height)
        lineTo(-1f, baseY)
        peaks.forEachIndexed { i, p ->
            if (i > 0) {
                val prev = peaks[i - 1]
                val saddle = baseY - u * 0.04f * rnd(i, 2f)
                lineTo((prev.x + p.x) / 2, saddle)
            }
            lineTo(p.x, p.y)
        }
        lineTo(size.width + 1f, baseY)
        lineTo(size.width, size.height)
        close()
    }
    drawPath(path, rock)
    if (capped) {
        peaks.forEach { p ->
            val h = baseY - p.y
            val cap = Path().apply {
                moveTo(p.x, p.y)
                lineTo(p.x - h * 0.42f, p.y + h * 0.32f)
                lineTo(p.x - h * 0.12f, p.y + h * 0.26f)
                lineTo(p.x + h * 0.05f, p.y + h * 0.34f)
                lineTo(p.x + h * 0.4f, p.y + h * 0.3f)
                close()
            }
            drawPath(cap, snow)
        }
    }
}

/** Peaks along the whole horizon, each rising from behind the far hill. */
private fun DrawScope.alpineRange(spec: SceneSpec) {
    val s = min(size.width, size.height) * 0.1f
    val n = (size.width / (s * 1.15f)).toInt() + 1
    // The odd ones stand further back: smaller, and drawn first.
    (0..n).sortedBy { it % 2 == 0 }.forEach { i ->
        val x = (i + 0.35f * rnd(i, 31f)) * s * 1.15f
        val near = i % 2 == 0
        val p = Pen(x, hillY(FarHill, x) + s * 0.75f, s, spec)
        val h = (if (near) 1.5f else 1.25f) + 0.55f * rnd(i, 32f)
        summit(p, 0f, 1.25f + 0.3f * rnd(i, 33f), 1.25f + 0.3f * rnd(i, 34f), h, 0.5f, rock = if (near) 0xFF8C9AAA else 0xFFA0AFC0)
    }
}

/** At night a city's lights warm the bottom of the sky. */
internal fun DrawScope.drawCityGlow(spec: SceneSpec) {
    val setting = spec.landmark.setting
    if (spec.isDay || (setting != Setting.CITY && setting != Setting.ULAANBAATAR)) return
    drawRect(
        Brush.verticalGradient(
            listOf(Color.Transparent, Color(0x33FF9E4A), Color(0x22FF9E4A)),
            startY = size.height * 0.45f,
            endY = size.height * 0.75f,
        ),
    )
}

/** Standing on the far hill: a distant city, a camp of gers, or farms. */
internal fun DrawScope.drawFarLayer(spec: SceneSpec, t: Float) {
    when (spec.landmark.setting) {
        Setting.CITY -> {
            distantCity(spec, apartments = false)
            cityBackdrop(spec)
        }
        Setting.ULAANBAATAR -> {
            distantCity(spec, apartments = true)
            // Its smoke would run behind the forecast widget's rows.
            if (spec.showBuilding) powerStation(spec, t)
        }
        Setting.STEPPE -> {
            larches(spec)
            distantGers(spec, t)
        }
        Setting.COUNTRYSIDE -> distantFarms(spec)
        Setting.WILD -> Unit
    }
}

/** On the near hill: trees, a herd, or a cairn. */
internal fun DrawScope.drawMidLayer(spec: SceneSpec, t: Float) {
    when (spec.landmark.setting) {
        Setting.CITY, Setting.ULAANBAATAR -> treeRow(spec, count = 9, scale = 0.42f, haze = 0.25f)
        Setting.COUNTRYSIDE -> treeRow(spec, count = 7, scale = 0.5f, haze = 0.2f)
        Setting.STEPPE -> {
            herd(spec, t)
            ovoo(spec)
        }
        Setting.WILD -> Unit
    }
}

/** On the ground in front: texture everywhere, then the street or track and its life. */
internal fun DrawScope.drawGroundDetail(spec: SceneSpec) {
    val (_, _, ground) = landColors(spec)
    val unit = min(size.width, size.height)
    // Soft patches of lighter and darker ground, so it isn't one flat color.
    for (i in 0 until 9) {
        val x = rnd(i, 3f) * size.width
        val y = size.height * (0.88f + 0.1f * rnd(i, 4f))
        val w = unit * (0.18f + 0.2f * rnd(i, 5f))
        val c = if (i % 2 == 0) lerp(ground, Color.White, 0.12f) else lerp(ground, Color.Black, 0.07f)
        drawOval(c.copy(alpha = 0.6f), Offset(x - w / 2, y - w * 0.06f), Size(w, w * 0.12f))
    }
}

/** Things in front of the building's hill: streets, lamps, horses, grass. */
internal fun DrawScope.drawForeground(spec: SceneSpec, t: Float) {
    if (!spec.showBuilding) {
        grass(spec, clear = null)
        return
    }
    val s = min(size.width, size.height) * 0.1f
    val (left, right) = spec.landmark.reach
    val cx = size.width * spec.buildingX
    val clear = (cx - (left + 0.3f) * s)..(cx + (right + 0.3f) * s)
    when (spec.landmark.setting) {
        Setting.CITY, Setting.ULAANBAATAR -> {
            if (!spec.landmark.waterfront) {
                street(spec, t)
                lamps(spec, clear)
            }
            // The bay and the Huangpu fill the whole front, so trees would stand in the water;
            // Amsterdam's canal is a strip with a grassy bank in front, where they belong.
            if (spec.landmark !in onWater && spec.landmark !in onSand) frontTrees(spec, clear)
        }
        Setting.STEPPE -> {
            track(spec)
            horses(spec, clear, t)
            grass(spec, clear)
        }
        Setting.COUNTRYSIDE -> {
            fence(spec, clear)
            frontTrees(spec, clear)
            grass(spec, clear)
        }
        Setting.WILD -> if (spec.landmark !in onWater && spec.landmark !in onSand) grass(spec, clear)
    }
}

/** A few birds crossing the sky on fair days. */
internal fun DrawScope.drawBirds(spec: SceneSpec, t: Float) {
    if (!spec.isDay || spec.condition !in setOf(Condition.CLEAR, Condition.PARTLY_CLOUDY, Condition.CLOUDY)) return
    val unit = min(size.width, size.height)
    val color = tone(0xFF2E3440, spec).copy(alpha = 0.75f)
    for (i in 0 until 5) {
        val x = (fr(rnd(i, 6f) + t * (0.6f + 0.2f * (i % 3))) * 1.3f - 0.15f) * size.width
        val y = size.height * (0.5f + 0.08f * rnd(i, 7f)) + sin(2 * PI.toFloat() * (t * 3 + i * 0.3f)) * unit * 0.01f
        val w = unit * (0.016f + 0.008f * rnd(i, 8f))
        val flap = sin(2 * PI.toFloat() * (t * 40 + i * 0.27f)) * w * 0.45f
        val wing = Path().apply {
            moveTo(x - w, y - flap)
            quadraticTo(x - w * 0.4f, y - w * 0.35f - flap * 0.3f, x, y)
            quadraticTo(x + w * 0.4f, y - w * 0.35f - flap * 0.3f, x + w, y - flap)
        }
        drawPath(wing, color, style = Stroke(unit * 0.004f, cap = StrokeCap.Round))
    }
}

// ---- Distant things ----

private fun DrawScope.distantCity(spec: SceneSpec, apartments: Boolean) {
    val s = min(size.width, size.height) * 0.1f
    val wall = tone(if (apartments) 0xFF8C8F96 else 0xFF7D8794, spec, 0.62f)
    val wallShade = tone(if (apartments) 0xFF7A7D84 else 0xFF6C7683, spec, 0.55f)
    var x = -0.2f * s
    var i = 0
    while (x < size.width) {
        val w = s * if (apartments) 0.55f + 0.35f * rnd(i, 9f) else 0.3f + 0.3f * rnd(i, 9f)
        // Mostly low and mid-rise, with the odd tower.
        val tall = !apartments && rnd(i, 11f) > 0.82f
        val h = s * when {
            apartments -> 0.35f + 0.35f * rnd(i, 10f)
            tall -> 0.9f + 0.4f * rnd(i, 10f)
            else -> 0.2f + 0.45f * rnd(i, 10f)
        }
        val foot = hillY(FarHill, x + w / 2) + s * 0.15f
        val c = if (i % 3 == 1) wallShade else wall
        drawRect(c, Offset(x, foot - h), Size(w, h + s * 0.5f))
        if (!spec.isDay) {
            // A scatter of lit windows.
            val cols = (w / (s * 0.12f)).toInt().coerceAtLeast(1)
            val rows = (h / (s * 0.14f)).toInt().coerceAtLeast(1)
            for (cI in 0 until cols) for (r in 0 until rows) {
                if (rnd(i * 31 + cI * 7 + r, 12f) < 0.3f) {
                    drawRect(
                        Lamp.copy(alpha = 0.7f),
                        Offset(x + (cI + 0.3f) * w / cols, foot - h + (r + 0.3f) * h / rows),
                        Size(s * 0.04f, s * 0.04f),
                    )
                }
            }
        } else if (tall) {
            // Glass catching the light on tall towers.
            drawRect(Color.White.copy(alpha = 0.12f), Offset(x + w * 0.1f, foot - h), Size(w * 0.25f, h))
        }
        x += w + s * (0.02f + if (rnd(i, 13f) > 0.75f) 0.5f else 0.06f)
        i++
    }
}

/** Ulaanbaatar's power stations on the western edge, with steam and smoke in the cold. */
private fun DrawScope.powerStation(spec: SceneSpec, t: Float) {
    val s = min(size.width, size.height) * 0.1f
    val stack = tone(0xFFB8B4AC, spec, 0.4f)
    val band = tone(0xFFB5452B, spec, 0.4f)
    val cx = if (spec.buildingX < 0.5f) size.width * 0.86f else size.width * 0.12f
    listOf(-0.35f, 0.05f, 0.4f).forEachIndexed { k, dx ->
        val x = cx + dx * s
        val foot = hillY(FarHill, x) + s * 0.1f
        val h = s * (1.5f + 0.25f * k)
        drawRect(stack, Offset(x - s * 0.06f, foot - h), Size(s * 0.12f, h))
        drawRect(band, Offset(x - s * 0.06f, foot - h + s * 0.05f), Size(s * 0.12f, s * 0.08f))
        if (spec.band <= TempBand.COOL) {
            for (j in 0 until 7) {
                val rise = fr(t * 4 + j / 7f + k * 0.13f)
                val p = Offset(x + rise * s * 1.4f, foot - h - rise * s * 1.0f)
                val smoke = if (spec.isDay) Color(0xFFE8E6E2) else Color(0xFF6F7585)
                drawCircle(smoke.copy(alpha = 0.45f * (1 - rise)), s * (0.1f + rise * 0.3f), p)
            }
        }
    }
}

/** Siberian larches on the far hill, as on the forest steppe north of Ulaanbaatar. */
private fun DrawScope.larches(spec: SceneSpec) {
    val s = min(size.width, size.height) * 0.1f
    // Larches drop their needles: gold in autumn, bare grey in winter.
    val needles = when {
        snowy(spec) -> tone(0xFF5E6A63, spec, 0.35f)
        spec.band == TempBand.COLD -> tone(0xFF7A746A, spec, 0.35f)
        spec.band == TempBand.COOL -> tone(0xFFC8A23A, spec, 0.35f)
        else -> tone(0xFF3F6B45, spec, 0.35f)
    }
    val snow = tone(0xFFF2F6FA, spec, 0.3f)
    // Two stands, at the sides, so the middle stays open steppe.
    listOf(0.04f to 0.2f, 0.72f to 0.9f).forEachIndexed { stand, (from, to) ->
        for (i in 0 until 7) {
            val x = size.width * (from + (to - from) * rnd(i + stand * 10, 14f))
            val foot = hillY(FarHill, x) + s * 0.08f
            val h = s * (0.35f + 0.2f * rnd(i + stand * 10, 15f))
            val tree = Path().apply {
                moveTo(x, foot - h)
                lineTo(x - h * 0.28f, foot)
                lineTo(x + h * 0.28f, foot)
                close()
            }
            drawPath(tree, needles)
            if (snowy(spec)) drawPath(Path().apply {
                moveTo(x, foot - h)
                lineTo(x - h * 0.12f, foot - h * 0.55f)
                lineTo(x + h * 0.12f, foot - h * 0.55f)
                close()
            }, snow)
        }
    }
}

/** A family camp of two or three gers far off, with stove smoke when it's cold. */
private fun DrawScope.distantGers(spec: SceneSpec, t: Float) {
    val s = min(size.width, size.height) * 0.1f
    val felt = tone(0xFFF5F1E6, spec, 0.3f)
    val shade = tone(0xFFD8D2C4, spec, 0.3f)
    val baseX = if (spec.buildingX < 0.5f) 0.62f else 0.18f
    listOf(0f, 0.55f, 1.05f).forEachIndexed { k, dx ->
        val x = size.width * baseX + dx * s
        val foot = hillY(FarHill, x) + s * 0.05f
        val r = s * (0.22f - 0.03f * k)
        drawRect(felt, Offset(x - r, foot - r * 0.55f), Size(r * 2, r * 0.55f))
        drawPath(Path().apply {
            moveTo(x - r * 1.05f, foot - r * 0.5f)
            quadraticTo(x, foot - r * 1.15f, x + r * 1.05f, foot - r * 0.5f)
            close()
        }, shade)
        if (!spec.isDay) drawRect(Lamp, Offset(x - r * 0.15f, foot - r * 0.4f), Size(r * 0.3f, r * 0.4f))
        if (spec.band <= TempBand.COOL) {
            for (j in 0 until 4) {
                val rise = fr(t * 5 + j / 4f + k * 0.3f)
                drawCircle(
                    Color.White.copy(alpha = 0.3f * (1 - rise)),
                    r * (0.15f + rise * 0.35f),
                    Offset(x + rise * r, foot - r * (1.1f + rise * 1.6f)),
                )
            }
        }
    }
}

private fun DrawScope.distantFarms(spec: SceneSpec) {
    val s = min(size.width, size.height) * 0.1f
    val wall = tone(0xFFE8DFCF, spec, 0.4f)
    val roof = tone(0xFF9C5B45, spec, 0.4f)
    listOf(0.58f, 0.9f).forEach { fx ->
        val x = size.width * fx
        val foot = hillY(FarHill, x) + s * 0.05f
        drawRect(wall, Offset(x - s * 0.22f, foot - s * 0.2f), Size(s * 0.44f, s * 0.2f))
        drawPath(Path().apply {
            moveTo(x - s * 0.27f, foot - s * 0.2f)
            lineTo(x, foot - s * 0.38f)
            lineTo(x + s * 0.27f, foot - s * 0.2f)
            close()
        }, roof)
    }
    treeRow(spec, count = 6, scale = 0.3f, haze = 0.45f, hill = FarHill)
}

// ---- Trees ----

private enum class TreeKind { BROADLEAF, CONIFER, PALM }

private fun treeKindFor(spec: SceneSpec, i: Int): TreeKind = when {
    spec.landmark == Landmark.PALMS || spec.landmark == Landmark.BURJ_KHALIFA -> TreeKind.PALM
    // Evergreens carry the winter picture; in summer they mix in among the broadleaves.
    snowy(spec) || spec.band == TempBand.COLD -> if (i % 3 == 0) TreeKind.BROADLEAF else TreeKind.CONIFER
    else -> if (i % 4 == 0) TreeKind.CONIFER else TreeKind.BROADLEAF
}

private fun DrawScope.treeRow(spec: SceneSpec, count: Int, scale: Float, haze: Float, hill: Hill = NearHill) {
    val s = min(size.width, size.height) * 0.1f
    for (i in 0 until count) {
        val x = size.width * ((i + 0.2f + 0.6f * rnd(i, 16f)) / count)
        val foot = hillY(hill, x) + s * 0.12f * scale
        tree(spec, treeKindFor(spec, i), x, foot, s * scale * (0.8f + 0.4f * rnd(i, 17f)), haze, i)
    }
}

private fun DrawScope.frontTrees(spec: SceneSpec, clear: ClosedFloatingPointRange<Float>) {
    val s = min(size.width, size.height) * 0.1f
    listOf(0.04f, 0.6f, 0.95f, 0.78f).forEachIndexed { i, fx ->
        val x = size.width * fx
        if (abs(x - clear.start) < s * 0.4f || x in clear || abs(x - clear.endInclusive) < s * 0.4f) return@forEachIndexed
        tree(spec, treeKindFor(spec, i + 1), x, size.height * 0.915f, s * (0.95f + 0.2f * rnd(i, 18f)), 0f, i + 20)
    }
}

/** One tree of [h] height standing at ([x], [foot]), in the season's colors. */
private fun DrawScope.tree(spec: SceneSpec, kind: TreeKind, x: Float, foot: Float, h: Float, haze: Float, seed: Int) {
    val trunk = tone(0xFF5B4636, spec, haze)
    val snow = tone(0xFFF4F7FA, spec, haze * 0.6f)
    when (kind) {
        TreeKind.CONIFER -> {
            val needles = tone(if (spec.band == TempBand.HOT) 0xFF4E6B3E else 0xFF2F5A3C, spec, haze)
            drawRect(trunk, Offset(x - h * 0.04f, foot - h * 0.2f), Size(h * 0.08f, h * 0.2f))
            for (k in 0 until 3) {
                val top = foot - h * (1f - k * 0.22f)
                val bottom = foot - h * (0.12f + (2 - k) * 0.16f)
                val half = h * (0.18f + k * 0.07f)
                drawPath(Path().apply {
                    moveTo(x, top)
                    lineTo(x - half, bottom)
                    lineTo(x + half, bottom)
                    close()
                }, needles)
                if (snowy(spec)) drawPath(Path().apply {
                    moveTo(x, top)
                    lineTo(x - half * 0.45f, top + (bottom - top) * 0.45f)
                    lineTo(x + half * 0.45f, top + (bottom - top) * 0.45f)
                    close()
                }, snow)
            }
        }
        TreeKind.BROADLEAF -> {
            drawLine(trunk, Offset(x, foot), Offset(x, foot - h * 0.55f), h * 0.07f, StrokeCap.Round)
            val leaves: Long? = when {
                snowy(spec) || spec.band == TempBand.COLD -> null
                spec.band == TempBand.COOL -> if (seed % 2 == 0) 0xFFD98B2B else 0xFFC9A43A
                spec.band == TempBand.MILD -> 0xFF7FAE4E
                spec.band == TempBand.HOT -> 0xFF7B8C46
                else -> 0xFF4E8A3E
            }
            if (leaves == null) {
                // Bare branches in winter, with snow along them when it lies.
                val branch = tone(0xFF5B4636, spec, haze)
                listOf(-1f, 1f).forEach { side ->
                    drawLine(branch, Offset(x, foot - h * 0.45f), Offset(x + side * h * 0.22f, foot - h * 0.8f), h * 0.035f, StrokeCap.Round)
                    drawLine(branch, Offset(x, foot - h * 0.62f), Offset(x + side * h * 0.12f, foot - h * 0.92f), h * 0.03f, StrokeCap.Round)
                }
                if (snowy(spec)) drawCircle(snow.copy(alpha = 0.7f), h * 0.07f, Offset(x - h * 0.15f, foot - h * 0.74f))
            } else {
                val c = tone(leaves, spec, haze)
                val light = lerp(c, Color.White, 0.15f)
                drawCircle(c, h * 0.26f, Offset(x, foot - h * 0.68f))
                drawCircle(c, h * 0.2f, Offset(x - h * 0.18f, foot - h * 0.55f))
                drawCircle(c, h * 0.2f, Offset(x + h * 0.18f, foot - h * 0.56f))
                drawCircle(light, h * 0.12f, Offset(x - h * 0.07f, foot - h * 0.78f))
            }
        }
        TreeKind.PALM -> {
            val frond = tone(0xFF3F7A45, spec, haze)
            val top = Offset(x + h * 0.12f, foot - h)
            drawPath(Path().apply {
                moveTo(x, foot)
                quadraticTo(x + h * 0.02f, foot - h * 0.6f, top.x, top.y)
            }, trunk, style = Stroke(h * 0.06f, cap = StrokeCap.Round))
            for (k in 0 until 6) {
                val a = PI.toFloat() * (0.1f + k * 0.16f)
                val end = top + Offset(-kotlin.math.cos(a) * h * 0.42f, -sin(a) * h * 0.18f + h * 0.12f)
                drawPath(Path().apply {
                    moveTo(top.x, top.y)
                    quadraticTo((top.x + end.x) / 2, top.y - h * 0.12f, end.x, end.y)
                }, frond, style = Stroke(h * 0.05f, cap = StrokeCap.Round))
            }
        }
    }
}

// ---- The street ----

private fun DrawScope.street(spec: SceneSpec, t: Float) {
    val s = min(size.width, size.height) * 0.1f
    val top = size.height * 0.93f
    val road = tone(if (snowy(spec)) 0xFF8E949C else 0xFF4A4E55, spec)
    val kerb = tone(0xFFB9B4A8, spec)
    drawRect(kerb, Offset(0f, top - s * 0.06f), Size(size.width, s * 0.06f))
    drawRect(road, Offset(0f, top), Size(size.width, s * 0.42f))
    val dash = tone(0xFFE8E2C8, spec).copy(alpha = 0.8f)
    var x = 0f
    while (x < size.width) {
        drawRect(dash, Offset(x, top + s * 0.2f), Size(s * 0.28f, s * 0.025f))
        x += s * 0.6f
    }
    // Traffic both ways, wrapping round at the edges.
    val bodies = listOf(0xFFC0392B, 0xFFECEFF1, 0xFF2E5C8A, 0xFFE0B04A, 0xFF3D4A3E)
    for (i in 0 until 4) {
        val leftward = i % 2 == 1
        val p = fr(rnd(i, 19f) + t * (2f + i * 0.5f))
        val carX = (if (leftward) 1 - p else p) * (size.width + s * 2) - s
        val lane = top + if (leftward) s * 0.1f else s * 0.3f
        car(spec, carX, lane, s * 0.55f, bodies[i % bodies.size], leftward)
    }
}

private fun DrawScope.car(spec: SceneSpec, x: Float, bottom: Float, len: Float, body: Long, leftward: Boolean) {
    val h = len * 0.32f
    val c = tone(body, spec)
    drawRoundRect(c, Offset(x - len / 2, bottom - h), Size(len, h * 0.62f), CornerRadius(h * 0.2f))
    drawRoundRect(c, Offset(x - len * 0.26f, bottom - h * 1.5f), Size(len * 0.52f, h * 0.6f), CornerRadius(h * 0.25f))
    val glass = if (spec.isDay) tone(0xFF9CC3DE, spec) else Color(0xFF2A3346)
    drawRect(glass, Offset(x - len * 0.2f, bottom - h * 1.38f), Size(len * 0.4f, h * 0.4f))
    val wheel = Color(0xFF1E2126)
    drawCircle(wheel, h * 0.24f, Offset(x - len * 0.3f, bottom - h * 0.36f))
    drawCircle(wheel, h * 0.24f, Offset(x + len * 0.3f, bottom - h * 0.36f))
    if (!spec.isDay || spec.condition.isOvercast) {
        val front = if (leftward) x - len / 2 else x + len / 2
        val dir = if (leftward) -1f else 1f
        drawCircle(Color(0xFFFFF2C4), h * 0.12f, Offset(front, bottom - h * 0.75f))
        val beamEnd = front + dir * len * 0.6f
        drawPath(
            Path().apply {
                moveTo(front, bottom - h * 0.75f)
                lineTo(beamEnd, bottom - h * 0.95f)
                lineTo(beamEnd, bottom - h * 0.3f)
                close()
            },
            Brush.horizontalGradient(listOf(Color(0x55FFE9A8), Color.Transparent), startX = front, endX = beamEnd),
        )
    }
}

private fun DrawScope.lamps(spec: SceneSpec, clear: ClosedFloatingPointRange<Float>) {
    val s = min(size.width, size.height) * 0.1f
    val pole = tone(0xFF3A3F47, spec)
    val foot = size.height * 0.925f
    var i = 0
    var x = s * 0.5f
    while (x < size.width) {
        if (x !in (clear.start - s * 0.2f)..(clear.endInclusive + s * 0.2f)) {
            val h = s * 1.15f
            drawLine(pole, Offset(x, foot), Offset(x, foot - h), s * 0.04f)
            drawLine(pole, Offset(x, foot - h), Offset(x + s * 0.16f, foot - h), s * 0.04f, StrokeCap.Round)
            val head = Offset(x + s * 0.16f, foot - h + s * 0.04f)
            if (!spec.isDay) {
                drawCircle(Brush.radialGradient(listOf(Lamp.copy(alpha = 0.45f), Color.Transparent), head, s * 0.6f), s * 0.6f, head)
                drawCircle(Lamp, s * 0.05f, head)
            } else {
                drawCircle(tone(0xFFDDE3EA, spec), s * 0.045f, head)
            }
        }
        x += s * 2.2f
        i++
    }
}

// ---- The steppe ----

/** Sheep and goats grazing on the near hill, away from the ger. */
private fun DrawScope.herd(spec: SceneSpec, t: Float) {
    val s = min(size.width, size.height) * 0.1f
    val center = if (spec.buildingX < 0.5f) 0.74f else 0.22f
    for (i in 0 until 14) {
        val x = size.width * (center + (rnd(i, 20f) - 0.5f) * 0.32f)
        val foot = hillY(NearHill, x) + s * (0.1f + 0.25f * rnd(i, 21f))
        val r = s * 0.1f
        val goat = i % 4 == 3
        val wool = tone(if (goat) 0xFF8A6E55 else 0xFFF1EDE3, spec, 0.12f)
        val dark = tone(0xFF2C2622, spec, 0.12f)
        val facing = if (i % 2 == 0) 1f else -1f
        // Grazing: the head dips now and then.
        val dip = if (fr(t * 3 + rnd(i, 22f)) < 0.5f) r * 0.25f else 0f
        drawLine(dark, Offset(x - r * 0.5f, foot - r * 0.3f), Offset(x - r * 0.5f, foot), r * 0.18f)
        drawLine(dark, Offset(x + r * 0.5f, foot - r * 0.3f), Offset(x + r * 0.5f, foot), r * 0.18f)
        drawOval(wool, Offset(x - r, foot - r * 1.05f), Size(r * 2, r * 0.85f))
        drawOval(dark, Offset(x + facing * r * 0.85f - r * 0.22f, foot - r * 1.05f + dip), Size(r * 0.44f, r * 0.38f))
    }
}

/** An ovoo: a cairn of stones with a pole and blue silk scarves, on the hilltop. */
private fun DrawScope.ovoo(spec: SceneSpec) {
    val s = min(size.width, size.height) * 0.1f
    val x = size.width * if (spec.buildingX < 0.5f) 0.95f else 0.05f
    val foot = hillY(NearHill, x) + s * 0.08f
    val stone = tone(0xFF8C877F, spec, 0.1f)
    val stoneDark = tone(0xFF6E6A63, spec, 0.1f)
    drawPath(Path().apply {
        moveTo(x - s * 0.32f, foot)
        quadraticTo(x - s * 0.18f, foot - s * 0.38f, x, foot - s * 0.42f)
        quadraticTo(x + s * 0.18f, foot - s * 0.38f, x + s * 0.32f, foot)
        close()
    }, stone)
    for (k in 0 until 5) drawCircle(stoneDark, s * 0.04f, Offset(x + (k - 2) * s * 0.1f, foot - s * (0.08f + 0.06f * (k % 2))))
    val pole = tone(0xFF5B4636, spec, 0.1f)
    drawLine(pole, Offset(x, foot - s * 0.4f), Offset(x, foot - s * 0.95f), s * 0.03f)
    val khadag = tone(0xFF3E7CC9, spec, 0.05f)
    for (k in 0 until 3) {
        val y = foot - s * (0.88f - k * 0.08f)
        drawLine(khadag, Offset(x, y), Offset(x + s * (0.2f + 0.05f * k), y + s * 0.12f), s * 0.035f, StrokeCap.Round)
        drawLine(khadag, Offset(x, y), Offset(x - s * (0.18f + 0.04f * k), y + s * 0.14f), s * 0.035f, StrokeCap.Round)
    }
}

/** A dirt track winding in from the front toward the building. */
private fun DrawScope.track(spec: SceneSpec) {
    val s = min(size.width, size.height) * 0.1f
    val (_, _, ground) = landColors(spec)
    val rut = if (snowy(spec)) lerp(ground, Color(0xFF8A8F98), 0.25f) else lerp(ground, Color(0xFF7A6248), 0.35f)
    val cx = size.width * spec.buildingX
    val side = if (spec.buildingX < 0.5f) 1f else -1f
    listOf(-0.12f, 0.12f).forEach { off ->
        drawPath(Path().apply {
            moveTo(cx + side * s * 1.0f + off * s * 0.5f, size.height * 0.875f)
            quadraticTo(
                cx + side * s * 2.8f + off * s,
                size.height * 0.92f,
                cx + side * s * 2.2f + off * s * 2.5f,
                size.height * 1.02f,
            )
        }, rut, style = Stroke(s * 0.07f, cap = StrokeCap.Round))
    }
}

/** Horses at a hitching line, as outside any herder's ger. */
private fun DrawScope.horses(spec: SceneSpec, clear: ClosedFloatingPointRange<Float>, t: Float) {
    val s = min(size.width, size.height) * 0.1f
    val foot = size.height * 0.9f
    // Beyond the building on the open side.
    val startX = if (spec.buildingX < 0.5f) clear.endInclusive + s * 0.9f else clear.start - s * 3.2f
    if (startX < s * 0.3f || startX + s * 2.6f > size.width) return
    val post = tone(0xFF6B5139, spec)
    drawLine(post, Offset(startX - s * 0.2f, foot), Offset(startX - s * 0.2f, foot - s * 0.75f), s * 0.05f)
    drawLine(post, Offset(startX + s * 2.5f, foot), Offset(startX + s * 2.5f, foot - s * 0.75f), s * 0.05f)
    drawLine(post, Offset(startX - s * 0.2f, foot - s * 0.7f), Offset(startX + s * 2.5f, foot - s * 0.7f), s * 0.025f)
    val coats = listOf(0xFF7A4B2A, 0xFFE9E3D6, 0xFF2E2622)
    coats.forEachIndexed { i, coat ->
        horse(spec, startX + s * (0.35f + i * 0.85f), foot + s * 0.04f * i, s * 0.85f, coat, facing = -1f, swish = sin(2 * PI.toFloat() * (t * 6 + i * 0.4f)))
    }
}

/** A Mongolian horse: stocky, short-legged, with a thick mane, [len] long from chest to rump. */
private fun DrawScope.horse(spec: SceneSpec, x: Float, foot: Float, len: Float, coat: Long, facing: Float, swish: Float) {
    val c = tone(coat, spec)
    val dark = lerp(c, Color.Black, 0.35f)
    val leg = len * 0.38f
    val bodyTop = foot - leg - len * 0.34f
    fun fx(dx: Float) = x + facing * dx * len
    // Legs: far pair darker.
    listOf(-0.32f to dark, 0.28f to dark, -0.24f to c, 0.36f to c).forEach { (dx, col) ->
        drawLine(col, Offset(fx(dx), foot - leg - len * 0.02f), Offset(fx(dx), foot), len * 0.07f, StrokeCap.Round)
    }
    drawOval(c, Offset(x - len * 0.48f, bodyTop), Size(len * 0.96f, len * 0.38f))
    // Neck and head, lowered toward the post.
    drawPath(Path().apply {
        moveTo(fx(0.3f), bodyTop + len * 0.08f)
        lineTo(fx(0.55f), bodyTop - len * 0.2f)
        lineTo(fx(0.72f), bodyTop - len * 0.12f)
        lineTo(fx(0.78f), bodyTop + len * 0.05f)
        lineTo(fx(0.64f), bodyTop + len * 0.08f)
        lineTo(fx(0.44f), bodyTop + len * 0.26f)
        close()
    }, c)
    drawLine(dark, Offset(fx(0.32f), bodyTop + len * 0.02f), Offset(fx(0.56f), bodyTop - len * 0.2f), len * 0.07f, StrokeCap.Round)
    // Tail, swishing.
    drawPath(Path().apply {
        moveTo(fx(-0.46f), bodyTop + len * 0.08f)
        quadraticTo(fx(-0.62f - 0.04f * swish), bodyTop + len * 0.25f, fx(-0.56f - 0.06f * swish), bodyTop + len * 0.52f)
    }, dark, style = Stroke(len * 0.07f, cap = StrokeCap.Round))
}

/** Grass tufts and summer flowers, or snow drifts in winter. */
private fun DrawScope.grass(spec: SceneSpec, clear: ClosedFloatingPointRange<Float>?) {
    val s = min(size.width, size.height) * 0.1f
    val (_, _, ground) = landColors(spec)
    if (snowy(spec)) {
        val drift = lerp(ground, Color.White, 0.5f)
        val shadow = lerp(ground, Color(0xFF8DA3BE), 0.25f)
        for (i in 0 until 6) {
            val x = rnd(i, 23f) * size.width
            val y = size.height * (0.9f + 0.08f * rnd(i, 24f))
            val w = s * (0.6f + 0.6f * rnd(i, 25f))
            drawOval(shadow, Offset(x - w / 2, y - s * 0.03f), Size(w, s * 0.12f))
            drawOval(drift, Offset(x - w / 2, y - s * 0.08f), Size(w * 0.9f, s * 0.12f))
        }
        return
    }
    val blade = when (spec.band) {
        TempBand.COLD, TempBand.COOL, TempBand.HOT -> lerp(ground, Color(0xFF8A6E3E), 0.45f)
        else -> lerp(ground, Color(0xFF2F5A2A), 0.45f)
    }
    val flowers = spec.band == TempBand.MILD || spec.band == TempBand.WARM
    // Steppe flowers: edelweiss white, pasque purple, buttercup yellow, poppy orange.
    val petals = listOf(0xFFF5F3EA, 0xFF9B7BD0, 0xFFF2C230, 0xFFE8783A)
    for (i in 0 until 26) {
        val x = rnd(i, 26f) * size.width
        val y = size.height * (0.885f + 0.1f * rnd(i, 27f))
        if (clear != null && x in clear && y < size.height * 0.9f) continue
        val h = s * (0.12f + 0.1f * rnd(i, 28f))
        for (k in -1..1) {
            drawLine(blade, Offset(x, y), Offset(x + k * h * 0.4f, y - h * (1f - 0.2f * abs(k))), s * 0.02f, StrokeCap.Round)
        }
        if (flowers && i % 3 == 0) {
            drawCircle(tone(petals[i % petals.size], spec), s * 0.04f, Offset(x + h * 0.1f, y - h * 1.05f))
        }
    }
}

/** A low wooden fence along the fields. */
private fun DrawScope.fence(spec: SceneSpec, clear: ClosedFloatingPointRange<Float>) {
    val s = min(size.width, size.height) * 0.1f
    val wood = tone(0xFF8A6A4A, spec)
    val foot = size.height * 0.93f
    var x = 0f
    while (x <= size.width) {
        if (x !in clear) drawLine(wood, Offset(x, foot), Offset(x, foot - s * 0.35f), s * 0.04f)
        x += s * 0.45f
    }
    listOf(0.12f, 0.27f).forEach { h ->
        if (clear.start > 0) drawLine(wood, Offset(0f, foot - s * h), Offset(clear.start, foot - s * h), s * 0.03f)
        if (clear.endInclusive < size.width) drawLine(wood, Offset(clear.endInclusive, foot - s * h), Offset(size.width, foot - s * h), s * 0.03f)
    }
}

// ---- Skylines of particular cities, standing on the far hill in front of the generic one ----

/** A city's own skyline: buildings you'd recognise on its horizon. */
private fun DrawScope.cityBackdrop(spec: SceneSpec) {
    when (spec.landmark) {
        Landmark.SAINT_BASILS -> moscowSkyline(spec)
        Landmark.TEMPLE_OF_HEAVEN -> beijingSkyline(spec)
        else -> Unit
    }
}

/** Moscow: Moscow State University's tower on the Sparrow Hills, and the glass towers of Moscow City. */
private fun DrawScope.moscowSkyline(spec: SceneSpec) {
    val s = min(size.width, size.height) * 0.1f
    val stone = tone(0xFFB9B0A0, spec, 0.5f)
    val stoneShade = tone(0xFF9F9686, spec, 0.5f)
    val glass = tone(0xFF6F8FB0, spec, 0.45f)
    val glassLight = tone(0xFF9DB7D0, spec, 0.45f)
    // MSU: wings, stepped central tower, spire and star.
    // Between the Spasskaya Tower and the Kremlin's domes in the home picture, so neither hides it.
    val mx = size.width * 0.57f
    val foot = hillY(FarHill, mx) + s * 0.15f
    fun r(x0: Float, y0: Float, x1: Float, y1: Float, c: Color) =
        drawRect(c, Offset(mx + x0 * s, foot - y1 * s), Size((x1 - x0) * s, (y1 - y0) * s))
    r(-1.1f, 0f, 1.1f, 0.45f, stoneShade)
    r(-0.6f, 0f, 0.6f, 0.8f, stone)
    r(-0.38f, 0.8f, 0.38f, 1.25f, stone)
    r(-0.26f, 1.25f, 0.26f, 1.55f, stoneShade)
    r(-0.16f, 1.55f, 0.16f, 1.75f, stone)
    drawPath(Path().apply {
        moveTo(mx - 0.06f * s, foot - 1.75f * s); lineTo(mx + 0.06f * s, foot - 1.75f * s); lineTo(mx, foot - 2.35f * s); close()
    }, stoneShade)
    drawCircle(tone(0xFFD9A93A, spec, 0.4f), 0.05f * s, Offset(mx, foot - 2.4f * s))
    // Moscow City: a cluster of glass towers of different heights, one with a slanted top.
    val cx = size.width * 0.82f
    val cfoot = hillY(FarHill, cx) + s * 0.15f
    listOf(-0.55f to 1.5f, -0.25f to 2.3f, 0.05f to 1.9f, 0.32f to 2.6f, 0.6f to 1.6f).forEachIndexed { i, (dx, h) ->
        val w = 0.24f * s
        val x0 = cx + dx * s
        drawRect(if (i % 2 == 0) glass else glassLight, Offset(x0, cfoot - h * s), Size(w, h * s + s * 0.5f))
        if (!spec.isDay) {
            for (k in 0 until (h * 5).toInt()) {
                if (rnd(i * 17 + k, 3f) < 0.5f) drawRect(Color(0xFFFFC56B).copy(alpha = 0.6f), Offset(x0 + w * 0.2f, cfoot - h * s + k * s * 0.2f), Size(w * 0.6f, s * 0.04f))
            }
        }
    }
    drawPath(Path().apply {
        moveTo(cx + 0.32f * s, cfoot - 2.6f * s); lineTo(cx + 0.56f * s, cfoot - 2.6f * s); lineTo(cx + 0.56f * s, cfoot - 2.85f * s); close()
    }, glassLight)
}

/**
 * Beijing's CBD: China World Trade Center Tower III, the CCTV Headquarters' leaning loop,
 * and the CITIC Tower, narrow-waisted like a ritual vessel.
 */
private fun DrawScope.beijingSkyline(spec: SceneSpec) {
    val s = min(size.width, size.height) * 0.1f
    val glass = tone(0xFF7E93A8, spec, 0.5f)
    val glassDark = tone(0xFF63778C, spec, 0.5f)
    val steel = tone(0xFF8A8F96, spec, 0.5f)
    fun at(fx: Float) = size.width * fx to hillY(FarHill, size.width * fx) + s * 0.15f
    fun poly(c: Color, vararg pts: Pair<Float, Float>) = drawPath(Path().apply {
        pts.forEachIndexed { i, (x, y) -> if (i == 0) moveTo(x, y) else lineTo(x, y) }
        close()
    }, c)
    // China World Trade Center Tower III: slim, slightly tapering, with a flared crown.
    run {
        val (x, f) = at(0.6f)
        poly(glass, x - 0.22f * s to f + s, x + 0.22f * s to f + s, x + 0.17f * s to f - 2.9f * s, x - 0.17f * s to f - 2.9f * s)
        poly(glassDark, x - 0.17f * s to f - 2.9f * s, x + 0.17f * s to f - 2.9f * s, x + 0.24f * s to f - 3.1f * s, x - 0.24f * s to f - 3.1f * s)
        litFloors(spec, x - 0.15f * s, f, 0.3f * s, 2.8f * s, seed = 1)
    }
    // CCTV Headquarters: two leaning towers joined by a base and by an overhang at the top.
    run {
        val (x, f) = at(0.76f)
        drawRect(steel, Offset(x - 0.5f * s, f - 0.45f * s), Size(1.15f * s, 0.45f * s + s))
        poly(steel, x - 0.5f * s to f - 0.45f * s, x - 0.12f * s to f - 0.45f * s, x + 0.08f * s to f - 1.9f * s, x - 0.3f * s to f - 1.9f * s)
        poly(steel, x + 0.3f * s to f - 0.45f * s, x + 0.65f * s to f - 0.45f * s, x + 0.55f * s to f - 1.9f * s, x + 0.2f * s to f - 1.9f * s)
        poly(steel, x - 0.3f * s to f - 1.9f * s, x + 0.55f * s to f - 1.9f * s, x + 0.55f * s to f - 2.25f * s, x - 0.3f * s to f - 2.25f * s)
        poly(glassDark, x - 0.3f * s to f - 1.9f * s, x + 0.08f * s to f - 1.9f * s, x + 0.08f * s to f - 1.97f * s, x - 0.3f * s to f - 1.97f * s)
    }
    // CITIC Tower: wider at the foot and the crown, narrower at the waist.
    run {
        val (x, f) = at(0.9f)
        val h = 3.3f * s
        drawPath(Path().apply {
            moveTo(x - 0.3f * s, f + s)
            lineTo(x - 0.3f * s, f)
            quadraticTo(x - 0.16f * s, f - h * 0.55f, x - 0.27f * s, f - h)
            lineTo(x + 0.27f * s, f - h)
            quadraticTo(x + 0.16f * s, f - h * 0.55f, x + 0.3f * s, f)
            lineTo(x + 0.3f * s, f + s)
            close()
        }, glass)
        litFloors(spec, x - 0.17f * s, f, 0.34f * s, h * 0.95f, seed = 2)
    }
}

/** Rows of lit windows on a distant tower at night. */
private fun DrawScope.litFloors(spec: SceneSpec, x: Float, foot: Float, w: Float, h: Float, seed: Int) {
    if (spec.isDay) return
    val s = min(size.width, size.height) * 0.1f
    var k = 0
    var y = foot - s * 0.2f
    while (y > foot - h) {
        if (rnd(seed * 53 + k, 3f) < 0.55f) drawRect(Color(0xFFFFC56B).copy(alpha = 0.6f), Offset(x, y), Size(w, s * 0.04f))
        y -= s * 0.2f
        k++
    }
}

