
package com.rexomi.tv.presentation.search

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text

import com.rexomi.tv.components.controls.TvActionButton
import com.rexomi.tv.components.controls.TvChoice
import com.rexomi.tv.components.controls.TvPosterCard
import com.rexomi.tv.components.controls.TvSectionTitle
import com.rexomi.tv.core.navigation.ScreenRoutes
import com.rexomi.tv.core.theme.RexomiColors
import com.rexomi.tv.presentation.browse.BrowseFrame

private data class SearchItem(
    val title: String,
    val type: String
)

@Composable
fun SearchScreen(
    onNavigate: (String) -> Unit = {},
    onBack: () -> Unit = {}
) {
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("All") }

    val firstKey = remember { FocusRequester() }
    val firstCategory = remember { FocusRequester() }
    val addFilterFocus = remember { FocusRequester() }
    val firstGenre = remember { FocusRequester() }
    val firstPoster = remember { FocusRequester() }

    val allItems = remember {
        listOf(
            SearchItem("Sci-Fi Galaxy", "Movies"),
            SearchItem("Space Journey", "Movies"),
            SearchItem("Distant Signal", "Movies"),
            SearchItem("The Last Planet", "Movies"),
            SearchItem("Night Orbit", "Shows"),
            SearchItem("Science World", "Shows"),
            SearchItem("The Passage", "Movies"),
            SearchItem("Afterlight", "Shows"),
            SearchItem("Space Adventures", "Shows"),
            SearchItem("Dark Horizon", "Movies"),
            SearchItem("Future Earth", "Shows"),
            SearchItem("Beyond Stars", "Movies")
        )
    }

    val filteredItems = allItems.filter { item ->
        val matchesQuery = query.isBlank() ||
            item.title.contains(query.trim(), ignoreCase = true)

        val matchesCategory =
            category == "All" || item.type == category

        matchesQuery && matchesCategory
    }

    val keyboardRows = listOf(
        listOf("A", "B", "C", "D", "E", "F", "G"),
        listOf("H", "I", "J", "K", "L", "M", "N"),
        listOf("O", "P", "Q", "R", "S", "T", "U"),
        listOf("V", "W", "X", "Y", "Z", "0", "1"),
        listOf("2", "3", "4", "5", "6", "7", "8", "9")
    )

    BackHandler(onBack = onBack)

    BrowseFrame(selectedTab = "Search", onNavigate = onNavigate) {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            Text(
                text = "Search",
                color = RexomiColors.Text,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(28.dp)
            ) {

                // LEFT SIDE: SEARCH INPUT AND KEYBOARD
                Column(
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight()
                ) {
                    Text(
                        text = if (query.isBlank()) {
                            "Search movies and shows..."
                        } else {
                            query
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                RexomiColors.Surface1,
                                RoundedCornerShape(10.dp)
                            )
                            .padding(16.dp),
                        color = RexomiColors.Text,
                        fontSize = 20.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                RexomiColors.Surface1,
                                RoundedCornerShape(16.dp)
                            )
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        keyboardRows.forEachIndexed { rowIndex, keys ->

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                keys.forEachIndexed { keyIndex, key ->

                                    TvChoice(
                                        key,
                                        false,
                                        modifier = if (rowIndex == keyboardRows.lastIndex) {
                                            Modifier.focusProperties { down = firstCategory }
                                        } else {
                                            Modifier
                                        },
                                        focusRequester = if (
                                            rowIndex == 0 && keyIndex == 0
                                        ) {
                                            firstKey
                                        } else {
                                            null
                                        }
                                    ) {
                                        query += key
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TvActionButton("Space", modifier = Modifier.focusProperties { down = firstCategory }) {
                                query += " "
                            }

                            TvActionButton("Backspace", modifier = Modifier.focusProperties { down = firstCategory }) {
                                query = query.dropLast(1)
                            }

                            TvActionButton("Clear", modifier = Modifier.focusProperties { down = firstCategory }) {
                                query = ""
                            }
                        }
                    }

                }

                // RIGHT SIDE: CATEGORIES, FILTERS, AND RESULTS
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Text("Category", color = RexomiColors.Text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("All", "Movies", "Shows").forEachIndexed { index, option ->
                            TvChoice(
                                option,
                                category == option,
                                modifier = Modifier.focusProperties { down = addFilterFocus },
                                focusRequester = if (index == 0) firstCategory else null,
                            ) { category = option }
                        }
                    }
                    Spacer(Modifier.height(5.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    ) {
                        Text("More Filters", color = RexomiColors.Text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.weight(1f))
                        TvActionButton(
                            "Add Filter",
                            compact = true,
                            focusRequester = addFilterFocus,
                            modifier = Modifier.focusProperties { up = firstCategory; down = firstGenre },
                        ) { onNavigate(ScreenRoutes.Filters) }
                    }
                    Spacer(Modifier.height(5.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Genre", "Year", "Rating").forEachIndexed { index, label ->
                            TvChoice(
                                label,
                                false,
                                modifier = Modifier.focusProperties { down = firstPoster },
                                focusRequester = if (index == 0) firstGenre else null,
                            ) { onNavigate(ScreenRoutes.Filters) }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    TvSectionTitle(
                        if (query.isBlank()) {
                            "Popular Results"
                        } else {
                            "Search Results"
                        }
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "${filteredItems.size} results",
                        color = RexomiColors.Primary,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    if (filteredItems.isEmpty()) {

                        Text(
                            text = "No results found for \"$query\"",
                            color = RexomiColors.Text,
                            fontSize = 20.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        TvActionButton("Clear Search") {
                            query = ""
                            category = "All"
                        }

                    } else {

                        LazyRow(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(filteredItems) { item ->

                                TvPosterCard(item.title, posterHeight = 126.dp, focusRequester = if (item == filteredItems.firstOrNull()) firstPoster else null) {
                                    onNavigate(
                                        if (item.type == "Shows") {
                                            ScreenRoutes.TVDetails
                                        } else {
                                            ScreenRoutes.MovieDetails
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
