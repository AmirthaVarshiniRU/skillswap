package com.example.skillswap

data class Skill(
    val id: String = "", // Unique ID for Firebase
    val userId: String = "", // ID of the user who created it
    val userName: String = "",
    val skillName: String = "",
    val description: String = "",
    val category: String = "General",
    val level: String = "Intermediate",
    var distance: String = "2.5 km away",
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val isVerified: Boolean = false
)
