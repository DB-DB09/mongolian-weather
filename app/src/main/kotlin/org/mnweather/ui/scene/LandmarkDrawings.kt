package org.mnweather.ui.scene

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import org.mnweather.data.Landmark
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.sin
import kotlin.math.min

/**
 * City and country buildings for the weather picture, drawn in code like the ger.
 * Coordinates are in building units: x from the building's centre, y up from the ground.
 * Colors darken at night and grey under cloud, the same way the hills do, while windows
 * and floodlit parts glow at night.
 */
internal fun DrawScope.drawLandmark(spec: SceneSpec, t: Float) {
    val p = Pen(size.width * spec.buildingX, size.height * 0.86f, min(size.width, size.height) * 0.1f, spec)
    when (spec.landmark) {
        Landmark.GER -> Unit // drawn by drawGer, which also adds stove smoke
        Landmark.TEMPLE_OF_HEAVEN -> templeOfHeaven(p)
        Landmark.PAGODA -> pagoda(p)
        Landmark.LUJIAZUI -> lujiazui(p)
        Landmark.SAINT_BASILS -> redSquare(p)
        Landmark.ONION_DOMES -> onionDomeChurch(p)
        Landmark.BAYTEREK -> bayterek(p)
        Landmark.COLOSSEUM -> colosseum(p)
        Landmark.BIG_BEN -> bigBen(p)
        Landmark.EIFFEL_TOWER -> eiffelTower(p)
        Landmark.STATUE_OF_LIBERTY -> statueOfLiberty(p)
        Landmark.GOLDEN_GATE -> goldenGate(p)
        Landmark.CAPITOL -> capitol(p)
        Landmark.SPACE_NEEDLE -> spaceNeedle(p)
        Landmark.GATEWAY_ARCH -> gatewayArch(p)
        Landmark.WILLIS_TOWER -> willisTower(p)
        Landmark.PALMS -> palms(p)
        Landmark.SKYLINE -> skyline(p)
        Landmark.TOKYO_TOWER -> tokyoTower(p)
        Landmark.TORII -> toriiAndFuji(p)
        Landmark.N_SEOUL_TOWER -> nSeoulTower(p)
        Landmark.KOREAN_PALACE_GATE -> koreanPalaceGate(p)
        Landmark.MOSQUE -> mosque(p)
        Landmark.BURJ_KHALIFA -> burjKhalifa(p)
        Landmark.BRANDENBURG_GATE -> brandenburgGate(p)
        Landmark.SAGRADA_FAMILIA -> sagradaFamilia(p)
        Landmark.CANAL_HOUSES -> canalHouses(p)
        Landmark.WINDMILL -> windmill(p, t)
        Landmark.ZAISAN -> zaisan(p)
        Landmark.GANDAN -> gandan(p)
        Landmark.GOVERNMENT_PALACE -> governmentPalace(p)
        Landmark.BLUE_SKY_TOWER -> blueSkyTower(p)
        Landmark.MORIN_KHUUR -> morinKhuur(p)
        Landmark.ERDENE_ZUU -> erdeneZuu(p)
        Landmark.DEER_STONES -> deerStones(p)
        Landmark.CHINGGIS_STATUE -> chinggisStatue(p)
        Landmark.CHOIJIN_LAMA -> choijinLama(p)
        Landmark.BOGD_KHAN_PALACE -> bogdKhanPalace(p)
        Landmark.SUKHBAATAR_STATUE -> sukhbaatarStatue(p)
        Landmark.TURTLE_ROCK -> turtleRock(p)
        Landmark.MANZUSHIR -> manzushir(p)
        Landmark.AMARBAYASGALANT -> amarbayasgalant(p)
        Landmark.URAN_TOGOO -> uranTogoo(p)
        Landmark.TAIKHAR_ROCK -> taikharRock(p)
        Landmark.ORKHON_WATERFALL -> orkhonWaterfall(p)
        Landmark.KHUVSGUL_LAKE -> khuvsgulLake(p)
        Landmark.REINDEER_CAMP -> reindeerCamp(p)
        Landmark.FLAMING_CLIFFS -> flamingCliffs(p)
        Landmark.KHONGOR_DUNES -> khongorDunes(p)
        Landmark.TSAGAAN_SUVARGA -> tsagaanSuvarga(p)
        Landmark.SHAMBHALA -> shambhala(p)
        Landmark.ALTAI_PEAKS -> altaiPeaks(p)
        Landmark.EAGLE_HUNTER -> eagleHunter(p)
        Landmark.OTGONTENGER -> otgontenger(p)
        Landmark.BURKHAN_KHALDUN -> burkhanKhaldun(p)
        Landmark.ALTAN_OVOO -> altanOvoo(p)
        Landmark.GAZELLES -> gazelles(p)
        Landmark.TAKHI -> takhi(p)
        Landmark.HOT_SPRINGS -> hotSprings(p, t)
        Landmark.ERDENET_MINE -> erdenetMine(p)
        Landmark.LENIN_HEAD -> leninHead(p)
        Landmark.FIVE_PAGODAS -> fivePagodas(p)
        Landmark.ORDOS_MAUSOLEUM -> ordosMausoleum(p)
        Landmark.ERENHOT_DINOSAURS -> erenhotDinosaurs(p)
        Landmark.CENTRE_OF_ASIA -> centreOfAsia(p)
        Landmark.GOLDEN_ABODE -> goldenAbode(p)
        Landmark.BAIKAL -> baikal(p)
        Landmark.GREAT_WALL -> greatWall(p)
        Landmark.POTALA -> potala(p)
        Landmark.CANTON_TOWER -> cantonTower(p)
        Landmark.HONG_KONG -> hongKong(p)
        Landmark.WILD_GOOSE_PAGODA -> wildGoosePagoda(p)
        Landmark.HARBIN_SOPHIA -> harbinSophia(p)
        Landmark.TIANJIN_EYE -> tianjinEye(p)
        Landmark.PANDA -> panda(p)
        Landmark.PETER_AND_PAUL -> peterAndPaul(p)
        Landmark.KUL_SHARIF -> kulSharif(p)
        Landmark.RUSSKY_BRIDGE -> russkyBridge(p)
        Landmark.NOVOSIBIRSK_OPERA -> novosibirskOpera(p)
        Landmark.ASCENSION_CATHEDRAL -> ascensionCathedral(p)
        Landmark.YASAWI -> yasawi(p)
        Landmark.OSAKA_CASTLE -> osakaCastle(p)
        Landmark.GOLDEN_PAVILION -> goldenPavilion(p)
        Landmark.TAIPEI_101 -> taipei101(p)
        Landmark.ANGKOR_WAT -> angkorWat(p)
        Landmark.WAT_ARUN -> watArun(p)
        Landmark.PETRONAS -> petronas(p)
        Landmark.MARINA_BAY -> marinaBay(p)
        Landmark.BOROBUDUR -> borobudur(p)
        Landmark.TURTLE_TOWER -> turtleTower(p)
        Landmark.TAJ_MAHAL -> tajMahal(p)
        Landmark.BOUDHANATH -> boudhanath(p)
        Landmark.REGISTAN -> registan(p)
        Landmark.AZADI_TOWER -> azadiTower(p)
        Landmark.FLAME_TOWERS -> flameTowers(p)
        Landmark.KINGDOM_CENTRE -> kingdomCentre(p)
        Landmark.PETRA -> petra(p)
        Landmark.TOWER_BRIDGE -> towerBridge(p)
        Landmark.EDINBURGH_CASTLE -> edinburghCastle(p)
        Landmark.STONEHENGE -> stonehenge(p)
        Landmark.CLIFFS_OF_MOHER -> cliffsOfMoher(p)
        Landmark.ARC_DE_TRIOMPHE -> arcDeTriomphe(p)
        Landmark.MONT_SAINT_MICHEL -> montSaintMichel(p)
        Landmark.BELEM_TOWER -> belemTower(p)
        Landmark.LEANING_TOWER -> leaningTower(p)
        Landmark.VENICE -> venice(p)
        Landmark.MILAN_DUOMO -> milanDuomo(p)
        Landmark.ACROPOLIS -> acropolis(p)
        Landmark.SANTORINI -> santorini(p)
        Landmark.COLOGNE_CATHEDRAL -> cologneCathedral(p)
        Landmark.NEUSCHWANSTEIN -> neuschwanstein(p)
        Landmark.PRAGUE -> prague(p)
        Landmark.BUDAPEST_PARLIAMENT -> budapestParliament(p)
        Landmark.VIENNA -> vienna(p)
        Landmark.ATOMIUM -> atomium(p)
        Landmark.MATTERHORN -> matterhorn(p)
        Landmark.PALACE_OF_CULTURE -> palaceOfCulture(p)
        Landmark.GOLDEN_DOMES -> goldenDomes(p)
        Landmark.NYHAVN -> nyhavn(p)
        Landmark.STOCKHOLM_CITY_HALL -> stockholmCityHall(p)
        Landmark.HELSINKI_CATHEDRAL -> helsinkiCathedral(p)
        Landmark.FJORD -> fjord(p)
        Landmark.HALLGRIMSKIRKJA -> hallgrimskirkja(p, t)
        Landmark.PYRAMIDS -> pyramids(p)
        Landmark.KOUTOUBIA -> koutoubia(p)
        Landmark.KILIMANJARO -> kilimanjaro(p)
        Landmark.TABLE_MOUNTAIN -> tableMountain(p)
        Landmark.BAOBABS -> baobabs(p)
        Landmark.BROOKLYN_BRIDGE -> brooklynBridge(p)
        Landmark.HOLLYWOOD -> hollywood(p)
        Landmark.LAS_VEGAS -> lasVegas(p)
        Landmark.MOUNT_RUSHMORE -> mountRushmore(p)
        Landmark.MONUMENT_VALLEY -> monumentValley(p)
        Landmark.DENALI -> denali(p)
        Landmark.CN_TOWER -> cnTower(p)
        Landmark.NIAGARA -> niagara(p, t)
        Landmark.MORAINE_LAKE -> moraineLake(p)
        Landmark.ANGEL_OF_INDEPENDENCE -> angelOfIndependence(p)
        Landmark.CHICHEN_ITZA -> chichenItza(p)
        Landmark.HAVANA -> havana(p)
        Landmark.CHRIST_REDEEMER -> christRedeemer(p)
        Landmark.MACHU_PICCHU -> machuPicchu(p)
        Landmark.MOAI -> moai(p)
        Landmark.OBELISK -> obelisk(p)
        Landmark.SYDNEY_OPERA -> sydneyOpera(p)
        Landmark.ULURU -> uluru(p)
        Landmark.SKY_TOWER -> aucklandSkyTower(p)
        Landmark.PENGUINS -> penguins(p)
        Landmark.TOWN -> town(p)
    }
}

internal class Pen(val cx: Float, val gy: Float, val s: Float, val spec: SceneSpec) {
    val night get() = !spec.isDay

    fun at(x: Float, y: Float) = Offset(cx + x * s, gy - y * s)

    /** A building color under today's sky. */
    fun color(argb: Long): Color {
        var c = Color(argb)
        if (spec.condition.isOvercast) c = lerp(c, Color(0xFF6B7380), 0.2f)
        if (night) c = lerp(c, Color(0xFF0B1226), 0.6f)
        return c
    }

    /** Dark glass by day, warm light at night. */
    val window get() = if (night) Color(0xFFFFC56B) else color(0xFF4A4540)
}

internal fun DrawScope.box(p: Pen, x0: Float, y0: Float, x1: Float, y1: Float, c: Color) =
    drawRect(c, p.at(x0, y1), Size((x1 - x0) * p.s, (y1 - y0) * p.s))

internal fun pathOf(p: Pen, points: List<Pair<Float, Float>>) = Path().apply {
    points.forEachIndexed { i, (x, y) ->
        val o = p.at(x, y)
        if (i == 0) moveTo(o.x, o.y) else lineTo(o.x, o.y)
    }
    close()
}

internal fun DrawScope.shape(p: Pen, c: Color, vararg points: Pair<Float, Float>) = drawPath(pathOf(p, points.toList()), c)

/** A shape that's the same on both sides: give the left half, bottom to top, ending on the centre line. */
internal fun symmetric(left: List<Pair<Float, Float>>): List<Pair<Float, Float>> =
    left + left.dropLast(1).reversed().map { (x, y) -> -x to y }

internal fun DrawScope.circle(p: Pen, c: Color, x: Float, y: Float, r: Float) = drawCircle(c, r * p.s, p.at(x, y))

/** A Chinese roof: sides that sag inward, so the eaves flare out. A top half-width of 0 makes a cone. */
internal fun DrawScope.flaredRoof(p: Pen, c: Color, baseHalf: Float, baseY: Float, topHalf: Float, topY: Float, cx: Float = 0f) {
    val sag = (baseHalf - topHalf) * 0.15f
    val lift = baseY + (topY - baseY) * 0.35f
    val path = Path().apply {
        val a = p.at(cx - baseHalf, baseY)
        moveTo(a.x, a.y)
        val l = p.at(cx - topHalf - sag, lift)
        val tl = p.at(cx - topHalf, topY)
        quadraticTo(l.x, l.y, tl.x, tl.y)
        val tr = p.at(cx + topHalf, topY)
        lineTo(tr.x, tr.y)
        val r = p.at(cx + topHalf + sag, lift)
        val b = p.at(cx + baseHalf, baseY)
        quadraticTo(r.x, r.y, b.x, b.y)
        close()
    }
    drawPath(path, c)
}

/** An onion dome sitting on [baseY]; its tip is at baseY + 2.2r. */
internal fun DrawScope.onion(p: Pen, c: Color, x: Float, baseY: Float, r: Float) {
    val path = Path().apply {
        val b0 = p.at(x - r * 0.7f, baseY)
        moveTo(b0.x, b0.y)
        val c1 = p.at(x - r * 1.35f, baseY + r * 0.7f)
        val c2 = p.at(x - r * 0.1f, baseY + r * 1.4f)
        val tip = p.at(x, baseY + r * 2.2f)
        cubicTo(c1.x, c1.y, c2.x, c2.y, tip.x, tip.y)
        val d1 = p.at(x + r * 0.1f, baseY + r * 1.4f)
        val d2 = p.at(x + r * 1.35f, baseY + r * 0.7f)
        val b1 = p.at(x + r * 0.7f, baseY)
        cubicTo(d1.x, d1.y, d2.x, d2.y, b1.x, b1.y)
        close()
    }
    drawPath(path, c)
    // A soft highlight on the left of the bulb.
    circle(p, Color.White.copy(alpha = if (p.night) 0.08f else 0.22f), x - r * 0.35f, baseY + r * 0.8f, r * 0.22f)
}

internal fun DrawScope.cross(p: Pen, c: Color, x: Float, y: Float, height: Float) {
    val w = 0.035f * p.s
    drawLine(c, p.at(x, y), p.at(x, y + height), w, StrokeCap.Round)
    drawLine(c, p.at(x - height * 0.25f, y + height * 0.65f), p.at(x + height * 0.25f, y + height * 0.65f), w, StrokeCap.Round)
}

// ---- Beijing: the Hall of Prayer for Good Harvests ----

private fun DrawScope.templeOfHeaven(p: Pen) {
    // Behind: the long red enclosure wall with its green-tiled coping, and old cypresses before it.
    val wallRed = p.color(0xFF9E3426)
    val tile = p.color(0xFF2F6E5A)
    box(p, -6f, 0f, 7f, 0.5f, wallRed)
    box(p, -6.05f, 0.5f, 7.05f, 0.6f, tile)
    listOf(-3.6f, -2.9f, -2.35f, 2.45f, 3.0f, 3.7f, 4.4f, 5.2f, 6.0f).forEachIndexed { i, x ->
        cypress(p, x, 0.75f + (i % 3) * 0.18f)
    }
    // The hall itself, a quarter larger than the other buildings: it is the whole picture here.
    hallOfPrayer(Pen(p.cx, p.gy, p.s * 1.25f, p.spec))
}

/** The Hall of Prayer for Good Harvests: three marble terraces with balustrades, and three blue roofs. */
private fun DrawScope.hallOfPrayer(p: Pen) {
    // Floodlit at night, as it is.
    fun lit(day: Long, night: Long) = if (p.night) Color(night) else p.color(day)
    val marble = lit(0xFFEDEAE2, 0xFFDAD4C6)
    val marbleShade = lit(0xFFD3CEC2, 0xFFB9B2A2)
    val red = lit(0xFFA8322A, 0xFFB03A2E)
    val blue = lit(0xFF2F5597, 0xFF34569A)
    val gold = lit(0xFFE0B04A, 0xFFFFC94D)
    // Three round marble terraces, each with a row of balustrade posts.
    listOf(Triple(1.6f, 0f, marbleShade), Triple(1.4f, 0.12f, marble), Triple(1.2f, 0.24f, marbleShade)).forEach { (half, y, c) ->
        box(p, -half, y, half, y + 0.12f, c)
        var x = -half + 0.04f
        while (x < half) {
            box(p, x - 0.012f, y + 0.12f, x + 0.012f, y + 0.18f, marble)
            x += 0.1f
        }
        box(p, -half, y + 0.155f, half, y + 0.17f, marble)
    }
    // Red walls with lattice doors, under three blue roofs.
    box(p, -0.85f, 0.36f, 0.85f, 0.78f, red)
    for (i in -3..3) box(p, i * 0.22f - 0.025f, 0.42f, i * 0.22f + 0.025f, 0.72f, gold.copy(alpha = 0.55f))
    box(p, -0.14f, 0.36f, 0.14f, 0.66f, p.window)
    flaredRoof(p, blue, 1.25f, 0.76f, 0.72f, 1.0f)
    box(p, -0.68f, 1.0f, 0.68f, 1.24f, red)
    flaredRoof(p, blue, 1.0f, 1.22f, 0.52f, 1.46f)
    box(p, -0.48f, 1.46f, 0.48f, 1.66f, red)
    flaredRoof(p, blue, 0.78f, 1.64f, 0f, 2.08f)
    box(p, -0.025f, 2.04f, 0.025f, 2.14f, gold)
    circle(p, gold, 0f, 2.18f, 0.08f)
}

/** An old cypress, dark and round-topped, as they stand in the Temple of Heaven's park. */
private fun DrawScope.cypress(p: Pen, x: Float, h: Float) {
    box(p, x - 0.04f, 0f, x + 0.04f, h * 0.35f, p.color(0xFF4A3A2C))
    val c = p.color(0xFF2F4A35)
    drawOval(c, p.at(x - 0.26f, h), Size(0.52f * p.s, h * 0.75f * p.s))
    drawOval(lerp(c, Color.White, 0.08f), p.at(x - 0.17f, h - 0.04f), Size(0.24f * p.s, h * 0.35f * p.s))
}

// ---- China: a pagoda ----

private fun DrawScope.pagoda(p: Pen) {
    val stone = p.color(0xFFCFC7B8)
    val wall = p.color(0xFFB4473A)
    val roof = p.color(0xFF3E4B48)
    val gold = p.color(0xFFD9A93A)
    box(p, -0.9f, 0f, 0.9f, 0.14f, stone)
    var y = 0.14f
    for (i in 0 until 5) {
        val half = 0.6f - i * 0.08f
        val h = 0.42f - i * 0.03f
        box(p, -half, y, half, y + h, wall)
        box(p, -0.08f, y + 0.06f, 0.08f, y + h * 0.7f, p.window)
        y += h
        val eave = half + 0.38f
        flaredRoof(p, roof, eave, y - 0.04f, half * 0.75f, y + 0.16f)
        // Upturned eave tips.
        shape(p, roof, (-eave - 0.08f) to (y + 0.06f), (-eave + 0.16f) to (y - 0.04f), (-eave + 0.2f) to (y + 0.03f))
        shape(p, roof, (eave + 0.08f) to (y + 0.06f), (eave - 0.16f) to (y - 0.04f), (eave - 0.2f) to (y + 0.03f))
        y += 0.16f
    }
    box(p, -0.03f, y, 0.03f, y + 0.45f, gold)
    for (k in 1..3) circle(p, gold, 0f, y + k * 0.1f, 0.07f)
}

// ---- Moscow: Saint Basil's Cathedral ----

private fun DrawScope.saintBasils(p: Pen) {
    // Floodlit at night, like the Kremlin beside it.
    val brick = if (p.night) Color(0xFFB65A42) else p.color(0xFFB0503A)
    val white = if (p.night) Color(0xFFE2D8C6) else p.color(0xFFEDE6DA)
    val gold = if (p.night) Color(0xFFFFC94D) else p.color(0xFFD9A93A)
    fun dome(c: Long) = if (p.night) lerp(Color(c), Color(0xFF0B1226), 0.25f) else p.color(c)
    box(p, -1.6f, 0f, 1.6f, 0.55f, brick)
    box(p, -1.6f, 0.5f, 1.6f, 0.57f, white)
    for (k in 0..6) {
        val x = -1.2f + k * 0.4f
        box(p, x - 0.06f, 0.15f, x + 0.06f, 0.38f, p.window)
    }
    // The tall tent-roofed tower in the middle, behind the domes.
    box(p, -0.28f, 0.55f, 0.28f, 1.5f, brick)
    box(p, -0.28f, 1.2f, 0.28f, 1.26f, white)
    shape(p, dome(0xFF3F7F5A), -0.32f to 1.5f, 0.32f to 1.5f, 0f to 2.3f)
    onion(p, gold, 0f, 2.22f, 0.1f)
    // Four domes, each a different color.
    listOf(
        Triple(-1.15f, 1.0f, 0xFF2E8B57),
        Triple(-0.6f, 1.25f, 0xFF2F6DB5),
        Triple(0.6f, 1.2f, 0xFFE0B43A),
        Triple(1.15f, 0.95f, 0xFFC0392B),
    ).forEach { (x, top, color) ->
        box(p, x - 0.17f, 0.55f, x + 0.17f, top, brick)
        box(p, x - 0.17f, top - 0.1f, x + 0.17f, top - 0.05f, white)
        onion(p, dome(color), x, top, 0.23f)
        cross(p, gold, x, top + 0.5f, 0.22f)
    }
}

// ---- Russia: a white church with golden domes ----

private fun DrawScope.onionDomeChurch(p: Pen) {
    val wall = p.color(0xFFF2EFE8)
    val gold = p.color(0xFFD9A93A)
    val roof = p.color(0xFF4E6B5A)
    box(p, -1.1f, 0f, 1.1f, 0.85f, wall)
    shape(p, roof, -1.18f to 0.85f, 1.18f to 0.85f, 0.9f to 1.0f, -0.9f to 1.0f)
    listOf(-0.7f, -0.35f, 0.35f, 0.7f).forEach { x -> box(p, x - 0.07f, 0.3f, x + 0.07f, 0.62f, p.window) }
    box(p, -0.14f, 0f, 0.14f, 0.45f, p.color(0xFF6B4A33))
    listOf(-0.72f, 0.72f).forEach { x ->
        box(p, x - 0.15f, 1.0f, x + 0.15f, 1.3f, wall)
        onion(p, gold, x, 1.3f, 0.22f)
        cross(p, gold, x, 1.3f + 0.48f, 0.24f)
    }
    box(p, -0.3f, 1.0f, 0.3f, 1.5f, wall)
    box(p, -0.05f, 1.15f, 0.05f, 1.38f, p.window)
    onion(p, gold, 0f, 1.5f, 0.4f)
    cross(p, gold, 0f, 1.5f + 0.86f, 0.34f)
}

// ---- Astana: Bayterek ----

private fun DrawScope.bayterek(p: Pen) {
    val white = p.color(0xFFEFF2F5)
    val shade = p.color(0xFFC3CBD4)
    val gold = Color(0xFFF0B941).let { if (p.night) it else p.color(0xFFF0B941) }
    box(p, -0.6f, 0f, 0.6f, 0.1f, p.color(0xFFBFC6CE))
    // A slim trunk opening into branches that hold the golden sphere.
    val trunk = symmetric(
        listOf(
            -0.24f to 0.1f, -0.12f to 1.4f, -0.09f to 2.3f, -0.2f to 2.7f, -0.45f to 2.95f,
            -0.62f to 3.08f, -0.55f to 3.12f, -0.3f to 2.97f, 0f to 2.88f,
        ),
    )
    drawPath(pathOf(p, trunk), white)
    // Lattice lines down the trunk.
    for (k in 0 until 7) {
        val y = 0.25f + k * 0.3f
        drawLine(shade, p.at(-0.2f + k * 0.012f, y), p.at(0.18f - k * 0.012f, y + 0.22f), 0.025f * p.s)
    }
    if (p.night) {
        drawCircle(
            Brush.radialGradient(listOf(gold.copy(alpha = 0.45f), Color.Transparent), p.at(0f, 3.2f), 0.9f * p.s),
            0.9f * p.s,
            p.at(0f, 3.2f),
        )
    }
    circle(p, gold, 0f, 3.2f, 0.32f)
    circle(p, Color.White.copy(alpha = 0.35f), -0.1f, 3.3f, 0.09f)
}

// ---- Rome: the Colosseum ----

private fun DrawScope.colosseum(p: Pen) {
    val stone = p.color(0xFFD9C49C)
    val arch = if (p.night) Color(0xFFE8A85A) else p.color(0xFF8C7653)
    // The outer wall stands full height on the left and is broken away on the right.
    shape(
        p, stone,
        -1.8f to 0f, -1.8f to 1.5f, 0.3f to 1.5f, 0.38f to 1.3f, 0.55f to 1.22f, 0.8f to 1.18f,
        0.88f to 0.98f, 1.35f to 0.88f, 1.42f to 0.66f, 1.8f to 0.55f, 1.8f to 0f,
    )
    fun wallTop(x: Float) = when {
        x < 0.3f -> 1.5f
        x < 0.8f -> 1.18f
        x < 1.35f -> 0.88f
        else -> 0.55f
    }
    val rows = listOf(0.08f to 0.4f, 0.5f to 0.82f, 0.92f to 1.2f)
    var x = -1.62f
    while (x < 1.7f) {
        rows.forEach { (y0, y1) ->
            if (y1 < wallTop(x) - 0.04f) {
                box(p, x - 0.11f, y0, x + 0.11f, y1 - 0.1f, arch)
                circle(p, arch, x, y1 - 0.1f, 0.11f)
            }
        }
        // The solid top storey has small square windows instead of arches.
        if (1.42f < wallTop(x) - 0.04f && ((x + 1.62f) / 0.36f).toInt() % 2 == 0) {
            box(p, x - 0.06f, 1.28f, x + 0.06f, 1.38f, arch)
        }
        x += 0.36f
    }
}

// ---- London: Big Ben and the Houses of Parliament ----

private fun DrawScope.bigBen(p: Pen) {
    val stone = p.color(0xFFCDB27E)
    val stoneShade = p.color(0xFFB0965F)
    val roof = p.color(0xFF3D4756)
    val face = if (p.night) Color(0xFFFFE6A3) else p.color(0xFFF4F1E8)
    // Parliament, low and long behind the tower.
    box(p, 0.3f, 0f, 2.0f, 0.95f, stone)
    var x = 0.5f
    // Stop while a window still fits inside the building's right end.
    while (x + 0.2f < 1.95f) {
        shape(p, stone, (x - 0.05f) to 0.95f, (x + 0.05f) to 0.95f, x to 1.15f)
        box(p, x + 0.12f, 0.2f, x + 0.2f, 0.45f, p.window)
        box(p, x + 0.12f, 0.58f, x + 0.2f, 0.8f, p.window)
        x += 0.35f
    }
    // The tower.
    box(p, -0.32f, 0f, 0.32f, 2.4f, stone)
    box(p, -0.13f, 0.1f, -0.08f, 2.3f, stoneShade)
    box(p, 0.08f, 0.1f, 0.13f, 2.3f, stoneShade)
    box(p, -0.4f, 2.4f, 0.4f, 3.0f, stone)
    circle(p, face, 0f, 2.7f, 0.27f)
    drawCircle(roof, 0.27f * p.s, p.at(0f, 2.7f), style = Stroke(0.035f * p.s))
    drawLine(roof, p.at(0f, 2.7f), p.at(-0.1f, 2.8f), 0.03f * p.s, StrokeCap.Round)
    drawLine(roof, p.at(0f, 2.7f), p.at(0.15f, 2.79f), 0.025f * p.s, StrokeCap.Round)
    box(p, -0.32f, 3.0f, 0.32f, 3.35f, stone)
    box(p, -0.2f, 3.07f, -0.06f, 3.28f, roof)
    box(p, 0.06f, 3.07f, 0.2f, 3.28f, roof)
    shape(p, roof, -0.38f to 3.35f, 0.38f to 3.35f, 0.22f to 3.7f, 0f to 4.25f, -0.22f to 3.7f)
    listOf(-0.36f, 0.36f).forEach { cx -> shape(p, roof, (cx - 0.05f) to 3.35f, (cx + 0.05f) to 3.35f, cx to 3.62f) }
}

// ---- Paris: the Eiffel Tower ----

private fun DrawScope.eiffelTower(p: Pen) {
    // Floodlit gold at night.
    val iron = if (p.night) Color(0xFFC9913A) else p.color(0xFF6E5444)
    val outline = Path().apply {
        addPath(
            pathOf(
                p,
                symmetric(
                    listOf(
                        -1.05f to 0f, -0.78f to 0.5f, -0.6f to 0.95f, -0.38f to 1.9f, -0.2f to 2.8f,
                        -0.08f to 3.6f, -0.03f to 3.9f, 0f to 3.9f,
                    ),
                ),
            ),
        )
    }
    val center = p.at(0f, 0f)
    val arch = Path().apply {
        addOval(Rect(center, Size(1.24f * p.s, 1.2f * p.s)).translate(-0.62f * p.s, -0.6f * p.s))
    }
    drawPath(Path.combine(PathOperation.Difference, outline, arch), iron)
    // Lattice crossings between the first and second platforms.
    val lattice = lerp(iron, Color.White, 0.25f).copy(alpha = 0.6f)
    drawLine(lattice, p.at(-0.55f, 1.0f), p.at(0.36f, 1.86f), 0.025f * p.s)
    drawLine(lattice, p.at(0.55f, 1.0f), p.at(-0.36f, 1.86f), 0.025f * p.s)
    box(p, -0.72f, 0.92f, 0.72f, 1.02f, iron)
    box(p, -0.45f, 1.88f, 0.45f, 1.96f, iron)
    box(p, -0.12f, 3.55f, 0.12f, 3.62f, iron)
    box(p, -0.015f, 3.9f, 0.015f, 4.3f, iron)
}

// ---- Anywhere else: a few houses ----

private fun DrawScope.town(p: Pen) {
    listOf(
        listOf(-1.35f, 0.7f, 0.55f) to (0xFFE8DFCF to 0xFF9C5B45),
        listOf(-0.45f, 0.95f, 0.85f) to (0xFFD9CDB8 to 0xFF6E6A73),
        listOf(0.55f, 0.65f, 0.5f) to (0xFFEFE8DA to 0xFFA86B4A),
        listOf(1.35f, 0.8f, 0.7f) to (0xFFDCD3C2 to 0xFF5F6A78),
    ).forEach { (dims, colors) ->
        val (x, w, h) = dims
        val half = w / 2
        box(p, x + half * 0.4f, h, x + half * 0.65f, h + w * 0.42f, p.color(0xFF7A6E66)) // chimney
        box(p, x - half, 0f, x + half, h, p.color(colors.first))
        shape(p, p.color(colors.second), (x - half - 0.08f) to h, (x + half + 0.08f) to h, x to (h + w * 0.45f))
        box(p, x - 0.09f, h * 0.45f, x + 0.09f, h * 0.75f, p.window)
    }
}

// ---- United States ----

/** Rows and columns of windows: dark by day; at night most are lit, in a fixed pattern. */
internal fun DrawScope.windowGrid(p: Pen, x0: Float, x1: Float, y0: Float, y1: Float, cols: Int, rows: Int, seed: Int = 0) {
    val cw = (x1 - x0) / cols
    val rh = (y1 - y0) / rows
    val unlit = p.color(0xFF3E444C).copy(alpha = 0.55f)
    for (c in 0 until cols) {
        for (r in 0 until rows) {
            val lit = p.night && (c * 7 + r * 13 + seed) % 5 != 0
            val color = if (lit) Color(0xFFFFD58A) else if (p.night) Color.Transparent else unlit
            val x = x0 + c * cw
            val y = y0 + r * rh
            box(p, x + cw * 0.25f, y + rh * 0.25f, x + cw * 0.75f, y + rh * 0.7f, color)
        }
    }
}

// New York: the Statue of Liberty on her pedestal.
private fun DrawScope.statueOfLiberty(p: Pen) {
    val stone = p.color(0xFFC9BBA0)
    val stoneShade = p.color(0xFFB2A385)
    val copper = p.color(0xFF6FA58F)
    val copperShade = p.color(0xFF578C77)
    val flame = if (p.night) Color(0xFFFFC94D) else p.color(0xFFE8B04A)
    box(p, -1.0f, 0f, 1.0f, 0.18f, stoneShade)
    box(p, -0.38f, 0.18f, 0.38f, 1.2f, stone)
    box(p, -0.46f, 1.12f, 0.46f, 1.28f, stoneShade)
    box(p, -0.1f, 0.45f, 0.1f, 0.85f, p.window)
    // Robe, tablet arm and the raised torch arm.
    shape(p, copper, -0.27f to 1.28f, 0.27f to 1.28f, 0.17f to 2.3f, -0.17f to 2.3f)
    drawLine(copperShade, p.at(-0.06f, 1.32f), p.at(-0.03f, 2.2f), 0.03f * p.s)
    drawLine(copperShade, p.at(0.1f, 1.32f), p.at(0.07f, 2.2f), 0.03f * p.s)
    box(p, -0.34f, 1.85f, -0.14f, 2.18f, copperShade)
    drawLine(copper, p.at(0.12f, 2.22f), p.at(0.3f, 3.0f), 0.11f * p.s, StrokeCap.Round)
    box(p, 0.25f, 2.98f, 0.37f, 3.08f, copper)
    if (p.night) {
        drawCircle(
            Brush.radialGradient(listOf(flame.copy(alpha = 0.5f), Color.Transparent), p.at(0.31f, 3.16f), 0.5f * p.s),
            0.5f * p.s,
            p.at(0.31f, 3.16f),
        )
    }
    circle(p, flame, 0.31f, 3.15f, 0.08f)
    // Head with the seven-rayed crown.
    circle(p, copper, 0f, 2.42f, 0.12f)
    for (k in 0 until 7) {
        val a = Math.toRadians(20.0 + k * 23.0)
        val dx = kotlin.math.cos(a).toFloat()
        val dy = kotlin.math.sin(a).toFloat()
        drawLine(copper, p.at(dx * 0.1f, 2.45f + dy * 0.1f), p.at(dx * 0.26f, 2.45f + dy * 0.26f), 0.035f * p.s, StrokeCap.Round)
    }
}

// San Francisco: the Golden Gate Bridge over the water.
private fun DrawScope.goldenGate(p: Pen) {
    val orange = p.color(0xFFC0432F)
    val water = p.color(0xFF5F86A8)
    box(p, -30f, -1.2f, 30f, 0.1f, water)
    val deckY = 0.85f
    val towers = listOf(-1.1f, 1.7f)
    val top = 2.7f
    // Main cable between the towers, and the side cables down to the shore.
    val cable = Path().apply {
        val a = p.at(-5f, deckY + 0.1f)
        moveTo(a.x, a.y)
        val c0 = p.at(-2.4f, deckY + 0.4f)
        val t0 = p.at(towers[0], top)
        quadraticTo(c0.x, c0.y, t0.x, t0.y)
        val mid = p.at((towers[0] + towers[1]) / 2, deckY - 1.0f)
        val t1 = p.at(towers[1], top)
        quadraticTo(mid.x, mid.y, t1.x, t1.y)
        val c1 = p.at(3.2f, deckY + 0.4f)
        val b = p.at(6f, deckY + 0.1f)
        quadraticTo(c1.x, c1.y, b.x, b.y)
    }
    // Hangers: thin vertical lines from cable to deck across the main span.
    var x = towers[0] + 0.15f
    while (x < towers[1] - 0.1f) {
        val u = (x - towers[0]) / (towers[1] - towers[0])
        // The quadratic's height at u, with its control point at deckY - 1.0.
        val y = (1 - u) * (1 - u) * top + 2 * u * (1 - u) * (deckY - 1.0f) + u * u * top
        drawLine(orange.copy(alpha = 0.7f), p.at(x, deckY), p.at(x, y), 0.015f * p.s)
        x += 0.14f
    }
    drawPath(cable, orange, style = Stroke(0.05f * p.s))
    box(p, -6f, deckY - 0.1f, 8f, deckY, orange)
    towers.forEach { t ->
        box(p, t - 0.2f, -0.2f, t - 0.08f, top, orange)
        box(p, t + 0.08f, -0.2f, t + 0.2f, top, orange)
        listOf(1.35f, 1.95f, 2.5f).forEach { y -> box(p, t - 0.2f, y, t + 0.2f, y + 0.1f, orange) }
    }
    if (p.night) {
        var lx = -5f
        while (lx < 6f) {
            circle(p, Color(0xFFFFD58A), lx, deckY + 0.03f, 0.025f)
            lx += 0.3f
        }
    }
}

// Washington, D.C.: the Capitol.
private fun DrawScope.capitol(p: Pen) {
    // Floodlit at night, so it stays pale instead of darkening with the hills.
    val white = if (p.night) Color(0xFFD9D3C3) else p.color(0xFFF2F0EA)
    val shade = if (p.night) Color(0xFFB3AC9A) else p.color(0xFFD6D2C8)
    box(p, -2.0f, 0f, 2.0f, 0.55f, white)
    box(p, -2.0f, 0.5f, 2.0f, 0.58f, shade)
    windowGrid(p, -1.9f, -0.75f, 0.05f, 0.5f, 6, 2, seed = 1)
    windowGrid(p, 0.75f, 1.9f, 0.05f, 0.5f, 6, 2, seed = 4)
    box(p, -0.7f, 0f, 0.7f, 0.8f, white)
    for (k in 0..6) {
        val x = -0.54f + k * 0.18f
        box(p, x - 0.025f, 0.05f, x + 0.025f, 0.72f, shade)
    }
    shape(p, shade, -0.55f to 0.8f, 0.55f to 0.8f, 0f to 1.0f)
    // The dome: a tall oval half hidden by the colonnaded drum below it.
    drawOval(white, p.at(-0.46f, 2.0f), Size(0.92f * p.s, 1.1f * p.s))
    box(p, -0.5f, 0.95f, 0.5f, 1.45f, white)
    for (k in 0..8) {
        val x = -0.44f + k * 0.11f
        box(p, x - 0.018f, 1.0f, x + 0.018f, 1.4f, shade)
    }
    box(p, -0.52f, 1.4f, 0.52f, 1.47f, shade)
    box(p, -0.07f, 1.96f, 0.07f, 2.18f, white)
    circle(p, shade, 0f, 2.22f, 0.05f)
}

// Seattle: the Space Needle.
private fun DrawScope.spaceNeedle(p: Pen) {
    val white = p.color(0xFFEEF0F2)
    val shade = p.color(0xFFC9CED4)
    val gold = p.color(0xFFD9A441)
    val tower = pathOf(
        p,
        symmetric(listOf(-0.45f to 0f, -0.07f to 1.55f, -0.07f to 2.0f, -0.16f to 2.6f, 0f to 2.6f)),
    )
    val gap = pathOf(p, listOf(-0.3f to 0f, 0.3f to 0f, 0f to 1.25f))
    drawPath(Path.combine(PathOperation.Difference, tower, gap), white)
    // The waist ring.
    box(p, -0.25f, 1.48f, 0.25f, 1.55f, shade)
    // The saucer top house.
    shape(p, white, *symmetric(listOf(-0.32f to 2.55f, -0.8f to 2.72f, -0.74f to 2.84f, -0.28f to 2.98f, 0f to 2.98f)).toTypedArray())
    box(p, -0.62f, 2.7f, 0.62f, 2.76f, p.window)
    shape(p, gold, -0.28f to 2.98f, 0.28f to 2.98f, 0.1f to 3.08f, -0.1f to 3.08f)
    box(p, -0.02f, 3.08f, 0.02f, 3.6f, shade)
}

// St. Louis: the Gateway Arch, a weighted catenary.
private fun DrawScope.gatewayArch(p: Pen) {
    val steel = if (p.night) Color(0xFFB7C0CC) else p.color(0xFFC7CDD3)
    val highlight = Color.White.copy(alpha = if (p.night) 0.15f else 0.45f)
    fun curve(halfWidth: Float, height: Float, steps: Int = 30): List<Pair<Float, Float>> {
        val k = 1.6f
        val edge = cosh(k * halfWidth) - 1
        return (0..steps).map { i ->
            val x = -halfWidth + 2 * halfWidth * i / steps
            x to height * (1 - (cosh(k * x) - 1) / edge)
        }
    }
    val outer = curve(1.45f, 3.1f)
    val inner = curve(1.2f, 2.85f).reversed()
    drawPath(pathOf(p, outer + inner), steel)
    // A light edge along the sunlit side.
    val line = curve(1.33f, 2.98f)
    for (i in 0 until line.size / 2) {
        val (x0, y0) = line[i]
        val (x1, y1) = line[i + 1]
        drawLine(highlight, p.at(x0, y0), p.at(x1, y1), 0.03f * p.s)
    }
}

// Chicago: Willis Tower, black and stepped, with two antennas.
private fun DrawScope.willisTower(p: Pen) {
    val black = p.color(0xFF2D2F33)
    val grey = p.color(0xFF7D8590)
    val greyLight = p.color(0xFFA4ABB4)
    box(p, -1.25f, 0f, -0.65f, 1.1f, greyLight)
    windowGrid(p, -1.2f, -0.7f, 0.05f, 1.05f, 3, 7, seed = 2)
    box(p, 0.6f, 0f, 1.05f, 1.5f, grey)
    windowGrid(p, 0.63f, 1.02f, 0.05f, 1.45f, 2, 9, seed = 3)
    box(p, 1.1f, 0f, 1.55f, 0.85f, greyLight)
    windowGrid(p, 1.13f, 1.52f, 0.05f, 0.8f, 2, 5, seed = 5)
    box(p, -0.5f, 0f, 0.5f, 1.7f, black)
    box(p, -0.5f, 1.7f, 0.2f, 2.4f, black)
    box(p, -0.22f, 2.4f, 0.2f, 3.05f, black)
    box(p, -0.22f, 3.05f, 0.0f, 3.3f, black)
    windowGrid(p, -0.45f, 0.45f, 0.08f, 1.65f, 5, 12, seed = 7)
    windowGrid(p, -0.45f, 0.15f, 1.75f, 2.35f, 3, 5, seed = 8)
    windowGrid(p, -0.18f, 0.16f, 2.45f, 3.0f, 2, 4, seed = 9)
    val antenna = p.color(0xFFE8E9EB)
    box(p, -0.17f, 3.3f, -0.14f, 3.95f, antenna)
    box(p, -0.05f, 3.3f, -0.02f, 3.85f, antenna)
    if (p.night) {
        circle(p, Color(0xFFFF5A4A), -0.155f, 3.97f, 0.04f)
        circle(p, Color(0xFFFF5A4A), -0.035f, 3.87f, 0.04f)
    }
}

/** A palm tree whose trunk leans [lean] and whose crown is [height] above the ground. */
internal fun DrawScope.palm(p: Pen, x: Float, height: Float, lean: Float) {
    val trunk = p.color(0xFF8A6A4A)
    val leaf = p.color(0xFF3F8A4E)
    val top = p.at(x + lean, height)
    val trunkPath = Path().apply {
        val b = p.at(x, 0f)
        moveTo(b.x, b.y)
        val c = p.at(x + lean * 0.2f, height * 0.6f)
        quadraticTo(c.x, c.y, top.x, top.y)
    }
    drawPath(trunkPath, trunk, style = Stroke(0.09f * p.s, cap = StrokeCap.Round))
    // Fronds arc out from the crown and droop at the ends.
    listOf(-0.75f to -0.35f, -0.55f to 0.05f, -0.15f to 0.25f, 0.2f to 0.22f, 0.6f to 0.0f, 0.8f to -0.4f).forEach { (dx, dy) ->
        val frond = Path().apply {
            moveTo(top.x, top.y)
            val c = p.at(x + lean + dx * 0.6f, height + 0.3f + dy * 0.3f)
            val end = p.at(x + lean + dx, height + dy)
            quadraticTo(c.x, c.y, end.x, end.y)
        }
        drawPath(frond, leaf, style = Stroke(0.07f * p.s, cap = StrokeCap.Round))
    }
    circle(p, p.color(0xFF6B4A2E), x + lean, height - 0.03f, 0.06f)
}

// Los Angeles, Miami and Honolulu: palms in front of low pastel buildings.
private fun DrawScope.palms(p: Pen) {
    box(p, -1.7f, 0f, -0.5f, 0.6f, p.color(0xFFF1D9A6))
    windowGrid(p, -1.65f, -0.55f, 0.05f, 0.55f, 5, 2, seed = 1)
    box(p, 0.2f, 0f, 1.7f, 0.85f, p.color(0xFFE8B4A8))
    windowGrid(p, 0.25f, 1.65f, 0.05f, 0.8f, 6, 3, seed = 6)
    box(p, 0.2f, 0.85f, 1.7f, 0.92f, p.color(0xFFF7F1E6))
    palm(p, -1.1f, 1.9f, 0.25f)
    palm(p, 0.05f, 2.4f, -0.2f)
    palm(p, 1.0f, 1.6f, 0.15f)
}

// Any other American city: downtown towers of different heights.
private fun DrawScope.skyline(p: Pen) {
    listOf(
        Triple(-1.7f to -1.2f, 1.2f, 0xFF9AA3AD),
        Triple(-1.15f to -0.6f, 2.1f, 0xFF6F7A87),
        Triple(-0.55f to -0.05f, 1.55f, 0xFFB5BCC4),
        Triple(0.0f to 0.6f, 2.7f, 0xFF56616E),
        Triple(0.65f to 1.1f, 1.8f, 0xFF8792A0),
        Triple(1.15f to 1.7f, 1.0f, 0xFFA7AFB8),
    ).forEachIndexed { i, (span, h, color) ->
        val (x0, x1) = span
        box(p, x0, 0f, x1, h, p.color(color))
        windowGrid(p, x0 + 0.04f, x1 - 0.04f, 0.06f, h - 0.08f, 3, (h / 0.16f).toInt(), seed = i * 3)
    }
    // A spire on the tallest.
    box(p, 0.28f, 2.7f, 0.32f, 3.2f, p.color(0xFF56616E))
}

// ---- Asia, the Middle East and Europe ----

/**
 * A rounded hill rising to [peak] at the centre, for buildings that stand on one.
 * It takes the near hills' color, so it's green in summer and snowy in winter like them.
 */
private fun DrawScope.mound(p: Pen, half: Float, peak: Float) {
    // A shade darker than the hills around it, so its outline still shows.
    val c = lerp(landColors(p.spec).second, Color.Black, 0.14f)
    val path = Path().apply {
        val a = p.at(-half, -0.1f)
        moveTo(a.x, a.y)
        val c1 = p.at(-half * 0.45f, peak * 1.05f)
        val top = p.at(0f, peak)
        quadraticTo(c1.x, c1.y, top.x, top.y)
        val c2 = p.at(half * 0.45f, peak * 1.05f)
        val b = p.at(half, -0.1f)
        quadraticTo(c2.x, c2.y, b.x, b.y)
        close()
    }
    drawPath(path, c)
}

// Tokyo: Tokyo Tower, orange and white, lit at night.
private fun DrawScope.tokyoTower(p: Pen) {
    val orange = if (p.night) Color(0xFFFF7A3D) else p.color(0xFFE8562A)
    val white = if (p.night) Color(0xFFFFE3C4) else p.color(0xFFF4F2EE)
    val outline = pathOf(
        p,
        symmetric(listOf(-0.9f to 0f, -0.55f to 0.8f, -0.3f to 1.8f, -0.15f to 2.8f, -0.06f to 3.5f, -0.03f to 4.0f, 0f to 4.0f)),
    )
    val arch = Path().apply {
        addOval(Rect(p.at(-0.5f, 0.5f), Size(1.0f * p.s, 1.0f * p.s)))
    }
    val tower = Path.combine(PathOperation.Difference, outline, arch)
    drawPath(tower, orange)
    // White bands near the top, as on the real tower.
    clipPath(tower) {
        listOf(2.3f to 2.5f, 3.15f to 3.3f, 3.65f to 3.78f).forEach { (y0, y1) -> box(p, -1f, y0, 1f, y1, white) }
    }
    val lattice = Color.White.copy(alpha = 0.3f)
    drawLine(lattice, p.at(-0.45f, 1.05f), p.at(0.3f, 1.75f), 0.025f * p.s)
    drawLine(lattice, p.at(0.45f, 1.05f), p.at(-0.3f, 1.75f), 0.025f * p.s)
    box(p, -0.45f, 1.75f, 0.45f, 2.0f, white)
    box(p, -0.4f, 1.8f, 0.4f, 1.92f, p.window)
    box(p, -0.17f, 2.95f, 0.17f, 3.08f, white)
    box(p, -0.02f, 4.0f, 0.02f, 4.3f, white)
}

// Japan: a torii gate with Mount Fuji behind.
private fun DrawScope.toriiAndFuji(p: Pen) {
    val mountain = p.color(0xFF6E7F99)
    val snow = p.color(0xFFF4F6F9)
    shape(p, mountain, -0.6f to 0.2f, 1.25f to 2.1f, 1.55f to 2.1f, 3.6f to 0.2f)
    shape(
        p, snow,
        0.8f to 1.65f, 1.25f to 2.1f, 1.55f to 2.1f, 2.05f to 1.6f, 1.85f to 1.5f, 1.7f to 1.68f,
        1.5f to 1.45f, 1.3f to 1.66f, 1.1f to 1.48f,
    )
    val red = p.color(0xFFD2462C)
    val black = p.color(0xFF2B2B2B)
    val x0 = -1.0f
    val x1 = 0.2f
    box(p, x0 - 0.08f, 0f, x0 + 0.08f, 1.6f, red)
    box(p, x1 - 0.08f, 0f, x1 + 0.08f, 1.6f, red)
    box(p, x0 - 0.3f, 1.28f, x1 + 0.3f, 1.4f, red)
    box(p, (x0 + x1) / 2 - 0.07f, 1.4f, (x0 + x1) / 2 + 0.07f, 1.62f, red)
    box(p, x0 - 0.38f, 1.62f, x1 + 0.38f, 1.74f, red)
    // The black top beam, curving up at both ends.
    shape(
        p, black,
        (x0 - 0.5f) to 1.86f, (x0 - 0.38f) to 1.74f, (x1 + 0.38f) to 1.74f, (x1 + 0.5f) to 1.86f,
        (x1 + 0.45f) to 1.9f, (x0 - 0.45f) to 1.9f,
    )
}

// Seoul: N Seoul Tower on Namsan.
private fun DrawScope.nSeoulTower(p: Pen) {
    mound(p, 1.9f, 0.85f)
    val white = if (p.night) Color(0xFFD6DCF0) else p.color(0xFFEFF1F3)
    box(p, -0.09f, 0.8f, 0.09f, 2.6f, white)
    shape(p, white, *symmetric(listOf(-0.12f to 2.55f, -0.32f to 2.7f, -0.32f to 2.95f, -0.18f to 3.06f, 0f to 3.06f)).toTypedArray())
    box(p, -0.3f, 2.76f, 0.3f, 2.86f, p.window)
    // The mast, in red and white sections.
    for (k in 0 until 6) {
        val y = 3.06f + k * 0.14f
        box(p, -0.025f, y, 0.025f, y + 0.14f, if (k % 2 == 0) p.color(0xFFD4453A) else white)
    }
    if (p.night) circle(p, Color(0xFFFF5A4A), 0f, 3.95f, 0.04f)
}

// South Korea: a palace gate, stone below and a two-roofed wooden pavilion above.
private fun DrawScope.koreanPalaceGate(p: Pen) {
    val stone = p.color(0xFFB8B2A6)
    val wood = p.color(0xFF8E3B2F)
    val teal = p.color(0xFF2E7D6E)
    val roof = p.color(0xFF3D4246)
    box(p, -1.45f, 0f, 1.45f, 0.75f, stone)
    listOf(-0.6f, 0f, 0.6f).forEach { x ->
        val dark = if (p.night) Color(0xFF6B5034) else p.color(0xFF4A4540)
        box(p, x - 0.15f, 0f, x + 0.15f, 0.38f, dark)
        circle(p, dark, x, 0.38f, 0.15f)
    }
    box(p, -0.95f, 0.75f, 0.95f, 1.1f, wood)
    box(p, -0.95f, 1.03f, 0.95f, 1.1f, teal)
    flaredRoof(p, roof, 1.4f, 1.08f, 0.85f, 1.32f)
    box(p, -0.72f, 1.32f, 0.72f, 1.56f, wood)
    box(p, -0.72f, 1.5f, 0.72f, 1.56f, teal)
    flaredRoof(p, roof, 1.15f, 1.54f, 0.45f, 1.92f)
    box(p, -0.5f, 1.9f, 0.5f, 1.96f, roof)
}

// Istanbul and Turkey: a great dome with half domes and minarets.
private fun DrawScope.mosque(p: Pen) {
    // Floodlit at night.
    val stone = if (p.night) Color(0xFFCFC6B2) else p.color(0xFFD9D4C8)
    val lead = if (p.night) Color(0xFF8E8A82) else p.color(0xFF8C9298)
    listOf(-1.65f to 2.8f, -1.3f to 2.4f, 1.3f to 2.4f, 1.65f to 2.8f).forEach { (x, h) ->
        box(p, x - 0.07f, 0f, x + 0.07f, h, stone)
        box(p, x - 0.11f, h * 0.55f, x + 0.11f, h * 0.55f + 0.05f, stone)
        box(p, x - 0.11f, h * 0.8f, x + 0.11f, h * 0.8f + 0.05f, stone)
        shape(p, lead, (x - 0.08f) to h, (x + 0.08f) to h, x to (h + 0.42f))
    }
    drawOval(lead, p.at(-0.58f, 1.85f), Size(1.16f * p.s, 1.25f * p.s))
    listOf(-0.75f, 0.75f).forEach { x -> drawOval(lead, p.at(x - 0.36f, 1.28f), Size(0.72f * p.s, 0.76f * p.s)) }
    box(p, -1.2f, 0f, 1.2f, 0.9f, stone)
    box(p, -0.56f, 0.9f, 0.56f, 1.22f, stone)
    for (k in 0..6) {
        val x = -0.42f + k * 0.14f
        box(p, x - 0.025f, 0.98f, x + 0.025f, 1.14f, p.window)
    }
    for (k in 0..7) {
        val x = -1.0f + k * 0.285f
        box(p, x - 0.05f, 0.25f, x + 0.05f, 0.55f, p.window)
    }
    val gold = p.color(0xFFD9A93A)
    box(p, -0.02f, 1.84f, 0.02f, 2.05f, gold)
    circle(p, gold, 0f, 2.08f, 0.04f)
}

// Dubai and the UAE: Burj Khalifa, stepping in to a needle, with neighbours.
private fun DrawScope.burjKhalifa(p: Pen) {
    box(p, -1.35f, 0f, -0.85f, 1.25f, p.color(0xFF8F9BA8))
    windowGrid(p, -1.32f, -0.88f, 0.05f, 1.2f, 3, 8, seed = 1)
    box(p, 0.7f, 0f, 1.05f, 1.6f, p.color(0xFF7D8A99))
    windowGrid(p, 0.73f, 1.02f, 0.05f, 1.55f, 2, 10, seed = 2)
    box(p, 1.12f, 0f, 1.45f, 1.0f, p.color(0xFFA5B0BC))
    windowGrid(p, 1.15f, 1.42f, 0.05f, 0.95f, 2, 6, seed = 3)
    val steel = if (p.night) Color(0xFF9AA8BA) else p.color(0xFFC3CCD6)
    val left = listOf(
        -0.55f to 0f, -0.55f to 0.6f, -0.42f to 0.6f, -0.42f to 1.4f, -0.3f to 1.4f, -0.3f to 2.15f,
        -0.2f to 2.15f, -0.2f to 2.8f, -0.12f to 2.8f, -0.12f to 3.35f, -0.06f to 3.35f, -0.04f to 3.8f,
        -0.012f to 4.4f, 0f to 4.4f,
    )
    drawPath(pathOf(p, symmetric(left)), steel)
    // The shaded side.
    val right = left.reversed().map { (x, y) -> -x to y } + listOf(0f to 0f)
    drawPath(pathOf(p, right), Color.Black.copy(alpha = 0.12f))
    if (p.night) {
        for (k in 0 until 14) {
            val y = 0.2f + k * 0.24f
            val half = left.lastOrNull { it.second <= y }?.first?.let { -it } ?: 0.1f
            box(p, -half * 0.7f, y, half * 0.7f, y + 0.04f, Color(0xFFFFD58A).copy(alpha = 0.8f))
        }
    }
}

// Berlin and Germany: the Brandenburg Gate with the Quadriga.
private fun DrawScope.brandenburgGate(p: Pen) {
    val sandstone = if (p.night) Color(0xFFCDB98A) else p.color(0xFFD8C7A0)
    val shade = if (p.night) Color(0xFFAE9B6E) else p.color(0xFFBFAE86)
    val bronze = p.color(0xFF4F6B5E)
    box(p, -1.6f, 0f, 1.6f, 0.12f, shade)
    listOf(-1.3f, -0.78f, -0.26f, 0.26f, 0.78f, 1.3f).forEach { x ->
        box(p, x - 0.09f, 0.12f, x + 0.09f, 1.3f, sandstone)
        drawLine(shade, p.at(x, 0.15f), p.at(x, 1.27f), 0.02f * p.s)
    }
    box(p, -1.6f, 1.3f, 1.6f, 1.62f, sandstone)
    box(p, -1.6f, 1.3f, 1.6f, 1.36f, shade)
    shape(p, sandstone, -1.0f to 1.62f, 1.0f to 1.62f, 0.85f to 1.82f, -0.85f to 1.82f)
    // The Quadriga: four horses, a chariot and Victoria with her staff.
    listOf(-0.62f, -0.42f).forEach { x ->
        drawOval(bronze, p.at(x - 0.17f, 2.06f), Size(0.36f * p.s, 0.14f * p.s))
        drawLine(bronze, p.at(x - 0.12f, 2.0f), p.at(x - 0.22f, 2.22f), 0.06f * p.s, StrokeCap.Round)
        circle(p, bronze, x - 0.24f, 2.25f, 0.05f)
        listOf(-0.12f, 0.1f).forEach { dx -> drawLine(bronze, p.at(x + dx, 1.96f), p.at(x + dx, 1.82f), 0.03f * p.s) }
    }
    box(p, -0.25f, 1.82f, 0.12f, 2.05f, bronze)
    box(p, -0.04f, 2.05f, 0.06f, 2.38f, bronze)
    circle(p, bronze, 0.01f, 2.44f, 0.06f)
    drawLine(bronze, p.at(0.08f, 2.2f), p.at(0.08f, 2.7f), 0.025f * p.s)
    circle(p, bronze, 0.08f, 2.72f, 0.05f)
}

// Barcelona and Spain: the Sagrada Família's spires.
private fun DrawScope.sagradaFamilia(p: Pen) {
    val stone = if (p.night) Color(0xFFC9B48A) else p.color(0xFFCDB894)
    val dark = if (p.night) Color(0xFF7A6240) else p.color(0xFF8A7656)
    val top = p.color(0xFFC9A13A)
    listOf(
        Triple(-1.05f, 2.2f, 0.22f), Triple(-0.72f, 2.6f, 0.24f), Triple(-0.4f, 2.4f, 0.22f),
        Triple(0.4f, 2.45f, 0.22f), Triple(0.72f, 2.7f, 0.24f), Triple(1.05f, 2.25f, 0.22f),
        Triple(0f, 3.4f, 0.32f),
    ).forEach { (x, h, w) ->
        shape(p, stone, (x - w / 2) to 0.8f, (x + w / 2) to 0.8f, (x + w * 0.16f) to h, (x - w * 0.16f) to h)
        var y = 1.0f
        while (y < h - 0.3f) {
            box(p, x - 0.02f, y, x + 0.02f, y + 0.08f, dark)
            y += 0.24f
        }
        circle(p, top, x, h + 0.04f, w * 0.2f)
    }
    circle(p, Color.White, 0f, 3.5f, 0.05f)
    box(p, -1.3f, 0f, 1.3f, 0.9f, stone)
    listOf(-0.6f, 0f, 0.6f).forEach { x ->
        shape(p, dark, (x - 0.17f) to 0f, (x + 0.17f) to 0f, (x + 0.17f) to 0.48f, x to 0.75f, (x - 0.17f) to 0.48f)
    }
}

// Amsterdam: tall, narrow gabled houses along a canal.
private fun DrawScope.canalHouses(p: Pen) {
    // Wide enough to reach both edges of any screen.
    box(p, -30f, -0.5f, 30f, 0f, p.color(0xFF4E6E86))
    listOf(
        Triple(1.55f, 0xFF7A4A35, 0), Triple(1.85f, 0xFF4A3A33, 1), Triple(1.4f, 0xFFE8DCC4, 2),
        Triple(1.75f, 0xFF9B4E3A, 1), Triple(1.6f, 0xFF5E6B5E, 0), Triple(1.9f, 0xFF7A4A35, 2),
        Triple(1.45f, 0xFFD9C9A8, 1),
    ).forEachIndexed { i, (h, color, gable) ->
        val x0 = -1.75f + i * 0.5f
        val x1 = x0 + 0.48f
        val mid = (x0 + x1) / 2
        val c = p.color(color)
        box(p, x0, 0f, x1, h, c)
        when (gable) {
            // Step gable.
            0 -> {
                box(p, x0 + 0.07f, h, x1 - 0.07f, h + 0.14f, c)
                box(p, x0 + 0.15f, h + 0.14f, x1 - 0.15f, h + 0.28f, c)
            }
            // Neck gable with a rounded top.
            1 -> {
                box(p, x0 + 0.12f, h, x1 - 0.12f, h + 0.26f, c)
                circle(p, c, mid, h + 0.26f, 0.12f)
            }
            // Simple pointed gable.
            else -> shape(p, c, x0 to h, x1 to h, mid to (h + 0.3f))
        }
        windowGrid(p, x0 + 0.04f, x1 - 0.04f, 0.1f, h - 0.05f, 2, (h / 0.32f).toInt(), seed = i * 5)
        box(p, mid - 0.015f, h + 0.02f, mid + 0.015f, h + 0.12f, p.color(0xFF2E2622))
        // Reflection in the canal.
        box(p, x0 + 0.04f, -0.42f, x1 - 0.04f, -0.04f, c.copy(alpha = 0.25f))
    }
}

// The Netherlands: a windmill with turning sails, and tulips in spring and summer weather.
private fun DrawScope.windmill(p: Pen, t: Float) {
    if (p.spec.band.ordinal >= org.mnweather.data.TempBand.MILD.ordinal && !p.night) {
        val tulips = listOf(0xFFE0413A, 0xFFF2C230, 0xFFE86FA0, 0xFFF08A2E)
        for (row in 0 until 3) {
            var x = -2.4f + row * 0.1f
            while (x < 2.6f) {
                val k = ((x * 10).toInt() + row) and 3
                circle(p, p.color(tulips[row % tulips.size]).let { if (k == 0) p.color(tulips[(row + 1) % 4]) else it }, x, -0.12f - row * 0.14f, 0.045f)
                x += 0.13f
            }
        }
    }
    val body = p.color(0xFF5A4A3E)
    val cap = p.color(0xFF3E3129)
    shape(p, body, -0.48f to 0f, 0.48f to 0f, 0.3f to 1.6f, -0.3f to 1.6f)
    box(p, -0.55f, 0.55f, 0.55f, 0.62f, cap)
    box(p, -0.12f, 0f, 0.12f, 0.35f, p.color(0xFF2E2622))
    box(p, -0.07f, 0.85f, 0.07f, 1.05f, p.window)
    shape(p, cap, -0.36f to 1.6f, 0.36f to 1.6f, 0.25f to 1.85f, 0f to 1.95f, -0.25f to 1.85f)
    val hub = p.at(0f, 1.72f)
    val sail = p.color(0xFFE8E2D4).copy(alpha = 0.9f)
    val arm = p.color(0xFF4A3B30)
    val turn = 2 * PI.toFloat() * t * 3
    for (k in 0 until 4) {
        val a = turn + k * PI.toFloat() / 2
        val d = Offset(cos(a), -sin(a))
        val side = Offset(-d.y, d.x)
        val len = 1.25f * p.s
        drawLine(arm, hub, hub + d * len, 0.05f * p.s, StrokeCap.Round)
        val path = Path().apply {
            val a0 = hub + d * (0.25f * p.s)
            val a1 = hub + d * len
            moveTo(a0.x, a0.y)
            lineTo(a1.x, a1.y)
            val b1 = a1 + side * (0.22f * p.s)
            val b0 = a0 + side * (0.22f * p.s)
            lineTo(b1.x, b1.y)
            lineTo(b0.x, b0.y)
            close()
        }
        drawPath(path, sail)
    }
    drawCircle(arm, 0.07f * p.s, hub)
}

// Ulaanbaatar: the Zaisan memorial, a painted ring on a hilltop with a tall pillar.
private fun DrawScope.zaisan(p: Pen) {
    mound(p, 2.1f, 1.35f)
    shape(p, p.color(0xFFE6E2D8), -0.16f to -0.1f, 0.16f to -0.1f, 0.06f to 1.32f, -0.06f to 1.32f)
    val cream = if (p.night) Color(0xFFCFC9B8) else p.color(0xFFEDE8DC)
    box(p, -0.72f, 1.3f, 0.72f, 1.64f, cream)
    // The mural band, in panels of color.
    val mural = listOf(0xFFB5452B, 0xFF2F5597, 0xFFE0B04A, 0xFF3F8A4E, 0xFF2F5597, 0xFFB5452B)
    mural.forEachIndexed { i, c ->
        val x = -0.66f + i * (1.32f / mural.size)
        box(p, x, 1.37f, x + 1.32f / mural.size - 0.02f, 1.57f, p.color(c))
    }
    box(p, -0.07f, 1.64f, 0.07f, 2.7f, cream)
    val gold = if (p.night) Color(0xFFFFC94D) else p.color(0xFFE0B04A)
    circle(p, gold, 0f, 2.78f, 0.1f)
}

// Tsonjin Boldog: Chinggis Khaan on horseback, in steel, on a round columned base.
private fun DrawScope.chinggisStatue(p: Pen) {
    // Darker than snow, so the base and statue still stand out in a white winter.
    val base = if (p.night) Color(0xFFC9C3B6) else p.color(0xFFC6BFB0)
    val baseShade = if (p.night) Color(0xFF9E9888) else p.color(0xFF978F7E)
    box(p, -1.25f, 0f, 1.25f, 0.9f, base)
    for (k in 0..9) {
        val x = -1.1f + k * 0.245f
        box(p, x - 0.03f, 0.08f, x + 0.03f, 0.78f, baseShade)
    }
    box(p, -1.3f, 0.82f, 1.3f, 0.92f, baseShade)
    val steel = if (p.night) Color(0xFFBFC8D4) else p.color(0xFF98A2AE)
    val steelShade = if (p.night) Color(0xFF8E98A6) else p.color(0xFF6C7684)
    // Horse: legs, body, neck and head, and tail.
    listOf(-0.42f to steelShade, -0.3f to steel, 0.32f to steelShade, 0.44f to steel).forEach { (x, c) ->
        drawLine(c, p.at(x, 1.35f), p.at(x + 0.02f, 0.92f), 0.07f * p.s, StrokeCap.Round)
    }
    drawOval(steel, p.at(-0.58f, 1.68f), Size(1.16f * p.s, 0.44f * p.s))
    shape(p, steel, 0.35f to 1.6f, 0.52f to 1.98f, 0.76f to 2.0f, 0.8f to 1.88f, 0.62f to 1.8f, 0.56f to 1.5f)
    drawLine(steelShade, p.at(-0.56f, 1.55f), p.at(-0.72f, 1.1f), 0.06f * p.s, StrokeCap.Round)
    // Rider with the golden whip.
    box(p, -0.12f, 1.62f, 0.12f, 2.15f, steel)
    circle(p, steel, 0f, 2.26f, 0.11f)
    shape(p, steelShade, -0.13f to 2.3f, 0.13f to 2.3f, 0f to 2.45f)
    drawLine(steel, p.at(0.1f, 2.02f), p.at(0.42f, 2.22f), 0.06f * p.s, StrokeCap.Round)
    drawLine(p.color(0xFFE0B04A), p.at(0.42f, 2.22f), p.at(0.62f, 2.0f), 0.025f * p.s, StrokeCap.Round)
}

// Ulaanbaatar: Migjid Janraisig Süm at Gandan Monastery. A tall white temple with red window
// frames and a two-tiered Chinese-style roof, between the monastery's white stupas.
private fun DrawScope.gandan(p: Pen) {
    // Floodlit at night like the Capitol, so the white walls stay pale.
    val white = if (p.night) Color(0xFFD8D2C4) else p.color(0xFFF1EEE6)
    val shade = if (p.night) Color(0xFFAFA899) else p.color(0xFFD3CEC2)
    val red = p.color(0xFF8C2F22)
    val roof = p.color(0xFF4A5A48)
    val gold = if (p.night) Color(0xFFFFC94D) else p.color(0xFFE0B04A)
    stupa(p, -1.7f, 0.95f, white, shade, gold)
    stupa(p, 1.7f, 0.95f, white, shade, gold)
    // The hall: white walls, tall windows in red frames, a red door and a red band under the eaves.
    box(p, -1.0f, 0f, 1.0f, 1.75f, white)
    box(p, -1.0f, 0f, -0.92f, 1.75f, shade)
    for (k in 0..3) {
        val x = -0.66f + k * 0.44f
        box(p, x - 0.1f, 0.62f, x + 0.1f, 1.42f, red)
        box(p, x - 0.055f, 0.68f, x + 0.055f, 1.36f, p.window)
    }
    box(p, -0.2f, 0f, 0.2f, 0.46f, red)
    box(p, -1.0f, 1.6f, 1.0f, 1.75f, red)
    // Lower roof, the upper storey, then the upper roof and the golden ganjir on top.
    flaredRoof(p, roof, 1.32f, 1.72f, 0.72f, 2.06f)
    box(p, -0.6f, 2.02f, 0.6f, 2.38f, red)
    for (k in 0..2) {
        val x = -0.34f + k * 0.34f
        box(p, x - 0.06f, 2.1f, x + 0.06f, 2.3f, p.window)
    }
    flaredRoof(p, roof, 0.98f, 2.34f, 0.06f, 2.82f)
    box(p, -0.035f, 2.78f, 0.035f, 3.06f, gold)
    circle(p, gold, 0f, 3.1f, 0.075f)
}

/** A white Buddhist stupa [h] units tall: stepped base, round body, a spire and a golden tip. */
internal fun DrawScope.stupa(p: Pen, x: Float, h: Float, white: Color, shade: Color, gold: Color, baseY: Float = 0f) {
    fun bx(x0: Float, y0: Float, x1: Float, y1: Float, c: Color) = box(p, x + x0 * h, baseY + y0 * h, x + x1 * h, baseY + y1 * h, c)
    bx(-0.34f, 0f, 0.34f, 0.16f, shade)
    bx(-0.28f, 0.16f, 0.28f, 0.3f, white)
    bx(-0.22f, 0.3f, 0.22f, 0.38f, shade)
    circle(p, white, x, baseY + 0.52f * h, 0.2f * h)
    bx(-0.07f, 0.68f, 0.07f, 0.76f, shade)
    shape(p, white, x - 0.07f * h to baseY + 0.76f * h, x + 0.07f * h to baseY + 0.76f * h, x to baseY + 1.0f * h)
    circle(p, gold, x, baseY + 1.0f * h, 0.04f * h)
}

// Ulaanbaatar: the Government Palace on Sükhbaatar Square. In front of its wings, the 2006
// colonnade: Chinggis Khaan seated in bronze between the columns, a wide stairway, and a mounted
// warrior on each side.
private fun DrawScope.governmentPalace(p: Pen) {
    val wall = if (p.night) Color(0xFFCFC8B8) else p.color(0xFFDCD5C8)
    val stone = if (p.night) Color(0xFFE2DCCD) else p.color(0xFFF0ECE3)
    val recess = p.color(0xFF7D7668)
    val bronze = if (p.night) Color(0xFF8A7458) else p.color(0xFF5A4630)
    // The palace wings behind, with rows of windows.
    box(p, -2.3f, 0f, 2.3f, 1.05f, wall)
    box(p, -2.3f, 1.0f, 2.3f, 1.08f, recess)
    windowGrid(p, -2.2f, -1.15f, 0.12f, 0.92f, 5, 3, seed = 2)
    windowGrid(p, 1.15f, 2.2f, 0.12f, 0.92f, 5, 3, seed = 7)
    // The colonnade: a shaded hall behind ten white columns, under a plain entablature.
    box(p, -1.05f, 0.3f, 1.05f, 1.6f, recess)
    for (k in 0..9) {
        val x = -0.96f + k * (1.92f / 9)
        box(p, x - 0.035f, 0.3f, x + 0.035f, 1.42f, stone)
    }
    box(p, -1.1f, 1.42f, 1.1f, 1.62f, stone)
    box(p, -1.0f, 1.62f, 1.0f, 1.7f, wall)
    // Chinggis Khaan, seated on a pedestal in the middle opening.
    box(p, -0.16f, 0.3f, 0.16f, 0.6f, stone)
    shape(p, bronze, -0.14f to 0.6f, 0.14f to 0.6f, 0.1f to 1.0f, -0.1f to 1.0f)
    box(p, -0.17f, 0.6f, 0.17f, 0.72f, bronze)
    circle(p, bronze, 0f, 1.07f, 0.075f)
    shape(p, bronze, -0.09f to 1.1f, 0.09f to 1.1f, 0f to 1.2f)
    // The stairway, widening toward the square.
    for (k in 0..3) {
        val half = 1.05f + (3 - k) * 0.08f
        box(p, -half, k * 0.075f, half, (k + 1) * 0.075f, if (k % 2 == 0) stone else wall)
    }
    // A mounted warrior on a plinth at each side.
    listOf(-1.55f, 1.55f).forEach { x -> horseman(p, x, if (x < 0) 1f else -1f, stone, bronze) }
}

/** A small bronze rider on a plinth, facing [dir] (1 = right). */
private fun DrawScope.horseman(p: Pen, x: Float, dir: Float, plinth: Color, bronze: Color) {
    box(p, x - 0.26f, 0f, x + 0.26f, 0.34f, plinth)
    drawOval(bronze, p.at(x - 0.2f, 0.62f), Size(0.4f * p.s, 0.16f * p.s))
    listOf(-0.14f, -0.06f, 0.08f, 0.15f).forEach { dx ->
        drawLine(bronze, p.at(x + dx, 0.52f), p.at(x + dx, 0.34f), 0.035f * p.s, StrokeCap.Round)
    }
    shape(p, bronze, x + dir * 0.14f to 0.58f, x + dir * 0.24f to 0.76f, x + dir * 0.32f to 0.74f, x + dir * 0.22f to 0.54f)
    box(p, x - 0.04f, 0.6f, x + 0.04f, 0.82f, bronze)
    circle(p, bronze, x, 0.87f, 0.045f)
    drawLine(bronze, p.at(x + dir * 0.03f, 0.8f), p.at(x + dir * 0.12f, 1.0f), 0.022f * p.s, StrokeCap.Round)
}

// Ulaanbaatar: the Blue Sky Tower (2009), 105 m and 25 floors of blue glass shaped like a sail,
// straight on one side and curved on the other, on a low podium among lower office blocks.
private fun DrawScope.blueSkyTower(p: Pen) {
    val glass = p.color(0xFF3E7CC0)
    val glassLight = p.color(0xFF7FB2E5)
    val frame = p.color(0xFFB9C4CF)
    // Lower blocks either side, then the podium.
    box(p, -1.6f, 0f, -0.75f, 0.85f, p.color(0xFFC9C2B4))
    windowGrid(p, -1.52f, -0.83f, 0.1f, 0.75f, 4, 4, seed = 3)
    box(p, 0.85f, 0f, 1.6f, 1.15f, p.color(0xFFB5BDC6))
    windowGrid(p, 0.93f, 1.52f, 0.1f, 1.05f, 3, 5, seed = 9)
    box(p, -0.8f, 0f, 0.9f, 0.32f, frame)
    // The sail: a straight back edge on the left, a curved front edge meeting it at the top.
    val sail = Path().apply {
        val a = p.at(-0.42f, 0.3f); moveTo(a.x, a.y)
        val top = p.at(-0.42f, 3.25f); lineTo(top.x, top.y)
        val c = p.at(0.72f, 2.3f)
        val b = p.at(0.5f, 0.3f)
        quadraticTo(c.x, c.y, b.x, b.y)
        close()
    }
    drawPath(sail, glass)
    // Sky reflected on the upper glass by day; lit floors by night.
    clipPath(sail) {
        if (!p.night) {
            drawRect(
                Brush.verticalGradient(listOf(glassLight, glass), p.at(0f, 3.2f).y, p.at(0f, 1.6f).y),
                p.at(-0.5f, 3.3f), Size(1.4f * p.s, 1.7f * p.s),
            )
        }
        for (k in 0 until 25) {
            val y = 0.42f + k * 0.112f
            val c = if (p.night && (k * 7) % 5 != 0) Color(0xFFFFD27A).copy(alpha = 0.85f) else frame.copy(alpha = 0.35f)
            drawLine(c, p.at(-0.45f, y), p.at(0.8f, y), (if (p.night) 0.045f else 0.018f) * p.s)
        }
    }
    // The spine along the straight edge, and the tip.
    drawLine(frame, p.at(-0.42f, 0.3f), p.at(-0.42f, 3.25f), 0.04f * p.s)
    drawLine(frame, p.at(-0.42f, 3.25f), p.at(-0.42f, 3.5f), 0.025f * p.s, StrokeCap.Round)
}

// Darkhan: the Morin Khuur statue, a horse-head fiddle many times life size on a plinth:
// a trapezoid sound box, a long neck with two tuning pegs, and the carved horse's head on top.
private fun DrawScope.morinKhuur(p: Pen) {
    val stone = if (p.night) Color(0xFFCFC8B8) else p.color(0xFFD8D1C2)
    val stoneShade = if (p.night) Color(0xFFA59E8E) else p.color(0xFFB0A898)
    val wood = if (p.night) Color(0xFF9A6A3C) else p.color(0xFF7A4A24)
    val woodLight = if (p.night) Color(0xFFC08A52) else p.color(0xFFA0683A)
    val gold = if (p.night) Color(0xFFFFC94D) else p.color(0xFFE0B04A)
    // Stepped plinth.
    box(p, -0.75f, 0f, 0.75f, 0.2f, stoneShade)
    box(p, -0.6f, 0.2f, 0.6f, 0.5f, stone)
    // Sound box: wider at the bottom, with a pale face and a bridge.
    shape(p, wood, -0.46f to 0.5f, 0.46f to 0.5f, 0.38f to 1.35f, -0.38f to 1.35f)
    shape(p, woodLight, -0.38f to 0.58f, 0.38f to 0.58f, 0.31f to 1.27f, -0.31f to 1.27f)
    box(p, -0.14f, 0.8f, 0.14f, 0.85f, wood)
    // Neck and strings.
    box(p, -0.06f, 1.35f, 0.06f, 3.0f, wood)
    listOf(-0.025f, 0.025f).forEach { dx ->
        drawLine(gold, p.at(dx, 0.83f), p.at(dx, 2.85f), 0.012f * p.s)
    }
    // Pegs sticking out to each side.
    drawLine(wood, p.at(-0.22f, 2.72f), p.at(0.22f, 2.72f), 0.05f * p.s, StrokeCap.Round)
    drawLine(wood, p.at(-0.22f, 2.52f), p.at(0.22f, 2.52f), 0.05f * p.s, StrokeCap.Round)
    // The horse's head, facing right: neck curve, muzzle and ears.
    shape(
        p, wood,
        -0.08f to 2.95f, 0.08f to 2.95f, 0.14f to 3.15f, 0.36f to 3.18f, 0.4f to 3.3f,
        0.2f to 3.45f, 0.1f to 3.62f, 0.02f to 3.52f, -0.1f to 3.4f, -0.12f to 3.15f,
    )
    shape(p, wood, 0.0f to 3.5f, 0.06f to 3.72f, 0.1f to 3.55f)
    circle(p, gold, 0.2f, 3.32f, 0.025f)
}

// Kharkhorin: Erdene Zuu Monastery (1585/86), Mongolia's oldest surviving Buddhist monastery.
// Its long white wall is crowned with small stupas (108 were planned), and behind it rise the
// temple halls with their green Chinese-style roofs and a golden finial.
private fun DrawScope.erdeneZuu(p: Pen) {
    val white = if (p.night) Color(0xFFCFC9BA) else p.color(0xFFEDE9DF)
    val shade = if (p.night) Color(0xFFA6A092) else p.color(0xFFCFCABE)
    val roof = p.color(0xFF3F6B4C)
    val roofDark = p.color(0xFF2E5139)
    val wallRed = p.color(0xFF9A3B2A)
    val gold = if (p.night) Color(0xFFFFC94D) else p.color(0xFFE0B04A)
    // The temples behind the wall: a tall middle hall and a lower one to each side.
    listOf(-1.1f to 0.85f, 1.1f to 0.85f).forEach { (x, h) ->
        box(p, x - 0.45f, 0.5f, x + 0.45f, h + 0.2f, wallRed)
        flaredRoof(p, roofDark, 0.6f, h + 0.18f, 0.18f, h + 0.5f, cx = x)
    }
    box(p, -0.55f, 0.5f, 0.55f, 1.35f, wallRed)
    for (k in 0..2) {
        val x = -0.32f + k * 0.32f
        box(p, x - 0.06f, 0.95f, x + 0.06f, 1.22f, p.window)
    }
    flaredRoof(p, roof, 0.82f, 1.32f, 0.28f, 1.72f)
    box(p, -0.32f, 1.7f, 0.32f, 1.86f, wallRed)
    flaredRoof(p, roof, 0.55f, 1.84f, 0.05f, 2.16f)
    box(p, -0.03f, 2.12f, 0.03f, 2.34f, gold)
    circle(p, gold, 0f, 2.38f, 0.055f)
    // The wall, with a gate in the middle and a stupa every so often along the top.
    box(p, -2.45f, 0f, 2.45f, 0.55f, white)
    box(p, -2.45f, 0f, 2.45f, 0.06f, shade)
    box(p, -0.22f, 0f, 0.22f, 0.4f, wallRed)
    var x = -2.35f
    while (x <= 2.36f) {
        stupa(p, x, 0.26f, white, shade, gold, baseY = 0.55f)
        x += 0.235f
    }
}

// Mörön: the deer stones of Uushigiin Uver, a Bronze Age row of carved standing stones. Each is a
// tall slab with a ring near the top, a belt, and flying deer with long curving antlers carved
// slanting up the face.
private fun DrawScope.deerStones(p: Pen) {
    val stone = p.color(0xFF8F8C84)
    val stoneDark = p.color(0xFF6E6B64)
    val carving = p.color(0xFF5A5751)
    // Back row first, smaller and paler, then the front row.
    listOf(-1.45f to 0.95f, -0.55f to 1.05f, 0.4f to 0.9f, 1.3f to 1.0f).forEach { (x, h) ->
        slab(p, x, 0.16f, h, lerp(stone, Color.White, 0.18f), stoneDark, carving, deer = false)
    }
    listOf(-1.7f to 1.35f, -0.95f to 1.9f, 0.0f to 2.25f, 0.95f to 1.7f, 1.75f to 1.25f).forEach { (x, h) ->
        slab(p, x, 0.24f, h, stone, stoneDark, carving, deer = true)
    }
}

/** One standing stone [h] tall and [w] half-wide, leaning very slightly, with its carvings. */
private fun DrawScope.slab(p: Pen, x: Float, w: Float, h: Float, c: Color, side: Color, carving: Color, deer: Boolean) {
    shape(p, c, x - w to 0f, x + w to 0f, x + w * 0.9f to h - 0.06f, x + w * 0.6f to h, x - w * 0.8f to h - 0.04f)
    shape(p, side, x + w to 0f, x + w * 1.18f to 0f, x + w * 1.05f to h - 0.08f, x + w * 0.9f to h - 0.06f)
    if (!deer) return
    val stroke = 0.022f * p.s
    // The ring ("earring") near the top and the belt.
    drawCircle(carving, 0.045f * p.s, p.at(x - w * 0.35f, h - 0.22f), style = Stroke(stroke))
    drawLine(carving, p.at(x - w * 0.85f, h * 0.3f), p.at(x + w * 0.85f, h * 0.3f), stroke * 1.3f)
    // Deer: a slanting body with a long beak-like muzzle and a sweep of antler behind.
    var y = h * 0.38f
    while (y < h - 0.35f) {
        drawLine(carving, p.at(x - w * 0.6f, y), p.at(x + w * 0.55f, y + 0.16f), stroke)
        drawLine(carving, p.at(x + w * 0.55f, y + 0.16f), p.at(x + w * 0.7f, y + 0.1f), stroke)
        drawArc(
            carving, 200f, 120f, false,
            p.at(x - w * 0.5f, y + 0.3f), Size(w * 0.9f * p.s, 0.26f * p.s),
            style = Stroke(stroke),
        )
        y += 0.32f
    }
}

// Moscow: Red Square looking south. Saint Basil's at the end of the square, and to its right the
// Kremlin wall with the Spasskaya Tower; over the wall, the Senate's green dome, the cathedrals'
// golden domes and the white Ivan the Great Bell Tower. The Kremlin is floodlit at night.
private fun DrawScope.redSquare(p: Pen) {
    fun lit(day: Long, night: Long) = if (p.night) Color(night) else p.color(day)
    val brick = lit(0xFFB0503A, 0xFFB65A42)
    val brickDark = lit(0xFF8E3E2D, 0xFF8E4433)
    val white = lit(0xFFEDE6DA, 0xFFE2D8C6)
    val gold = lit(0xFFD9A93A, 0xFFFFC94D)
    val green = p.color(0xFF3F7F5A)
    val star = if (p.night) Color(0xFFFF4A3A) else p.color(0xFFC8281E)
    // Behind the wall: Senate dome, cathedral domes and the bell tower.
    box(p, 3.75f, 0.6f, 4.85f, 1.05f, lit(0xFFE6D3A3, 0xFFE8D6A8))
    drawArc(green, 180f, 180f, true, p.at(3.98f, 1.42f), Size(0.64f * p.s, 0.74f * p.s))
    box(p, 4.28f, 1.38f, 4.32f, 1.62f, white)
    listOf(5.15f to 1.25f, 5.5f to 1.45f, 5.85f to 1.2f).forEach { (x, top) ->
        box(p, x - 0.12f, 0.6f, x + 0.12f, top, white)
        onion(p, gold, x, top, 0.15f)
        cross(p, gold, x, top + 0.34f, 0.14f)
    }
    box(p, 6.2f, 0.6f, 6.62f, 1.5f, white)
    box(p, 6.25f, 1.5f, 6.57f, 2.15f, white)
    box(p, 6.3f, 2.15f, 6.52f, 2.55f, white)
    windowGrid(p, 6.26f, 6.56f, 1.6f, 2.05f, 2, 2, seed = 5)
    onion(p, gold, 6.41f, 2.55f, 0.13f)
    cross(p, gold, 6.41f, 2.86f, 0.14f)
    // The Kremlin wall, with swallowtail merlons.
    box(p, 1.75f, 0f, 7.5f, 0.62f, brick)
    box(p, 1.75f, 0f, 7.5f, 0.08f, brickDark)
    var x = 1.8f
    while (x < 7.45f) {
        shape(p, brick, x to 0.6f, x + 0.12f to 0.6f, x + 0.12f to 0.76f, x + 0.06f to 0.7f, x to 0.76f)
        x += 0.18f
    }
    // Spasskaya Tower: brick base, white-trimmed upper stages, the clock, a green spire and the star.
    val tx = 2.65f
    box(p, tx - 0.42f, 0f, tx + 0.42f, 1.2f, brick)
    box(p, tx - 0.14f, 0f, tx + 0.14f, 0.5f, brickDark)
    box(p, tx - 0.42f, 1.15f, tx + 0.42f, 1.22f, white)
    box(p, tx - 0.34f, 1.22f, tx + 0.34f, 1.82f, brick)
    circle(p, white, tx, 1.52f, 0.2f)
    drawCircle(p.color(0xFF2B2B2B), 0.2f * p.s, p.at(tx, 1.52f), style = Stroke(0.035f * p.s))
    drawLine(p.color(0xFF2B2B2B), p.at(tx, 1.52f), p.at(tx, 1.65f), 0.025f * p.s)
    drawLine(p.color(0xFF2B2B2B), p.at(tx, 1.52f), p.at(tx + 0.1f, 1.52f), 0.025f * p.s)
    box(p, tx - 0.36f, 1.8f, tx + 0.36f, 1.87f, white)
    box(p, tx - 0.24f, 1.87f, tx + 0.24f, 2.3f, brick)
    box(p, tx - 0.07f, 1.95f, tx + 0.07f, 2.2f, p.window)
    shape(p, green, tx - 0.27f to 2.3f, tx + 0.27f to 2.3f, tx to 3.15f)
    starAt(p, star, tx, 3.3f, 0.14f)
    // Saint Basil's at the end of the square.
    saintBasils(p)
    // Paving in front, across the square.
    box(p, -2.2f, -0.22f, 7.5f, 0f, p.color(0xFF8D8780))
    var c = -2.1f
    while (c < 7.4f) {
        drawLine(p.color(0xFF77716A), p.at(c, -0.22f), p.at(c + 0.12f, 0f), 0.012f * p.s)
        c += 0.25f
    }
}

/** A five-pointed star centred at ([x], [y]), [r] to its points. */
internal fun DrawScope.starAt(p: Pen, c: Color, x: Float, y: Float, r: Float) {
    val path = Path()
    for (k in 0 until 10) {
        val a = PI / 2 + k * PI / 5
        val rr = if (k % 2 == 0) r else r * 0.42f
        val o = p.at(x + (cos(a) * rr).toFloat(), y + (sin(a) * rr).toFloat())
        if (k == 0) path.moveTo(o.x, o.y) else path.lineTo(o.x, o.y)
    }
    path.close()
    drawPath(path, c)
}

// Shanghai: Lujiazui seen from the Bund, across the Huangpu. The Oriental Pearl Tower with its
// pink spheres; behind and to the right Jin Mao's pagoda-like tiers, the World Financial Center
// with the opening at its top, and the twisting Shanghai Tower, tallest of all. Lit at night.
private fun DrawScope.lujiazui(p: Pen) {
    val glass = p.color(0xFF7D97B2)
    val glassDark = p.color(0xFF5E7894)
    val pale = if (p.night) Color(0xFFB9B4C8) else p.color(0xFFD9D6DE)
    val pink = if (p.night) Color(0xFFE0558F) else p.color(0xFFC0457A)
    val lit = Color(0xFFFFC56B)
    // Lower towers along the bank.
    listOf(-1.1f to 0.9f, 0.7f to 1.1f, 1.15f to 1.5f, 3.6f to 1.3f, 4.1f to 0.9f, 4.5f to 1.6f).forEachIndexed { i, (x, h) ->
        box(p, x - 0.2f, 0f, x + 0.2f, h, if (i % 2 == 0) glassDark else glass)
        windowGrid(p, x - 0.15f, x + 0.15f, 0.1f, h - 0.1f, 2, (h * 4).toInt(), seed = 20 + i)
    }
    // Shanghai Tower: rounded and tapering, with a spiral groove up its face.
    val st = Path().apply {
        val a = p.at(2.75f, 0f); moveTo(a.x, a.y)
        val c1 = p.at(2.72f, 2.6f); val t1 = p.at(2.95f, 4.6f); quadraticTo(c1.x, c1.y, t1.x, t1.y)
        val t2 = p.at(3.2f, 4.45f); lineTo(t2.x, t2.y)
        val c2 = p.at(3.42f, 2.4f); val b = p.at(3.4f, 0f); quadraticTo(c2.x, c2.y, b.x, b.y)
        close()
    }
    drawPath(st, if (p.night) glassDark else p.color(0xFF8FAAC2))
    drawLine(pale.copy(alpha = 0.5f), p.at(2.8f, 0.4f), p.at(3.18f, 4.3f), 0.02f * p.s)
    if (p.night) for (k in 0 until 18) drawLine(lit.copy(alpha = 0.55f), p.at(2.8f, 0.3f + k * 0.23f), p.at(3.33f, 0.3f + k * 0.23f), 0.03f * p.s)
    // Shanghai World Financial Center: a tapering slab with a trapezoid opening at the top.
    shape(p, glass, 2.0f to 0f, 2.6f to 0f, 2.42f to 4.05f, 2.18f to 4.05f)
    shape(p, p.color(0xFF9DB7D0), 2.22f to 3.62f, 2.38f to 3.62f, 2.4f to 3.9f, 2.2f to 3.9f)
    if (p.night) for (k in 0 until 15) drawLine(lit.copy(alpha = 0.5f), p.at(2.08f, 0.3f + k * 0.22f), p.at(2.5f, 0.3f + k * 0.22f), 0.03f * p.s)
    // Jin Mao Tower: stepped tiers like a pagoda, and a spire.
    var y = 0f
    var half = 0.3f
    var tier = 0
    while (half > 0.06f) {
        val h = if (tier == 0) 1.6f else 0.32f
        box(p, 1.55f - half, y, 1.55f + half, y + h, glassDark)
        box(p, 1.55f - half - 0.03f, y + h - 0.04f, 1.55f + half + 0.03f, y + h, pale)
        if (p.night) box(p, 1.55f - half * 0.6f, y + 0.1f, 1.55f + half * 0.6f, y + h - 0.1f, lit.copy(alpha = 0.45f))
        y += h; half *= 0.78f; tier++
    }
    drawLine(pale, p.at(1.55f, y), p.at(1.55f, y + 0.5f), 0.03f * p.s)
    // Oriental Pearl Tower: three slanting legs, three columns, the two big spheres and a spire.
    listOf(-0.42f, 0.42f).forEach { dx ->
        drawLine(pale, p.at(dx, 0f), p.at(dx * 0.3f, 0.75f), 0.07f * p.s)
    }
    listOf(-0.12f, 0f, 0.12f).forEach { dx -> box(p, dx - 0.04f, 0f, dx + 0.04f, 2.35f, pale) }
    circle(p, pink, 0f, 0.95f, 0.36f)
    drawCircle(Color.White.copy(alpha = 0.25f), 0.12f * p.s, p.at(-0.12f, 1.07f))
    box(p, -0.04f, 1.3f, 0.04f, 3.0f, pale)
    circle(p, pink, 0f, 2.35f, 0.27f)
    drawCircle(Color.White.copy(alpha = 0.25f), 0.09f * p.s, p.at(-0.09f, 2.44f))
    circle(p, pink, 0f, 3.0f, 0.1f)
    drawLine(pale, p.at(0f, 3.05f), p.at(0f, 3.65f), 0.035f * p.s, StrokeCap.Round)
    // The Huangpu across the whole picture, with the far bank's lights reflected at night.
    val water = p.color(0xFF4F6E86)
    drawRect(water, Offset(0f, p.gy), Size(size.width, size.height - p.gy))
    for (k in 0 until 14) {
        val wy = p.gy + (k + 1) * (size.height - p.gy) / 15f
        val wx = ((k * 0.37f) % 1f) * size.width
        drawLine(Color.White.copy(alpha = 0.12f), Offset(wx, wy), Offset(wx + p.s * 0.8f, wy), 0.02f * p.s)
    }
    if (p.night) {
        listOf(0f to pink, 1.55f to lit, 2.3f to lit, 3.05f to lit).forEach { (x, c) ->
            val o = p.at(x, 0f)
            drawRect(
                Brush.verticalGradient(listOf(c.copy(alpha = 0.45f), Color.Transparent), o.y, o.y + p.s * 1.1f),
                Offset(o.x - p.s * 0.12f, o.y), Size(p.s * 0.24f, p.s * 1.1f),
            )
        }
    }
    // The far bank's embankment.
    box(p, -30f, -0.03f, 30f, 0.06f, p.color(0xFF8A8C86))
}

