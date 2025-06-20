package com.example.mappccc.domain.model

data class NavigationState(
    val isNavigating: Boolean = false,
    val currentRoute: Route? = null,
    val remainingDistance: Double = 0.0,
    val remainingTime: Long = 0L,
    val isFirstTimeInitialization: Boolean = false,
)