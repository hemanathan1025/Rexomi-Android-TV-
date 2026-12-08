
package com.rexomi.tv.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import com.rexomi.tv.presentation.audiosubtitles.AudioSubtitlesScreen
import com.rexomi.tv.presentation.createprofile.CreateProfileScreen
import com.rexomi.tv.presentation.emptyresults.EmptyResultsScreen
import com.rexomi.tv.presentation.error.ErrorScreen
import com.rexomi.tv.presentation.genres.GenresScreen
import com.rexomi.tv.presentation.filters.FiltersScreen
import com.rexomi.tv.presentation.home.HomeScreen
import com.rexomi.tv.presentation.latestmovies.LatestMoviesScreen
import com.rexomi.tv.presentation.loading.LoadingScreen
import com.rexomi.tv.presentation.moviedetails.MovieDetailsScreen
import com.rexomi.tv.presentation.mylist.MyListScreen
import com.rexomi.tv.presentation.nonetwork.NoNetworkScreen
import com.rexomi.tv.presentation.player.PlayerScreen
import com.rexomi.tv.presentation.popularcontent.PopularContentScreen
import com.rexomi.tv.presentation.profile.ProfileScreen
import com.rexomi.tv.presentation.profileselection.ProfileSelectionScreen
import com.rexomi.tv.presentation.search.SearchScreen
import com.rexomi.tv.presentation.splash.SplashScreen
import com.rexomi.tv.presentation.trending.TrendingScreen
import com.rexomi.tv.presentation.tvdetails.TVDetailsScreen
import com.rexomi.tv.core.profile.RexomiProfiles
import com.rexomi.tv.core.profile.RexomiProfile

@Composable
fun AppNavigation() {

    val navController = rememberNavController()
    val appContext = LocalContext.current.applicationContext
    var profilesLoaded by remember { mutableStateOf(false) }
    var splashFinished by remember { mutableStateOf(false) }
    var pendingHomeShortcut by remember { mutableStateOf<String?>(null) }
    var profileBeingEdited by remember { mutableStateOf<RexomiProfile?>(null) }
    LaunchedEffect(appContext) {
        RexomiProfiles.load(appContext)
        profilesLoaded = true
    }
    LaunchedEffect(profilesLoaded, splashFinished) {
        if (profilesLoaded && splashFinished && navController.currentDestination?.route == ScreenRoutes.Splash) {
            navController.navigate(ScreenRoutes.ProfileSelection) {
                popUpTo(ScreenRoutes.Splash) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val goBack: () -> Unit = {
        if (!navController.popBackStack()) {
            navController.navigate(ScreenRoutes.Home)
        }
    }
    val topLevelRoutes = setOf(
        ScreenRoutes.Home,
        ScreenRoutes.Search,
        ScreenRoutes.LatestMovies,
        ScreenRoutes.PopularContent,
        ScreenRoutes.MyList
    )
    val navigateTo: (String) -> Unit = { route ->
        if (route in topLevelRoutes) {
            if (route == ScreenRoutes.Home && navController.currentDestination?.route != ScreenRoutes.Home) {
                pendingHomeShortcut = ScreenRoutes.Home
            }
            navController.navigate(route) {
                popUpTo(ScreenRoutes.Home) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        } else {
            navController.navigate(route)
        }
    }

    NavHost(
        navController = navController,
        startDestination = ScreenRoutes.Splash
    ) {

        composable(ScreenRoutes.Splash) {
            SplashScreen(onFinished = { splashFinished = true })
        }

        composable(ScreenRoutes.ProfileSelection) {
            ProfileSelectionScreen(
                onSelectProfile = {
                    val returnedToHome = navController.popBackStack(ScreenRoutes.Home, inclusive = false)
                    if (!returnedToHome) {
                        navController.navigate(ScreenRoutes.Home) {
                            popUpTo(ScreenRoutes.ProfileSelection) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                },
                onAddProfile = {
                    profileBeingEdited = null
                    navigateTo(ScreenRoutes.CreateProfile)
                },
                onBack = goBack
            )
        }

        composable(ScreenRoutes.Profile) {
            ProfileScreen(
                onMyList = { navigateTo(ScreenRoutes.MyList) },
                onAddProfile = {
                    profileBeingEdited = null
                    navigateTo(ScreenRoutes.CreateProfile)
                },
                onEditProfile = { profile ->
                    profileBeingEdited = profile
                    navigateTo(ScreenRoutes.CreateProfile)
                },
                onBack = goBack,
            )
        }

        composable(ScreenRoutes.Home) {
            HomeScreen(
                shortcutRoute = pendingHomeShortcut,
                onShortcutHandled = { pendingHomeShortcut = null },
                onNavigate = { route ->
                    navigateTo(route)
                }
            )
        }

        composable(ScreenRoutes.Search) {
            SearchScreen(
                onNavigate = { route ->
                    navigateTo(route)
                },
                onBack = goBack
            )
        }

        composable(
            route = "${ScreenRoutes.TVDetails}?id={id}",
            arguments = listOf(androidx.navigation.navArgument("id") { defaultValue = "" })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id").orEmpty()
            TVDetailsScreen(
                seriesId = id.ifEmpty { "1399" },
                onNavigate = { route -> navigateTo(route) },
                onBack = goBack
            )
        }

        composable(
            route = "${ScreenRoutes.MovieDetails}?id={id}",
            arguments = listOf(androidx.navigation.navArgument("id") { defaultValue = "" })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id").orEmpty()
            MovieDetailsScreen(
                movieId = id.ifEmpty { "550" },
                onNavigate = { route -> navigateTo(route) },
                onBack = goBack
            )
        }

        composable(
            route = "${ScreenRoutes.Player}?contentId={contentId}&title={title}",
            arguments = listOf(
                androidx.navigation.navArgument("contentId") { defaultValue = "sample_30s" },
                androidx.navigation.navArgument("title") { defaultValue = "Sample 30s MP4" },
            ),
        ) { backStackEntry ->
            PlayerScreen(
                contentId = backStackEntry.arguments?.getString("contentId").orEmpty(),
                title = backStackEntry.arguments?.getString("title").orEmpty(),
                onBack = goBack,
            )
        }

        composable(ScreenRoutes.CreateProfile) {
            CreateProfileScreen(
                profile = profileBeingEdited,
                onComplete = {
                    navController.popBackStack()
                    profileBeingEdited = null
                },
                onBack = {
                    goBack()
                },
            )
        }

        composable(ScreenRoutes.Trending) {
            TrendingScreen(
                onNavigate = { route ->
                    navigateTo(route)
                }
            )
        }

        composable(ScreenRoutes.LatestMovies) {
            LatestMoviesScreen(
                onNavigate = { route ->
                    navigateTo(route)
                }
            )
        }

        composable(ScreenRoutes.PopularContent) {
            PopularContentScreen(
                onNavigate = { route ->
                    navigateTo(route)
                }
            )
        }

        composable(ScreenRoutes.Genres) {
            GenresScreen(
                onNavigate = { route ->
                    navigateTo(route)
                }
            )
        }

        composable(ScreenRoutes.Filters) {
            FiltersScreen(
                onNavigate = { route -> navigateTo(route) },
                onBack = goBack,
            )
        }

        composable(ScreenRoutes.MyList) {
            MyListScreen(
                onNavigate = { route ->
                    navigateTo(route)
                }
            )
        }

        composable(ScreenRoutes.AudioSubtitles) {
            AudioSubtitlesScreen(
                onBack = goBack
            )
        }

        composable(ScreenRoutes.Loading) {
            LoadingScreen(
                onNavigate = { route ->
                    navigateTo(route)
                }
            )
        }

        composable(ScreenRoutes.EmptyResults) {
            EmptyResultsScreen(
                onNavigate = { route ->
                    navigateTo(route)
                },
                onBack = goBack
            )
        }

        composable(ScreenRoutes.Error) {
            ErrorScreen(onBack = goBack, onRetry = goBack)
        }

        composable(ScreenRoutes.NoNetwork) {
            NoNetworkScreen(
                onConnected = { navigateTo(ScreenRoutes.Home) },
                onBack = goBack
            )
        }
    }
}
