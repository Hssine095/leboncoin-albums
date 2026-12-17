package fr.leboncoin.androidrecruitmenttestapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import fr.leboncoin.androidrecruitmenttestapp.utils.AnalyticsHelper
import fr.leboncoin.feature.albums.AlbumsRoute
import fr.leboncoin.feature.albums.AlbumsScreen
import fr.leboncoin.feature.details.DetailsRoute
import fr.leboncoin.feature.details.DetailsScreen

@Composable
fun AppNavHost(analyticsHelper: AnalyticsHelper) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = AlbumsRoute) {
        composable<AlbumsRoute> {
            AlbumsScreen(
                onItemSelected = { album ->
                    analyticsHelper.trackSelection(album.id.toString())
                    navController.navigate(DetailsRoute(albumId = album.id))
                },
            )
        }
        composable<DetailsRoute> {
            LaunchedEffect(Unit) {
                analyticsHelper.trackScreenView("Details")
            }
            DetailsScreen()
        }
    }
}