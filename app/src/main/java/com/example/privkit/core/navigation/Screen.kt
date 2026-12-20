package com.example.privkit.core.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed class Screen {
    @Serializable
    data object MediaCleanerRoute: Screen()
}