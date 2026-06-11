package com.ondrnovy.sporttracker.core.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ondrnovy.sporttracker.feature.add.AddActivityRoute
import com.ondrnovy.sporttracker.feature.list.ActivityListRoute

/**
 * App navigation graph.
 *
 * The list is the start destination – the user lands directly on their data and adds a
 * new record through the list's FAB. See README for the reasoning behind this flow.
 */
@Composable
fun SportTrackerNavHost(
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = Destinations.ACTIVITY_LIST,
        enterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(250))
        },
        exitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(250))
        },
        popEnterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(250))
        },
        popExitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(250))
        },
    ) {
        composable(Destinations.ACTIVITY_LIST) {
            ActivityListRoute(
                onAddActivity = { navController.navigate(Destinations.ADD_ACTIVITY) },
            )
        }
        composable(Destinations.ADD_ACTIVITY) {
            AddActivityRoute(
                onNavigateBack = { navController.popBackStack() },
            )
        }
    }
}
