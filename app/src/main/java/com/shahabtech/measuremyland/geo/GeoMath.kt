package com.shahabtech.measuremyland.geo

import android.location.Location
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** A lat/lng pair, kept free of any maps-library type so geometry stays testable and offline. */
data class GeoPoint(val lat: Double, val lng: Double)

object GeoMath {
    private const val EARTH_RADIUS_M = 6_371_009.0 // mean earth radius, same constant the maps utils library uses
    private const val SQ_FT_PER_SQ_M = 10.763910416709722
    private const val SQ_FT_PER_ACRE = 43_560.0
    private const val SQ_FT_PER_SQ_YARD = 9.0
    private const val SQ_M_PER_HECTARE = 10_000.0
    private const val FEET_PER_METER = 3.280839895013123

    /**
     * Area of a closed polygon on a sphere, in square meters.
     * The Chamberlain and Duquette spherical excess formula, the same method
     * used by the Google Maps utility library's computeArea. Needs 3+ points;
     * anything less is zero. Computed fully on-device, no network, no API key.
     */
    fun polygonAreaSqMeters(points: List<GeoPoint>): Double {
        val size = points.size
        if (size < 3) return 0.0
        var total = 0.0
        var prev = points[size - 1]
        var prevTanLat = tan((Math.PI / 2 - Math.toRadians(prev.lat)) / 2)
        var prevLng = Math.toRadians(prev.lng)
        for (point in points) {
            val tanLat = tan((Math.PI / 2 - Math.toRadians(point.lat)) / 2)
            val lng = Math.toRadians(point.lng)
            total += polarTriangleArea(tanLat, lng, prevTanLat, prevLng)
            prevTanLat = tanLat
            prevLng = lng
            prev = point
        }
        // polarTriangleArea already carries the factor 2 of the spherical
        // excess, so the sum scales by R^2 directly. Verified numerically
        // against an octant of the sphere and known-size test plots.
        return abs(total * EARTH_RADIUS_M * EARTH_RADIUS_M)
    }

    private fun polarTriangleArea(tan1: Double, lng1: Double, tan2: Double, lng2: Double): Double {
        val deltaLng = lng1 - lng2
        val t = tan1 * tan2
        return 2 * atan2(t * sin(deltaLng), 1 + t * cos(deltaLng))
    }

    private fun tan(x: Double): Double = kotlin.math.tan(x)

    /** Perimeter of the closed polygon in meters (last point connects back to the first). */
    fun polygonPerimeterMeters(points: List<GeoPoint>): Double {
        if (points.size < 2) return 0.0
        var total = 0.0
        val results = FloatArray(1)
        val n = points.size
        val edges = if (n >= 3) n else n - 1
        for (i in 0 until edges) {
            val p1 = points[i]
            val p2 = points[(i + 1) % n]
            Location.distanceBetween(p1.lat, p1.lng, p2.lat, p2.lng, results)
            total += results[0]
        }
        return total
    }

    /** Geodesic distance between two points in meters. */
    fun distanceMeters(a: GeoPoint, b: GeoPoint): Double {
        val results = FloatArray(1)
        Location.distanceBetween(a.lat, a.lng, b.lat, b.lng, results)
        return results[0].toDouble()
    }

    fun sqMetersToSqFt(sqMeters: Double): Double = sqMeters * SQ_FT_PER_SQ_M

    /** All display units for one area, following the chosen Marla standard. */
    data class AreaUnits(
        val sqMeters: Double,
        val sqFt: Double,
        val sqYards: Double,
        val marla: Double,
        val kanal: Double,
        val acre: Double,
        val hectare: Double
    )

    fun areaUnits(sqMeters: Double, marlaSqFt: Double): AreaUnits {
        val sqFt = sqMetersToSqFt(sqMeters)
        val marla = if (marlaSqFt > 0) sqFt / marlaSqFt else 0.0
        return AreaUnits(
            sqMeters = sqMeters,
            sqFt = sqFt,
            sqYards = sqFt / SQ_FT_PER_SQ_YARD,
            marla = marla,
            kanal = marla / 20.0, // 1 Kanal = 20 Marla in both Pakistani standards
            acre = sqFt / SQ_FT_PER_ACRE,
            hectare = sqMeters / SQ_M_PER_HECTARE
        )
    }

    fun metersToFeet(meters: Double): Double = meters * FEET_PER_METER

    /** Haversine fallback distance, kept for reference/testing without Android Location. */
    fun haversineMeters(a: GeoPoint, b: GeoPoint): Double {
        val dLat = Math.toRadians(b.lat - a.lat)
        val dLng = Math.toRadians(b.lng - a.lng)
        val lat1 = Math.toRadians(a.lat)
        val lat2 = Math.toRadians(b.lat)
        val h = sin(dLat / 2) * sin(dLat / 2) + cos(lat1) * cos(lat2) * sin(dLng / 2) * sin(dLng / 2)
        return 2 * EARTH_RADIUS_M * atan2(sqrt(h), sqrt(1 - h))
    }
}
