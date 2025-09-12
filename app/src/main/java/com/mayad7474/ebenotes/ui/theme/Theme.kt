package com.mayad7474.ebenotes.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.mayad7474.theme.DarkColors
import com.mayad7474.theme.LightColors
import com.mayad7474.theme.Orientation
import com.mayad7474.theme.ProvideAppUtils
import com.mayad7474.theme.WindowSize
import com.mayad7474.theme.WindowSizeClass
import com.mayad7474.theme.compactDimensions
import com.mayad7474.theme.largeDimensions
import com.mayad7474.theme.mediumDimensions
import com.mayad7474.theme.smallDimensions
import com.mayad7474.theme.typographyBig
import com.mayad7474.theme.typographyCompact
import com.mayad7474.theme.typographyMedium
import com.mayad7474.theme.typographySmall

@Composable
fun EBENotesTheme(
    windowSizeClass: WindowSizeClass,
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) DarkColors else LightColors
        }

        darkTheme -> DarkColors
        else -> LightColors
    }

    val orientation = when {
        windowSizeClass.width.size > windowSizeClass.height.size -> Orientation.Landscape
        else -> Orientation.Portrait
    }

    val sizeThatMatters = when (orientation) {
        Orientation.Portrait -> windowSizeClass.width
        else -> windowSizeClass.height
    }

    val dimensions = when (sizeThatMatters) {
        is WindowSize.Small -> smallDimensions
        is WindowSize.Compact -> compactDimensions
        is WindowSize.Medium -> mediumDimensions
        else -> largeDimensions
    }

    val typography = when (sizeThatMatters) {
        is WindowSize.Small -> typographySmall
        is WindowSize.Compact -> typographyCompact
        is WindowSize.Medium -> typographyMedium
        else -> typographyBig
    }

    ProvideAppUtils(dimensions = dimensions, orientation = orientation) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}