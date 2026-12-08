package com.rexomi.tv.presentation.filters

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.mapSaver
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.tv.material3.Text
import androidx.activity.compose.BackHandler
import com.rexomi.tv.components.controls.TvActionButton
import com.rexomi.tv.components.controls.TvChoice
import com.rexomi.tv.components.controls.TvPage
import com.rexomi.tv.components.controls.TvTopBar
import com.rexomi.tv.core.navigation.ScreenRoutes
import com.rexomi.tv.core.theme.RexomiColors
import com.rexomi.tv.presentation.browse.RexomiCatalogItem
import com.rexomi.tv.presentation.browse.RexomiSampleCatalog

data class ContentFilters(
    val type: String = "All",
    val genre: String = "Any",
    val category: String = "All",
    val sort: String = "Popular",
)

val ContentFiltersSaver: Saver<ContentFilters, Any> = mapSaver(
    save = { filters ->
        mapOf(
            "type" to filters.type,
            "genre" to filters.genre,
            "category" to filters.category,
            "sort" to filters.sort,
        )
    },
    restore = { saved ->
        ContentFilters(
            type = saved["type"] as? String ?: "All",
            genre = saved["genre"] as? String ?: "Any",
            category = saved["category"] as? String ?: "All",
            sort = saved["sort"] as? String ?: "Popular",
        )
    },
)

internal fun filterCatalogItems(items: List<RexomiCatalogItem>, filters: ContentFilters): List<RexomiCatalogItem> =
    items
        .filter { filters.type == "All" || it.type == filters.type }
        .filter { filters.genre == "Any" || it.genre == filters.genre }
        .filter { filters.category == "All" || filters.category in it.categories }
        .let { matches ->
            when (filters.sort) {
                "A-Z" -> matches.sortedBy { it.title }
                else -> matches.sortedByDescending { "Popular" in it.categories }
            }
        }

@Composable
fun ContentFilterButton(
    filters: ContentFilters,
    genres: List<String>,
    categories: List<String>,
    showType: Boolean,
    clearFilters: ContentFilters,
    onApply: (ContentFilters) -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
) {
    var isOpen by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf(filters) }

    TvActionButton("Filter", modifier = modifier, focusRequester = focusRequester, compact = true) {
        draft = filters
        isOpen = true
    }

    if (isOpen) {
        Dialog(onDismissRequest = { isOpen = false }) {
            Column(
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxWidth()
                    .background(RexomiColors.Surface1, RoundedCornerShape(20.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Filters", color = RexomiColors.Text)
                if (showType) {
                    FilterChoiceRow("Type", listOf("All", "Movies", "Shows"), draft.type) {
                        draft = draft.copy(type = it)
                    }
                }
                FilterChoiceRow("Genre", listOf("Any") + genres, draft.genre) {
                    draft = draft.copy(genre = it)
                }
                FilterChoiceRow("Category", listOf("All") + categories, draft.category) {
                    draft = draft.copy(category = it)
                }
                FilterChoiceRow("Sort by", listOf("Popular", "A-Z"), draft.sort) {
                    draft = draft.copy(sort = it)
                }
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TvActionButton("Clear") {
                        draft = clearFilters
                        onApply(clearFilters)
                        isOpen = false
                    }
                    TvActionButton("Apply", selected = true) {
                        onApply(draft)
                        isOpen = false
                    }
                }
            }
        }
    }
}

@Composable
fun FiltersScreen(onNavigate: (String) -> Unit = {}, onBack: () -> Unit = {}) {
    var filters by remember { mutableStateOf(ContentFilters()) }
    val genres = RexomiSampleCatalog.map { it.genre }.distinct()
    val categories = RexomiSampleCatalog.flatMap { it.categories }.distinct()
    BackHandler(onBack = onBack)
    TvPage {
        Column(Modifier.fillMaxSize()) {
            TvTopBar(title = "Filters", onBack = onBack)
            ContentFilterButton(
                filters = filters,
                genres = genres,
                categories = categories,
                showType = true,
                clearFilters = ContentFilters(),
                onApply = { filters = it },
            )
            Spacer(Modifier.height(16.dp))
            TvActionButton("Done", selected = true) { onNavigate(ScreenRoutes.Search) }
        }
    }
}

@Composable
private fun FilterChoiceRow(label: String, values: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column {
        Text(label, color = RexomiColors.Primary)
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            values.distinct().forEach { value ->
                TvChoice(value, selected == value, onClick = { onSelect(value) })
            }
        }
    }
}
