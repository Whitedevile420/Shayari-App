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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.ShayariCategory
import com.example.data.ShayariEntity
import com.example.ui.components.AddShayariDialog
import com.example.ui.components.ShayariCard
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CrimsonHeart
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.VelvetCharcoal
import com.example.ui.theme.WarmIvory

@Composable
fun FavoritesScreen(
    favorites: List<ShayariEntity>,
    searchQuery: String,
    fontScale: Float,
    showAuthor: Boolean,
    onSearchChange: (String) -> Unit,
    onToggleFavorite: (ShayariEntity) -> Unit,
    onCustomize: (ShayariEntity) -> Unit,
    onAddCustomShayari: (text: String, author: String, category: ShayariCategory, language: String) -> Unit,
    onDeleteCustom: (Int) -> Unit,
    onBrowseLibrary: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = AntiqueGold,
                contentColor = ObsidianVoid,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Apni Shayari") },
                modifier = Modifier.testTag("add_custom_fab")
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .padding(top = 12.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "Dil Se Pasand",
                    style = MaterialTheme.typography.headlineLarge,
                    color = BrightGold
                )
                Text(
                    text = "${favorites.size} saved offline shayaris & personal writings",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedParchment
                )

                if (favorites.isNotEmpty() || searchQuery.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text("Search your favorites...") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = AntiqueGold)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = MutedParchment)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = VelvetCharcoal,
                            unfocusedContainerColor = VelvetCharcoal,
                            focusedBorderColor = AntiqueGold,
                            unfocusedBorderColor = GoldHairline,
                            focusedTextColor = WarmIvory,
                            unfocusedTextColor = WarmIvory,
                            cursorColor = AntiqueGold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (favorites.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FavoriteBorder,
                        contentDescription = null,
                        tint = CrimsonHeart.copy(alpha = 0.75f),
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = if (searchQuery.isNotEmpty()) "No matching favorites" else "Aapka Dil Abhi Khaali Hai",
                        style = MaterialTheme.typography.headlineMedium,
                        color = WarmIvory,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Tap the heart on any shayari to save it offline here, or tap 'Apni Shayari' to pen your own lines.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedParchment,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = onBrowseLibrary,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AntiqueGold,
                                contentColor = ObsidianVoid
                            )
                        ) {
                            Text("Explore Khazana")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = 92.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(favorites, key = { it.id }) { shayari ->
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

    if (showAddDialog) {
        AddShayariDialog(
            onSave = onAddCustomShayari,
            onDismiss = { showAddDialog = false }
        )
    }
}
