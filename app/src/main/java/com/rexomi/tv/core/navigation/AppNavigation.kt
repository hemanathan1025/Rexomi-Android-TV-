package com.rexomi.tv.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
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
        startDestination = ScreenRoutes.Home,
    ) {
        composable(ScreenRoutes.Splash) { SplashScreen() }
        composable(ScreenRoutes.ProfileSelection) { ProfileSelectionScreen() }
        composable(ScreenRoutes.Home) { HomeScreen(onNavigate = navController::navigate) }
        composable(ScreenRoutes.TVDetails) { TVDetailsScreen() }
        composable(ScreenRoutes.Search) { SearchScreen() }
        composable(ScreenRoutes.Player) { PlayerScreen() }
        composable(ScreenRoutes.CreateProfile) { CreateProfileScreen() }
        composable(ScreenRoutes.Trending) { TrendingScreen(onNavigate = navController::navigate) }
        composable(ScreenRoutes.LatestMovies) { LatestMoviesScreen(onNavigate = navController::navigate) }
        composable(ScreenRoutes.PopularContent) { PopularContentScreen(onNavigate = navController::navigate) }
        composable(ScreenRoutes.MovieDetails) { MovieDetailsScreen() }
        composable(ScreenRoutes.Genres) { GenresScreen(onNavigate = navController::navigate) }
        composable(ScreenRoutes.Filters) { FiltersScreen() }
        composable(ScreenRoutes.MyList) { MyListScreen(onNavigate = navController::navigate) }
        composable(ScreenRoutes.AudioSubtitles) { AudioSubtitlesScreen() }
        composable(ScreenRoutes.Loading) { LoadingScreen(onNavigate = navController::navigate) }
        composable(ScreenRoutes.EmptyResults) { EmptyResultsScreen() }
        composable(ScreenRoutes.Error) { ErrorScreen() }
        composable(ScreenRoutes.NoNetwork) { NoNetworkScreen() }
    }
}
