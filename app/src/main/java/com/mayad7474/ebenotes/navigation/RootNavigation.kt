package com.mayad7474.ebenotes.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.mayad7474.ebenotes.graph.notesGraph

@Composable
fun RootNavigation() {
    val navController = rememberNavController()

    val duration = 550
    val slideDuration = 750

    NavHost(
        navController = navController,
        startDestination = Screen.Home,
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(
                    slideDuration,
                    easing = FastOutSlowInEasing
                )
            ) + fadeIn(animationSpec = tween(duration))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -it },
                animationSpec = tween(slideDuration, easing = FastOutSlowInEasing)
            ) + fadeOut(animationSpec = tween(duration))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -it },
                animationSpec = tween(slideDuration, easing = FastOutSlowInEasing)
            ) + fadeIn(animationSpec = tween(duration))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(slideDuration, easing = FastOutSlowInEasing)
            ) + fadeOut(animationSpec = tween(duration))
        }
    ) {
        notesGraph(navController)
    }
}