package com.example.skillswap

data class RequestItem(
    val id: String = "", // Added for Firebase document ID
    val userName: String = "",
    val requestText: String = "",
    val status: String = "Pending",
    val senderId: String = "",
    val receiverId: String = ""
)
