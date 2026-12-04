
package com.rexomi.tv.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay

import com.rexomi.tv.presentation.audiosubtitles.AudioSubtitlesScreen
import com.rexomi.tv.presentation.createprofile.CreateProfileScreen
import com.rexomi.tv.presentation.emptyresults.EmptyResultsScreen
import com.rexomi.tv.presentation.error.ErrorScreen
import com.rexomi.tv.presentation.filters.FiltersScreen
import com.rexomi.tv.presentation.genres.GenresScreen
import com.rexomi.tv.presentation.home.HomeScreen
import com.rexomi.tv.presentation.latestmovies.LatestMoviesScreen
import com.rexomi.tv.presentation.loading.LoadingScreen
import com.rexomi.tv.presentation.moviedetails.MovieDetailsScreen
import com.rexomi.tv.presentation.mylist.MyListScreen
import com.rexomi.tv.presentation.nonetwork.NoNetworkScreen
import com.rexomi.tv.presentation.player.PlayerScreen
import com.rexomi.tv.presentation.popularcontent.PopularContentScreen
import com.rexomi.tv.presentation.profileselection.ProfileSelectionScreen
import com.rexomi.tv.presentation.search.SearchScreen
import com.rexomi.tv.presentation.splash.SplashScreen
import com.rexomi.tv.presentation.trending.TrendingScreen
import com.rexomi.tv.presentation.tvdetails.TVDetailsScreen

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = ScreenRoutes.Splash
    ) {

        // Splash Screen
        composable(ScreenRoutes.Splash) {
            SplashScreen()

            LaunchedEffect(Unit) {
                delay(3000)

                navController.navigate(ScreenRoutes.ProfileSelection) {
                    popUpTo(ScreenRoutes.Splash) {
                        inclusive = true
                    }
                }
            }
        }

        // Profile Selection Screen
        composable(ScreenRoutes.ProfileSelection) {
            ProfileSelectionScreen(
                onProfileSelected = { _ ->
                    navController.navigate(ScreenRoutes.Home) {
                        popUpTo(ScreenRoutes.ProfileSelection) {
                            inclusive = true
                        }
                    }
                },
                onAddProfileClick = {
                    navController.navigate(ScreenRoutes.CreateProfile)
                }
            )
        }

        // Create Profile Screen
        composable(ScreenRoutes.CreateProfile) {
            CreateProfileScreen(
                onSave = { profileName ->
                    navController.popBackStack()
                },
                onCancel = {
                    navController.popBackStack()
                }
            )
        }

        // Home Screen
        composable(ScreenRoutes.Home) {
            HomeScreen(onNavigate = navController::navigate)
        }

        // TV Details
        composable(ScreenRoutes.TVDetails) {
            TVDetailsScreen()
        }

        // Search
        composable(ScreenRoutes.Search) {
            SearchScreen()
        }

        // Player
        composable(ScreenRoutes.Player) {
            PlayerScreen()
        }

        // Trending
        composable(ScreenRoutes.Trending) {
            TrendingScreen(onNavigate = navController::navigate)
        }

        // Latest Movies
        composable(ScreenRoutes.LatestMovies) {
            LatestMoviesScreen(onNavigate = navController::navigate)
        }

        // Popular Content
        composable(ScreenRoutes.PopularContent) {
            PopularContentScreen(onNavigate = navController::navigate)
        }

        // Movie Details
        composable(ScreenRoutes.MovieDetails) {
            MovieDetailsScreen()
        }

        // Genres
        composable(ScreenRoutes.Genres) {
            GenresScreen(onNavigate = navController::navigate)
        }

        // Filters
        composable(ScreenRoutes.Filters) {
            FiltersScreen()
        }

        // My List
        composable(ScreenRoutes.MyList) {
            MyListScreen(onNavigate = navController::navigate)
        }

        // Audio and Subtitles
        composable(ScreenRoutes.AudioSubtitles) {
            AudioSubtitlesScreen()
        }

        // Loading
        composable(ScreenRoutes.Loading) {
            LoadingScreen(onNavigate = navController::navigate)
        }

        // Empty Results
        composable(ScreenRoutes.EmptyResults) {
            EmptyResultsScreen()
        }

        // Error
        composable(ScreenRoutes.Error) {
            ErrorScreen()
        }

        // No Network
        composable(ScreenRoutes.NoNetwork) {
            NoNetworkScreen()
        }
    }
}
