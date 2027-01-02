package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ShayariCategory
import com.example.data.ShayariEntity
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BrightGold
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PlumShadow
import com.example.ui.theme.VelvetCharcoal
import com.example.ui.theme.WarmIvory

private val popularGlobalKeywords = listOf(
    "Broken Heart",
    "Motivational",
    "Royal",
    "Attitude",
    "Success",
    "Dard",
    "Bewafa",
    "Khamoshi",
    "Yaad",
    "Mohabbat",
    "Instagram",
    "हिंदी",
    "Two-Line",
    "Zindagi"
)

@Composable
fun GlobalSearchBar(
    query: String,
    isActive: Boolean,
    onQueryChange: (String) -> Unit,
    onFocusGained: () -> Unit,
    onSubmit: (String) -> Unit,
    onClear: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val shape = RoundedCornerShape(50.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .height(50.dp)
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(VelvetCharcoal, PlumShadow, VelvetCharcoal)
                )
            )
            .border(
                width = if (isActive) 1.4.dp else 1.dp,
                color = if (isActive) AntiqueGold else GoldHairline,
                shape = shape
            )
            .testTag("global_search_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isActive) {
                IconButton(
                    onClick = {
                        focusManager.clearFocus()
                        onClose()
                    },
                    modifier = Modifier.testTag("global_search_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.global_search_close),
                        tint = BrightGold,
                        modifier = Modifier.size(22.dp)
                    )
                }
            } else {
                IconButton(
                    onClick = onFocusGained,
                    modifier = Modifier.testTag("global_search_icon_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = stringResource(R.string.global_search_placeholder),
                        tint = AntiqueGold,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 4.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(R.string.global_search_placeholder),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedParchment,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = WarmIvory),
                    cursorBrush = SolidColor(AntiqueGold),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            onSubmit(query)
                            focusManager.clearFocus()
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { state ->
                            if (state.isFocused && !isActive) {
                                onFocusGained()
                            }
                        }
                        .testTag("global_search_input")
                )
            }

            AnimatedVisibility(visible = query.isNotEmpty()) {
                IconButton(
                    onClick = onClear,
                    modifier = Modifier.testTag("global_search_clear_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.global_search_clear),
                        tint = MutedParchment,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GlobalSearchResultsPanel(
    query: String,
    results: List<ShayariEntity>,
    categoryCounts: Map<String, Int>,
    selectedCategoryFilter: String,
    recentSearches: List<String>,
    totalLibraryCount: Int,
    fontScale: Float,
    showAuthor: Boolean,
    onSelectCategoryFilter: (String) -> Unit,
    onKeywordClick: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    onToggleFavorite: (ShayariEntity) -> Unit,
    onCustomize: (ShayariEntity) -> Unit,
    onDeleteCustom: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalMatches = categoryCounts.values.sum()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid.copy(alpha = 0.98f))
            .testTag("global_search_results_panel")
    ) {
        AnimatedVisibility(
            visible = query.isNotBlank() && categoryCounts.isNotEmpty(),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val catSpread = categoryCounts.size
                    Text(
                        text = if (selectedCategoryFilter == "ALL") {
                            "$totalMatches matches across $catSpread ${if (catSpread == 1) "category" else "categories"}"
                        } else {
                            "${results.size} in ${ShayariCategory.fromId(selectedCategoryFilter).title}"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = BrightGold
                    )
                    Text(
                        text = "Instant • Offline",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedParchment
                    )
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategoryFilter == "ALL",
                            onClick = { onSelectCategoryFilter("ALL") },
                            label = { Text("All ($totalMatches)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AntiqueGold.copy(alpha = 0.24f),
                                selectedLabelColor = BrightGold,
                                containerColor = VelvetCharcoal,
                                labelColor = MutedParchment
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedCategoryFilter == "ALL",
                                selectedBorderColor = AntiqueGold,
                                borderColor = GoldHairline.copy(alpha = 0.5f)
                            )
                        )
                    }
                    items(categoryCounts.entries.sortedByDescending { it.value }) { (catId, count) ->
                        val cat = ShayariCategory.fromId(catId)
                        FilterChip(
                            selected = selectedCategoryFilter == catId,
                            onClick = { onSelectCategoryFilter(catId) },
                            leadingIcon = {
                                Icon(
                                    imageVector = cat.icon,
                                    contentDescription = null,
                                    tint = if (selectedCategoryFilter == catId) cat.accentColor else MutedParchment,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("${cat.title} ($count)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = cat.accentColor.copy(alpha = 0.22f),
                                selectedLabelColor = WarmIvory,
                                containerColor = VelvetCharcoal,
                                labelColor = MutedParchment
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedCategoryFilter == catId,
                                selectedBorderColor = cat.accentColor,
                                borderColor = GoldHairline.copy(alpha = 0.5f)
                            )
                        )
                    }
                }
            }
        }

        if (query.isBlank()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                if (recentSearches.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.History,
                                        contentDescription = null,
                                        tint = AntiqueGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Recent Searches",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = WarmIvory
                                    )
                                }
                                TextButton(onClick = onClearRecentSearches) {
                                    Text("Clear", color = MutedParchment)
                                }
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                recentSearches.forEach { term ->
                                    KeywordPill(
                                        text = term,
                                        onClick = { onKeywordClick(term) },
                                        testTag = "recent_kw_$term"
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = AntiqueGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Popular Keywords",
                                style = MaterialTheme.typography.titleMedium,
                                color = WarmIvory
                            )
                        }
                        Text(
                            text = "Search all $totalLibraryCount shayaris across every category — combine words like \"royal khamoshi\" or \"dard raat\".",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedParchment
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            popularGlobalKeywords.forEach { keyword ->
                                KeywordPill(
                                    text = keyword,
                                    onClick = { onKeywordClick(keyword) },
                                    testTag = "popular_kw_$keyword"
                                )
                            }
                        }
                    }
                }
            }
        } else if (results.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.SearchOff,
                    contentDescription = null,
                    tint = AntiqueGold.copy(alpha = 0.65f),
                    modifier = Modifier.size(52.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Koi match nahi mila",
                    style = MaterialTheme.typography.headlineMedium,
                    color = WarmIvory,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "No shayari matched \"$query\" across categories. Try shorter words like dard, royal, yaad, or bewafa.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedParchment,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = 32.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(results, key = { "gs_${it.id}" }) { shayari ->
                    ShayariCard(
                        shayari = shayari,
                        fontScale = fontScale,
                        showAuthor = showAuthor,
                        highlightQuery = query,
                        onToggleFavorite = { onToggleFavorite(shayari) },
                        onCustomize = { onCustomize(shayari) },
                        onDeleteCustom = if (shayari.isCustom) {
                            { onDeleteCustom(shayari.id) }
                        } else null
                    )
                }
            }
        }
    }
}

@Composable
private fun KeywordPill(
    text: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(50.dp),
        color = PlumShadow,
        border = BorderStroke(1.dp, GoldHairline),
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = BrightGold,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        )
    }
}
