package com.example.skillswap

import kotlin.math.sqrt

object LocationUtils {

    // Simple Mock Geocoder: Maps city names to Lat/Lng
    private val cityCoordinates = mapOf(
        "chennai" to Pair(13.0827, 80.2707),
        "bangalore" to Pair(12.9716, 77.5946),
        "mumbai" to Pair(19.0760, 72.8777),
        "delhi" to Pair(28.6139, 77.2090),
        "coimbatore" to Pair(11.0168, 76.9558),
        "madurai" to Pair(9.9252, 78.1198)
    )

    fun getCoordinates(city: String): Pair<Double, Double> {
        return cityCoordinates[city.lowercase()] ?: Pair(13.0, 80.0) // Default to Chennai area
    }

    /**
     * Calculates Euclidean Distance between two points (lat, lng)
     */
    fun calculateEuclideanDistance(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val dLat = lat2 - lat1
        val dLng = lng2 - lng1
        return sqrt(dLat * dLat + dLng * dLng) * 111.0 // Approx conversion to km
    }
}
