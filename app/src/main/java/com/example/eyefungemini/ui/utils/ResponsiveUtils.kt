package com.example.eyefungemini.ui.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Get screen dimensions for responsive layout
 */
@Composable
fun getScreenDimensions(): ScreenDimensions {
    val configuration = LocalConfiguration.current
    return ScreenDimensions(
        width = configuration.screenWidthDp.dp,
        height = configuration.screenHeightDp.dp,
        density = configuration.densityDpi / 160f
    )
}

data class ScreenDimensions(
    val width: Dp,
    val height: Dp,
    val density: Float
) {
    val isTablet: Boolean
        get() = width.value >= 600
    
    val isLargeScreen: Boolean
        get() = width.value >= 840
    
    // Calculate responsive sizes based on screen height (for vertical layout)
    fun responsiveSizeByHeight(base: Float): Float {
        // Use height for vertical layouts to ensure everything fits
        return when {
            height.value >= 800 -> base * 1.0f   // Large height
            height.value >= 600 -> base * 0.85f  // Medium height
            height.value >= 480 -> base * 0.7f   // Small height
            else -> base * 0.6f                  // Very small height
        }
    }
    
    // Calculate responsive sizes based on screen width (for horizontal layout)
    fun responsiveSizeByWidth(base: Float): Float {
        return when {
            width.value >= 1920 -> base * 1.2f  // Large displays
            width.value >= 1280 -> base * 1.0f   // Standard
            width.value >= 1024 -> base * 0.9f   // Medium
            else -> base * 0.8f                   // Small
        }
    }
    
    fun responsiveDp(base: Float): Dp {
        return responsiveSizeByWidth(base).dp
    }
    
    fun responsiveDpByHeight(base: Float): Dp {
        return responsiveSizeByHeight(base).dp
    }
}

/**
 * Calculate responsive font size
 */
@Composable
fun responsiveFontSize(base: Float): Float {
    val dimensions = getScreenDimensions()
    return dimensions.responsiveSizeByWidth(base)
}

/**
 * Calculate responsive spacing
 */
@Composable
fun responsiveSpacing(base: Float): Dp {
    val dimensions = getScreenDimensions()
    return dimensions.responsiveDp(base)
}

