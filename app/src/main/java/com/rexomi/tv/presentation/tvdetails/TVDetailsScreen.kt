package com.rexomi.tv.presentation.tvdetails

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.rexomi.tv.components.controls.TvActionButton
import com.rexomi.tv.components.controls.TvChoice
import com.rexomi.tv.components.controls.TvPage
import com.rexomi.tv.components.controls.TvPosterCard
import com.rexomi.tv.components.controls.TvSectionTitle
import com.rexomi.tv.components.controls.TvTopBar
import com.rexomi.tv.components.controls.SpotlightLoader
import com.rexomi.tv.core.navigation.ScreenRoutes
import com.rexomi.tv.core.navigation.ScreenErrorHandler
import com.rexomi.tv.core.profile.RexomiProfiles
import com.rexomi.tv.core.theme.RexomiColors
import com.rexomi.tv.data.model.Episode
import com.rexomi.tv.data.model.MediaDetails
import com.rexomi.tv.presentation.viewmodel.TmdbViewModel
import kotlinx.coroutines.launch

@Composable
fun TVDetailsScreen(
    seriesId: String = "1399",
    onNavigate: (String) -> Unit = {},
    onBack: () -> Unit = {},
    onError: ScreenErrorHandler = { _, _, _ -> },
) {
    var season by remember { mutableIntStateOf(1) }
    val tmdbViewModel: TmdbViewModel = viewModel()
    val appContext = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val playFocus = FocusRequester()

    var detailsState by remember { mutableStateOf<MediaDetails?>(null) }
    var inMyList by remember { mutableStateOf(false) }
    var episodesList by remember { mutableStateOf<List<Episode>>(emptyList()) }
    var detailsLoading by remember { mutableStateOf(true) }
    var loadAttempt by remember { mutableIntStateOf(0) }

    LaunchedEffect(seriesId, season, loadAttempt) {
        detailsLoading = true
        val result = tmdbViewModel.getFullTvDetailsResult(seriesId, season)
        val details = result.getOrNull()
        if (details != null) {
            detailsState = details
            inMyList = RexomiProfiles.isSaved(details.mediaItem)
            episodesList = if (details.episodes.isNotEmpty()) details.episodes else tmdbViewModel.getTvSeasonEpisodes(seriesId, season)
        } else {
            inMyList = false
            val failure = result.exceptionOrNull()
            if (failure != null) {
                onError(
                    tmdbViewModel.describeTmdbFailure(failure),
                    tmdbViewModel.isNetworkFailure(failure),
                ) { loadAttempt++ }
            }
        }
        detailsLoading = false
    }

    BackHandler(onBack = onBack)
    LaunchedEffect(Unit) { playFocus.requestFocus() }

    val item = detailsState?.mediaItem
    val title = item?.title.orEmpty()
    val playbackContentId = "tv:${item?.id ?: seriesId}"
    val canContinue = RexomiProfiles.continueWatchingList().any { it.contentId == playbackContentId }
    val genresStr = item?.genres?.joinToString("  •  ")?.uppercase().orEmpty()
    val meta = listOf(genresStr, item?.durationOrMeta).filterNotNull().filter(String::isNotBlank).joinToString("  •  ")
    val subMeta = listOf(item?.rating?.let { "★ ${String.format("%.1f", it)}" }, item?.releaseYear,
        detailsState?.status, detailsState?.originalLanguage?.uppercase()?.takeIf(String::isNotBlank),
        detailsState?.let { if (it.episodeCount > 0) "${it.episodeCount} episodes" else null },
        detailsState?.lastAirDate?.takeIf(String::isNotBlank)?.let { "Last aired $it" })
        .filterNotNull().filter(String::isNotBlank).joinToString("  •  ")
    val overview = item?.overview.orEmpty()
    val seasonOptions = detailsState?.seasons.orEmpty()
        .filter { it.number > 0 }
        .sortedBy { it.number }
        .ifEmpty { (1..(detailsState?.seasonsCount ?: 0).coerceAtLeast(0)).map { number ->
            com.rexomi.tv.data.model.SeasonSummary(number, "Season $number", 0)
        } }

    TvPage {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            TvTopBar(onBack = onBack)
            if (item == null) {
                if (detailsLoading) {
                    SpotlightLoader(Modifier.fillMaxWidth().height(190.dp), phase = 0.5f, message = "Loading show details")
                } else {
                    Text("We couldn't load this show from TMDB.", color = RexomiColors.Primary)
                    Spacer(Modifier.height(12.dp))
                    TvActionButton("Retry", selected = true) { loadAttempt++ }
                }
            } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                Column(Modifier.weight(1f).padding(top = 18.dp)) {
                    Text(meta, color = RexomiColors.Accent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Text(title, color = RexomiColors.Text, fontSize = 38.sp, fontWeight = FontWeight.Black, maxLines = 1)
                    Spacer(Modifier.height(8.dp))
                    Text(subMeta, color = RexomiColors.Primary, fontSize = 15.sp)
                    Spacer(Modifier.height(14.dp))
                    Text(overview, color = RexomiColors.Primary, fontSize = 16.sp, lineHeight = 22.sp, maxLines = 2)
                    val productionNames = detailsState?.production.orEmpty().joinToString(" • ")
                    val originCountries = detailsState?.countries.orEmpty().joinToString(" • ")
                    listOf(productionNames, originCountries).filter(String::isNotBlank).forEach { detail ->
                        Spacer(Modifier.height(5.dp))
                        Text(detail, color = RexomiColors.Primary, fontSize = 12.sp, maxLines = 1)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TvActionButton(
                            if (canContinue) "▶  Continue" else "▶  Play S$season E1",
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
                                    type = "Shows",
                                    mediaItem = item,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    TvSectionTitle("Cast")
                    Spacer(Modifier.height(10.dp))
                    val castList = detailsState?.cast.orEmpty()
                    if (castList.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            items(castList) { actor ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        Modifier
                                            .size(50.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(RexomiColors.Surface2),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (!actor.profileUrl.isNullOrEmpty()) {
                                            AsyncImage(
                                                model = actor.profileUrl,
                                                contentDescription = actor.name,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                    Text(actor.name, color = RexomiColors.Text, fontSize = 11.sp, maxLines = 1, fontWeight = FontWeight.SemiBold)
                                    Text(actor.character, color = RexomiColors.Primary, fontSize = 9.sp, maxLines = 1)
                                }
                            }
                        }
                    } else {
                        Text("Cast information is unavailable.", color = RexomiColors.Primary)
                    }
                }
                Column(Modifier.weight(0.92f).background(RexomiColors.Surface1, RoundedCornerShape(22.dp)).padding(22.dp)) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        seasonOptions.forEach { seasonOption ->
                            val label = if (seasonOption.episodeCount > 0) {
                                "S${seasonOption.number} · ${seasonOption.episodeCount}"
                            } else "S${seasonOption.number}"
                            TvChoice(label, season == seasonOption.number) { season = seasonOption.number }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    if (episodesList.isNotEmpty()) {
                        episodesList.forEach { ep ->
                            val episodeContentId = "${playbackContentId}:s$season:e${ep.episodeNumber}"
                            val episodeInProgress = RexomiProfiles.continueWatchingList()
                                .any { it.contentId == episodeContentId }
                            EpisodeRow(
                                number = ep.episodeNumber,
                                title = ep.title,
                                duration = ep.runtime,
                                stillUrl = ep.stillUrl,
                                actionLabel = if (episodeInProgress) "Continue" else "▶",
                                onClick = {
                                    onNavigate(
                                        ScreenRoutes.player(
                                            episodeContentId,
                                            "$title · S$season E${ep.episodeNumber} · ${ep.title}",
                                        )
                                    )
                                }
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                    } else {
                        Text("No episodes are listed for this season.", color = RexomiColors.Primary)
                    }
                }
            }
            TvSectionTitle("More Like This")
            Spacer(Modifier.height(10.dp))
            val recommendations = detailsState?.recommendations.orEmpty()
            if (recommendations.isEmpty()) {
                Text("No TMDB recommendations available.", color = RexomiColors.Primary)
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(recommendations) { recommendation ->
                        TvPosterCard(title = recommendation.title, posterUrl = recommendation.posterUrl) {
                            onNavigate("${ScreenRoutes.TVDetails}?id=${recommendation.id}")
                        }
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun EpisodeRow(
    number: Int,
    title: String,
    duration: String = "",
    stillUrl: String? = null,
    actionLabel: String = "▶",
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused }
            .background(if (focused) RexomiColors.Surface2 else androidx.compose.ui.graphics.Color.Transparent, shape)
            .then(if (focused) Modifier.border(2.dp, RexomiColors.FocusRing, shape) else Modifier)
            .clickable(onClick = onClick).focusable().padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(number.toString().padStart(2, '0'), color = RexomiColors.Accent, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Column(Modifier.weight(1f)) {
            Text(title, color = RexomiColors.Text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            if (duration.isNotBlank()) {
                Text(duration, color = RexomiColors.Primary, fontSize = 12.sp)
            }
        }
        Box(
            Modifier
                .size(width = 64.dp, height = 42.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(RexomiColors.Surface2),
            contentAlignment = Alignment.Center
        ) {
            if (!stillUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = stillUrl,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Text(actionLabel, color = RexomiColors.Text, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}
