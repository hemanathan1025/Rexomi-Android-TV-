package com.rexomi.tv.presentation.moviedetails

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.rexomi.tv.components.controls.TvActionButton
import com.rexomi.tv.components.controls.TvPage
import com.rexomi.tv.components.controls.TvPosterCard
import com.rexomi.tv.components.controls.TvSectionTitle
import com.rexomi.tv.components.controls.TvTopBar
import com.rexomi.tv.components.controls.SpotlightLoader
import com.rexomi.tv.core.navigation.LocalTmdbViewModel
import com.rexomi.tv.core.navigation.ScreenRoutes
import com.rexomi.tv.core.navigation.ScreenErrorHandler
import com.rexomi.tv.core.profile.RexomiProfiles
import com.rexomi.tv.core.theme.RexomiColors
import com.rexomi.tv.data.model.MediaDetails
import com.rexomi.tv.presentation.viewmodel.TmdbViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout

@Composable
fun MovieDetailsScreen(
    movieId: String = "550",
    onNavigate: (String) -> Unit = {},
    onBack: () -> Unit = {},
    onError: ScreenErrorHandler = { _, _, _ -> },
) {
    val playFocus = remember { FocusRequester() }
    val tmdbViewModel: TmdbViewModel = LocalTmdbViewModel.current
    val appContext = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()

    var detailsState by remember { mutableStateOf<MediaDetails?>(null) }
    var inMyList by remember { mutableStateOf(false) }
    var detailsLoading by remember { mutableStateOf(true) }
    var detailsError by remember { mutableStateOf<String?>(null) }
    var loadAttempt by remember { mutableIntStateOf(0) }

    LaunchedEffect(movieId, loadAttempt) {
        detailsLoading = true
        detailsError = null
        try {
            val result = withTimeout(45_000) {
                tmdbViewModel.getFullMovieDetailsResult(movieId)
            }
            result.fold(
                onSuccess = { details ->
                    detailsState = details
                    inMyList = RexomiProfiles.isSaved(details.mediaItem)
                },
                onFailure = { failure ->
                    inMyList = false
                    detailsError = tmdbViewModel.describeTmdbFailure(failure)
                    onError(detailsError.orEmpty(), tmdbViewModel.isNetworkFailure(failure)) {
                        loadAttempt++
                    }
                },
            )
        } catch (timeout: TimeoutCancellationException) {
            detailsError = "Loading this movie took too long. Check your connection and retry."
            onError(detailsError.orEmpty(), true) { loadAttempt++ }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            detailsError = tmdbViewModel.describeTmdbFailure(failure)
            onError(detailsError.orEmpty(), tmdbViewModel.isNetworkFailure(failure)) {
                loadAttempt++
            }
        } finally {
            detailsLoading = false
        }
    }
    BackHandler(onBack = onBack)
    LaunchedEffect(Unit) { playFocus.requestFocus() }

    val item = detailsState?.mediaItem
    val title = item?.title.orEmpty()
    val playbackContentId = "movie:${item?.id ?: movieId}"
    val canContinue = RexomiProfiles.continueWatchingList().any { it.contentId == playbackContentId }
    val genresStr = item?.genres?.joinToString("  •  ")?.uppercase().orEmpty()
    val meta = listOf(genresStr, item?.rating?.let { "★ ${String.format("%.1f", it)}" }, item?.releaseYear, item?.durationOrMeta,
        detailsState?.status, detailsState?.originalLanguage?.uppercase()?.takeIf(String::isNotBlank))
        .filterNotNull().filter(String::isNotBlank).joinToString("  •  ")
    val overview = item?.overview.orEmpty()

    TvPage {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            TvTopBar(onBack = onBack)
            if (item == null) {
                if (detailsLoading) {
                    SpotlightLoader(Modifier.fillMaxSize().height(190.dp), phase = 0.5f, message = "Loading movie details")
                } else {
                    Text(detailsError ?: "We couldn't load this movie from TMDB.", color = RexomiColors.Primary)
                    Spacer(Modifier.height(12.dp))
                    TvActionButton("Retry", selected = true) { loadAttempt++ }
                }
            } else {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                Box(
                    Modifier
                        .size(width = 210.dp, height = 265.dp)
                        .clip(RoundedCornerShape(30.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF617663), Color(0xFF242B26), RexomiColors.Surface1)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    val poster = item?.posterUrl ?: item?.backdropUrl
                    if (!poster.isNullOrEmpty()) {
                        AsyncImage(
                            model = poster,
                            contentDescription = title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text("R", color = Color.White.copy(alpha = 0.18f), fontSize = 112.sp, fontWeight = FontWeight.Black)
                    }
                }
                Column(Modifier.weight(1f).padding(top = 6.dp)) {
                    Text(
                        detailsState?.tagline?.uppercase().orEmpty(),
                        color = RexomiColors.Accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(title, color = RexomiColors.Text, fontSize = 38.sp, fontWeight = FontWeight.Black, maxLines = 1)
                    Spacer(Modifier.height(8.dp))
                    Text(meta, color = RexomiColors.Primary, fontSize = 14.sp)
                    Spacer(Modifier.height(12.dp))
                    Text(overview, color = RexomiColors.Primary, fontSize = 16.sp, lineHeight = 22.sp, maxLines = 2)
                    val companyNames = detailsState?.production.orEmpty().joinToString(" • ")
                    val countryNames = detailsState?.countries.orEmpty().joinToString(" • ")
                    val finance = listOfNotNull(
                        detailsState?.budget?.takeIf { it > 0 }?.let { "Budget: $${it}" },
                        detailsState?.revenue?.takeIf { it > 0 }?.let { "Revenue: $${it}" },
                    ).joinToString("  •  ")
                    listOf(companyNames, countryNames, finance).filter(String::isNotBlank).forEach { detail ->
                        Spacer(Modifier.height(5.dp))
                        Text(detail, color = RexomiColors.Primary, fontSize = 12.sp, maxLines = 1)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TvActionButton(
                            if (canContinue) "▶  Continue" else "▶  Play",
                            selected = true,
                            focusRequester = playFocus,
                        ) {
                            onNavigate(ScreenRoutes.player(playbackContentId, title))
                        }
                        TvActionButton(if (inMyList) "✓  Added to My List" else "＋  My List") {
                            scope.launch {
                                inMyList = RexomiProfiles.toggleSavedTitle(
                                    appContext,
                                    title,
                                    type = "Movies",
                                    mediaItem = item,
                                )
                            }
                        }
                    }
                }
            }
            TvSectionTitle("More Like This")
            Spacer(Modifier.height(10.dp))
            val recs = detailsState?.recommendations.orEmpty()
            if (recs.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(recs) { rec ->
                        TvPosterCard(title = rec.title, posterUrl = rec.posterUrl) {
                            onNavigate("${ScreenRoutes.MovieDetails}?id=${rec.id}")
                        }
                    }
                }
            } else Text("No TMDB recommendations available.", color = RexomiColors.Primary)
            }
        }
    }
}
