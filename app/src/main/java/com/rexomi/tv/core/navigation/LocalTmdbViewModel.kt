package com.rexomi.tv.core.navigation

import androidx.compose.runtime.staticCompositionLocalOf
import com.rexomi.tv.presentation.viewmodel.TmdbViewModel

val LocalTmdbViewModel = staticCompositionLocalOf<TmdbViewModel> {
    error("TMDB ViewModel was not provided by AppNavigation")
}