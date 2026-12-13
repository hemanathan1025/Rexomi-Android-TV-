<<<<<<< HEAD

package com.rexomi.tv.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rexomi.tv.presentation.viewmodel.TmdbViewModel

import com.rexomi.tv.presentation.audiosubtitles.AudioSubtitlesScreen
import com.rexomi.tv.presentation.createprofile.CreateProfileScreen
import com.rexomi.tv.presentation.emptyresults.EmptyResultsScreen
import com.rexomi.tv.presentation.error.ErrorScreen
import com.rexomi.tv.presentation.genres.GenresScreen
import com.rexomi.tv.presentation.genres.GenreResultsScreen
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
import kotlinx.coroutines.launch

@Composable
fun AppNavigation() {

    val navController = rememberNavController()
    val sharedTmdbViewModel: TmdbViewModel = viewModel()
    val appContext = LocalContext.current.applicationContext
    val appScope = rememberCoroutineScope()
    var profilesLoaded by remember { mutableStateOf(false) }
    var splashFinished by remember { mutableStateOf(false) }
    var profileSelectionInProgress by remember { mutableStateOf(false) }
    var profileBeingEdited by remember { mutableStateOf<RexomiProfile?>(null) }
    var screenErrorMessage by remember { mutableStateOf("") }
    var screenErrorRetry by remember { mutableStateOf<(() -> Unit)?>(null) }
    var errorRouteActive by remember { mutableStateOf(false) }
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
        if (!navController.popBackStack() &&
            navController.currentDestination?.route !in setOf(ScreenRoutes.Splash, ScreenRoutes.ProfileSelection)
        ) {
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
            if (navController.currentDestination?.route != route) {
                if (route == ScreenRoutes.Home) {
                    if (!navController.popBackStack(ScreenRoutes.Home, inclusive = false)) {
                        navController.navigate(ScreenRoutes.Home) { launchSingleTop = true }
                    }
                } else {
                    navController.navigate(route) {
                        popUpTo(ScreenRoutes.Home) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            }
        } else if (route != ScreenRoutes.Profile || navController.currentDestination?.route != ScreenRoutes.Profile) {
            navController.navigate(route)
        }
    }
    val reportError: ScreenErrorHandler = { message, isNetworkError, retry ->
        val currentRoute = navController.currentDestination?.route
        if (!errorRouteActive && currentRoute != ScreenRoutes.Error && currentRoute != ScreenRoutes.NoNetwork) {
            screenErrorMessage = message
            screenErrorRetry = retry
            errorRouteActive = true
            navController.navigate(if (isNetworkError) ScreenRoutes.NoNetwork else ScreenRoutes.Error) {
                launchSingleTop = true
            }
        }
    }
    val retryFailedOperation: () -> Unit = {
        val retry = screenErrorRetry
        errorRouteActive = false
        screenErrorRetry = null
        navController.popBackStack()
        retry?.invoke()
    }
    val leaveErrorScreen: () -> Unit = {
        errorRouteActive = false
        screenErrorRetry = null
        goBack()
    }

    CompositionLocalProvider(LocalTmdbViewModel provides sharedTmdbViewModel) {
    NavHost(
        navController = navController,
        startDestination = ScreenRoutes.Splash
    ) {

        composable(ScreenRoutes.Splash) {
            SplashScreen(onFinished = { splashFinished = true })
        }

        composable(ScreenRoutes.ProfileSelection) {
            ProfileSelectionScreen(
                onSelectProfile = { profile ->
                    if (!profileSelectionInProgress) {
                        profileSelectionInProgress = true
                        appScope.launch {
                            val selected = try {
                                RexomiProfiles.select(appContext, profile)
                            } catch (_: Exception) {
                                false
                            }
                            if (selected && navController.currentDestination?.route == ScreenRoutes.ProfileSelection) {
                                navController.navigate(ScreenRoutes.Home) {
                                    popUpTo(ScreenRoutes.ProfileSelection) { inclusive = true }
                                    launchSingleTop = true
                                }
                            } else {
                                profileSelectionInProgress = false
                            }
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
                onEditProfile = { profile ->
                    profileBeingEdited = profile
                    navigateTo(ScreenRoutes.CreateProfile)
                },
                onAddProfile = {
                    profileBeingEdited = null
                    navigateTo(ScreenRoutes.CreateProfile)
                },
                onLogout = {
                    if (navController.currentDestination?.route != ScreenRoutes.ProfileSelection) {
                        profileSelectionInProgress = false
                        navController.navigate(ScreenRoutes.ProfileSelection) {
                            popUpTo(ScreenRoutes.Home) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                },
                onBack = goBack,
            )
        }

        composable(ScreenRoutes.Home) {
            HomeScreen(
                onNavigate = { route ->
                    navigateTo(route)
                },
                onError = reportError,
            )
        }

        composable(ScreenRoutes.Search) {
            SearchScreen(
                onNavigate = { route ->
                    navigateTo(route)
                },
                onBack = goBack,
                onError = reportError,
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
                onBack = goBack,
                onError = reportError,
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
                onBack = goBack,
                onError = reportError,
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
                },
                onError = reportError,
            )
        }

        composable(ScreenRoutes.LatestMovies) {
            LatestMoviesScreen(
                onNavigate = { route ->
                    navigateTo(route)
                },
                onError = reportError,
            )
        }

        composable(ScreenRoutes.PopularContent) {
            PopularContentScreen(
                onNavigate = { route ->
                    navigateTo(route)
                },
                onError = reportError,
            )
        }

        composable(ScreenRoutes.Genres) {
            GenresScreen(
                onNavigate = { route ->
                    navigateTo(route)
                },
                onError = reportError,
            )
        }

        composable(
            route = "${ScreenRoutes.GenreResults}?genreId={genreId}&genreName={genreName}",
            arguments = listOf(
                androidx.navigation.navArgument("genreId") { type = androidx.navigation.NavType.IntType },
                androidx.navigation.navArgument("genreName") { defaultValue = "" },
            ),
        ) { backStackEntry ->
            GenreResultsScreen(
                genreId = backStackEntry.arguments?.getInt("genreId") ?: 0,
                genreName = backStackEntry.arguments?.getString("genreName").orEmpty(),
                onNavigate = navigateTo,
                onError = reportError,
            )
        }

        composable(ScreenRoutes.Filters) {
            FiltersScreen(
                onNavigate = { route -> navigateTo(route) },
                onBack = goBack,
                onError = reportError,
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
            ErrorScreen(
                message = screenErrorMessage,
                onBack = leaveErrorScreen,
                onRetry = retryFailedOperation,
            )
        }

        composable(ScreenRoutes.NoNetwork) {
            NoNetworkScreen(
                initialMessage = screenErrorMessage,
                onConnected = retryFailedOperation,
                onBack = leaveErrorScreen,
            )
        }
    }
    }
}
=======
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
        startDestination = ScreenRoutes.Splash,
    ) {
        composable(ScreenRoutes.Splash) { SplashScreen() }
        composable(ScreenRoutes.ProfileSelection) { ProfileSelectionScreen() }
        composable(ScreenRoutes.Home) { HomeScreen() }
        composable(ScreenRoutes.TVDetails) { TVDetailsScreen() }
        composable(ScreenRoutes.Search) { SearchScreen() }
        composable(ScreenRoutes.Player) { PlayerScreen() }
        composable(ScreenRoutes.CreateProfile) { CreateProfileScreen() }
        composable(ScreenRoutes.Trending) { TrendingScreen() }
        composable(ScreenRoutes.LatestMovies) { LatestMoviesScreen() }
        composable(ScreenRoutes.PopularContent) { PopularContentScreen() }
        composable(ScreenRoutes.MovieDetails) { MovieDetailsScreen() }
        composable(ScreenRoutes.Genres) { GenresScreen() }
        composable(ScreenRoutes.Filters) { FiltersScreen() }
        composable(ScreenRoutes.MyList) { MyListScreen() }
        composable(ScreenRoutes.AudioSubtitles) { AudioSubtitlesScreen() }
        composable(ScreenRoutes.Loading) { LoadingScreen() }
        composable(ScreenRoutes.EmptyResults) { EmptyResultsScreen() }
        composable(ScreenRoutes.Error) { ErrorScreen() }
        composable(ScreenRoutes.NoNetwork) { NoNetworkScreen() }
    }
}
>>>>>>> origin/master
