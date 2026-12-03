package org.mnweather.data

import java.time.Instant

/** A kind of value that can be filled in from another source. Names are stored in [WeatherData.filledParts]. */
enum class FillPart { FEELS_LIKE, HUMIDITY, PRESSURE, WIND, UV, VISIBILITY, PRECIPITATION, SUN, HOURS }

/**
 * Like Breezy Weather: when the chosen source has no value for something (NAMEM gives no
 * humidity, pressure, UV or visibility in its forecast, for example), the value is taken from
 * another source (Open-Meteo) for the same time, so no tile or page goes missing. Only empty
 * values are filled; nothing the chosen source gave is replaced.
 */
object GapFill {
    fun fill(main: WeatherData, extra: WeatherData): WeatherData {
        val filled = mutableSetOf<FillPart>()

        /** The main value, or the extra one, noting [part] when the extra one was used. */
        fun <T> pick(mine: T?, theirs: T?, part: FillPart): T? {
            if (mine != null || theirs == null) return mine
            filled += part
            return theirs
        }

        val c = main.current
        val e = extra.current
        val current = c.copy(
            feelsLikeC = pick(c.feelsLikeC, e.feelsLikeC, FillPart.FEELS_LIKE),
            humidityPct = pick(c.humidityPct, e.humidityPct, FillPart.HUMIDITY),
            pressureHpa = pick(c.pressureHpa, e.pressureHpa, FillPart.PRESSURE),
            // Speed and direction go together, from one source.
            windMs = pick(c.windMs, e.windMs, FillPart.WIND),
            windFromDeg = if (c.windMs != null) c.windFromDeg else c.windFromDeg ?: e.windFromDeg,
            uvIndex = pick(c.uvIndex, e.uvIndex, FillPart.UV),
            visibilityKm = pick(c.visibilityKm, e.visibilityKm, FillPart.VISIBILITY),
        )

        // Hours line up by their start time: NAMEM's three-hour steps fall on Open-Meteo's hours.
        val extraHours = extra.hourly.associateBy { it.epochSec }
        val hourly = main.hourly.map { h ->
            val x = extraHours[h.epochSec] ?: return@map h
            h.copy(
                precipPct = pick(h.precipPct, x.precipPct, FillPart.PRECIPITATION),
                feelsLikeC = pick(h.feelsLikeC, x.feelsLikeC, FillPart.FEELS_LIKE),
                humidityPct = pick(h.humidityPct, x.humidityPct, FillPart.HUMIDITY),
                pressureHpa = pick(h.pressureHpa, x.pressureHpa, FillPart.PRESSURE),
                windMs = pick(h.windMs, x.windMs, FillPart.WIND),
                windFromDeg = if (h.windMs != null) h.windFromDeg else h.windFromDeg ?: x.windFromDeg,
                uvIndex = pick(h.uvIndex, x.uvIndex, FillPart.UV),
                visibilityKm = pick(h.visibilityKm, x.visibilityKm, FillPart.VISIBILITY),
            )
        }

        // Every hour of every day: hours the chosen source doesn't give at all are taken whole from the other
        // source. That is the hours before its forecast starts (NAMEM's can start hours from now), between
        // NAMEM's three-hour steps, and after its last hour (AccuWeather gives 12, NAMEM a few days). The
        // source's own hours stay where they are. Hours that have ended are dropped later ([trimmedTo]).
        val own = main.hourly.mapTo(HashSet()) { it.epochSec }
        val other = extra.hourly.filter { it.epochSec !in own }
        if (other.isNotEmpty()) filled += FillPart.HOURS

        // Days line up by calendar date in the place's own time zone.
        val zone = main.zone()
        val extraZone = extra.zone()
        val extraDays = extra.daily.associateBy { Instant.ofEpochSecond(it.epochSec).atZone(extraZone).toLocalDate() }
        val daily = main.daily.map { d ->
            val x = extraDays[Instant.ofEpochSecond(d.epochSec).atZone(zone).toLocalDate()] ?: return@map d
            d.copy(
                precipPct = pick(d.precipPct, x.precipPct, FillPart.PRECIPITATION),
                precipMm = pick(d.precipMm, x.precipMm, FillPart.PRECIPITATION),
                uvMax = pick(d.uvMax, x.uvMax, FillPart.UV),
                sunriseSec = pick(d.sunriseSec, x.sunriseSec, FillPart.SUN),
                sunsetSec = pick(d.sunsetSec, x.sunsetSec, FillPart.SUN),
                feelsMinC = pick(d.feelsMinC, x.feelsMinC, FillPart.FEELS_LIKE),
                feelsMaxC = pick(d.feelsMaxC, x.feelsMaxC, FillPart.FEELS_LIKE),
                windMaxMs = pick(d.windMaxMs, x.windMaxMs, FillPart.WIND),
                windFromDeg = if (d.windMaxMs != null) d.windFromDeg else d.windFromDeg ?: x.windFromDeg,
            )
        }

        if (filled.isEmpty()) return main
        return main.copy(
            current = current,
            hourly = (hourly + other).sortedBy { it.epochSec },
            daily = daily,
            filledFrom = extra.sourceId,
            filledParts = FillPart.entries.filter { it in filled }.map { it.name },
        )
    }
}
