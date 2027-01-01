package com.jommalay.learning.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.jommalay.learning.presentation.components.JomNavigationBar
import com.jommalay.learning.presentation.components.JomNavigationRail
import com.jommalay.learning.presentation.theme.Sizes

/** The frame around every screen: tabs at the bottom on phones, at the side on wide screens. */
@Composable
fun JomMalayRoot() {
    val navController = rememberNavController()
    val currentEntry by navController.currentBackStackEntryAsState()
    val selected = TopLevelDestination.entries.firstOrNull { tab ->
        currentEntry?.destination?.hierarchy?.any { it.hasRoute(tab.graph::class) } == true
    }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val wide = maxWidth >= Sizes.railBreakpoint
        Row(Modifier.fillMaxSize()) {
            // Lessons and other full screens have no tab, so they get the whole window.
            if (wide && selected != null) {
                JomNavigationRail(selected = selected, onSelect = navController::openTab)
            }
            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    if (!wide && selected != null) {
                        JomNavigationBar(selected = selected, onSelect = navController::openTab)
                    }
                },
            ) { padding ->
                JomNavHost(
                    navController = navController,
                    modifier = Modifier
                        .padding(padding)
                        .consumeWindowInsets(padding),
                )
            }
        }
    }
}

/** Opens a tab where the user left it, and keeps Home at the bottom of the back stack. */
fun NavHostController.openTab(tab: TopLevelDestination) {
    navigate(tab.graph) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
