package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.ShayariCategory
import com.example.data.ShayariEntity
import com.example.data.ShayariLanguage
import com.example.ui.components.ShayariCard
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BrightGold
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.PlumShadow
import com.example.ui.theme.VelvetCharcoal
import com.example.ui.theme.WarmIvory

@Composable
fun ExploreScreen(
    items: List<ShayariEntity>,
    selectedCategoryId: String,
    selectedLanguage: ShayariLanguage,
    searchQuery: String,
    fontScale: Float,
    showAuthor: Boolean,
    onSelectCategory: (String) -> Unit,
    onSelectLanguage: (ShayariLanguage) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleFavorite: (ShayariEntity) -> Unit,
    onCustomize: (ShayariEntity) -> Unit,
    onDeleteCustom: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 12.dp)
    ) {
        // Header
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            val activeTitle = if (selectedCategoryId == "ALL") {
                "Shayari Khazana"
            } else {
                ShayariCategory.fromId(selectedCategoryId).title
            }
            Text(
                text = activeTitle,
                style = MaterialTheme.typography.headlineLarge,
                color = BrightGold
            )
            Text(
                text = "${items.size} offline shayaris ready to read & share",
                style = MaterialTheme.typography.bodySmall,
                color = MutedParchment
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Language toggle row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ShayariLanguage.entries.forEach { lang ->
                FilterChip(
                    selected = selectedLanguage == lang,
                    onClick = { onSelectLanguage(lang) },
                    label = { Text(lang.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AntiqueGold.copy(alpha = 0.22f),
                        selectedLabelColor = BrightGold,
                        containerColor = PlumShadow,
                        labelColor = MutedParchment
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedLanguage == lang,
                        selectedBorderColor = AntiqueGold,
                        borderColor = GoldHairline.copy(alpha = 0.45f)
                    )
                )
            }
        }

        // Scrollable Category Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCategoryId == "ALL",
                    onClick = { onSelectCategory("ALL") },
                    label = { Text("All Categories") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AntiqueGold.copy(alpha = 0.24f),
                        selectedLabelColor = BrightGold,
                        containerColor = VelvetCharcoal,
                        labelColor = MutedParchment
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedCategoryId == "ALL",
                        selectedBorderColor = AntiqueGold,
                        borderColor = GoldHairline.copy(alpha = 0.4f)
                    )
                )
            }
            items(ShayariCategory.entries) { cat ->
                FilterChip(
                    selected = selectedCategoryId == cat.id,
                    onClick = { onSelectCategory(cat.id) },
                    leadingIcon = {
                        Icon(
                            imageVector = cat.icon,
                            contentDescription = null,
                            tint = if (selectedCategoryId == cat.id) cat.accentColor else MutedParchment,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(cat.title) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = cat.accentColor.copy(alpha = 0.2f),
                        selectedLabelColor = WarmIvory,
                        containerColor = VelvetCharcoal,
                        labelColor = MutedParchment
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedCategoryId == cat.id,
                        selectedBorderColor = cat.accentColor,
                        borderColor = GoldHairline.copy(alpha = 0.4f)
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (items.isEmpty()) {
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
                    tint = AntiqueGold.copy(alpha = 0.6f),
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Koi shayari nahi mili",
                    style = MaterialTheme.typography.headlineMedium,
                    color = WarmIvory
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Try switching language filter or searching a different keyword like dard, royal, or yaad.",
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
                    top = 6.dp,
                    bottom = 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(items, key = { it.id }) { shayari ->
                    ShayariCard(
                        shayari = shayari,
                        fontScale = fontScale,
                        showAuthor = showAuthor,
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
