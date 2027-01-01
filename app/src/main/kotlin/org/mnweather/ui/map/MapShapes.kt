package org.mnweather.ui.map

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min

/** A point on the map: [x] is the longitude and [y] the latitude, in degrees. */
internal class GeoPoint(val x: Float, val y: Float)

/** One line of a shapes file: a country, border or lake, as its corner points. */
internal class Shape(val kind: String, val points: List<GeoPoint>)

/**
 * The map's shapes, simplified to what shows at a phone's size: Mongolia, its aimag borders and
 * its biggest lakes, from Natural Earth (public domain), and Ulaanbaatar's rivers and main roads,
 * from OpenStreetMap.
 */
internal object MapShapes {
    val mongolia: List<Shape> by lazy { read("map-mongolia.tsv") }
    val ulaanbaatar: List<Shape> by lazy { read("map-ulaanbaatar.tsv") }

    private fun read(file: String): List<Shape> =
        checkNotNull(MapShapes::class.java.getResourceAsStream("/org/mnweather/$file")) { file }.bufferedReader().useLines { lines ->
            lines.filter { it.isNotEmpty() }.map { line ->
                val (kind, points) = line.split('\t')
                Shape(kind, points.split(' ').map { p -> p.split(',').let { GeoPoint(it[0].toFloat(), it[1].toFloat()) } })
            }.toList()
        }
}

/** The part of the world a map shows, in degrees. */
internal class GeoBox(val west: Float, val south: Float, val east: Float, val north: Float) {
    companion object {
        val MONGOLIA = GeoBox(87.5f, 41.4f, 120.1f, 52.3f)

        /** The city itself; Nalaikh and the airport lie outside. */
        val ULAANBAATAR = GeoBox(106.765f, 47.845f, 107.035f, 47.975f)
    }
}

/**
 * Fits [box] into [size], centered. Degrees of longitude are narrowed by the latitude, which
 * keeps shapes true enough over an area this small.
 */
internal class Projection(box: GeoBox, private val size: Size) {
    private val midX = (box.west + box.east) / 2
    private val midY = (box.south + box.north) / 2
    private val narrowing = cos(midY * PI.toFloat() / 180)
    private val scale = min(size.width / ((box.east - box.west) * narrowing), size.height / (box.north - box.south))

    fun at(lat: Double, lon: Double) = at(lon.toFloat(), lat.toFloat())

    fun at(x: Float, y: Float) = Offset(size.width / 2 + (x - midX) * narrowing * scale, size.height / 2 - (y - midY) * scale)

    /** The other way round: the longitude (x) and latitude (y) under a point of the map. */
    fun geo(at: Offset) = Offset(midX + (at.x - size.width / 2) / (narrowing * scale), midY - (at.y - size.height / 2) / scale)

    fun path(shape: Shape, closed: Boolean) = Path().apply {
        shape.points.forEachIndexed { i, p ->
            val o = at(p.x, p.y)
            if (i == 0) moveTo(o.x, o.y) else lineTo(o.x, o.y)
        }
        if (closed) close()
    }
}
