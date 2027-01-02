package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.ShayariCategory
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BrightGold
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PlumShadow
import com.example.ui.theme.VelvetCharcoal
import com.example.ui.theme.WarmIvory

@Composable
fun AddShayariDialog(
    onSave: (text: String, author: String, category: ShayariCategory, language: String) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ShayariCategory.BROKEN_HEART) }
    var selectedLanguage by remember { mutableStateOf("HINGLISH") }

    val availableCategories = listOf(
        ShayariCategory.BROKEN_HEART,
        ShayariCategory.ROYAL,
        ShayariCategory.ATTITUDE,
        ShayariCategory.MOTIVATIONAL,
        ShayariCategory.SAD,
        ShayariCategory.LOVE,
        ShayariCategory.INSTA_ROYAL,
        ShayariCategory.CUSTOM
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = VelvetCharcoal,
            border = androidx.compose.foundation.BorderStroke(1.dp, GoldHairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Apni Shayari Likhein",
                    style = MaterialTheme.typography.headlineMedium,
                    color = BrightGold
                )
                Text(
                    text = "Saved offline inside your personal Favorites",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedParchment
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Your Shayari / Quote") },
                    placeholder = { Text("Dil ki baat yahan likhein...") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_shayari_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AntiqueGold,
                        unfocusedBorderColor = GoldHairline,
                        focusedTextColor = WarmIvory,
                        unfocusedTextColor = WarmIvory,
                        focusedLabelColor = BrightGold,
                        unfocusedLabelColor = MutedParchment,
                        cursorColor = AntiqueGold
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text("Author / Pen Name") },
                    placeholder = { Text("e.g. Mera Naam") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AntiqueGold,
                        unfocusedBorderColor = GoldHairline,
                        focusedTextColor = WarmIvory,
                        unfocusedTextColor = WarmIvory,
                        focusedLabelColor = BrightGold,
                        unfocusedLabelColor = MutedParchment,
                        cursorColor = AntiqueGold
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelLarge,
                    color = WarmIvory
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(availableCategories) { cat ->
                        FilterChip(
                            selected = cat == selectedCategory,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.title) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AntiqueGold.copy(alpha = 0.2f),
                                selectedLabelColor = BrightGold,
                                containerColor = PlumShadow,
                                labelColor = MutedParchment
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("HINGLISH" to "Hinglish", "HI" to "हिंदी").forEach { (code, label) ->
                        FilterChip(
                            selected = selectedLanguage == code,
                            onClick = { selectedLanguage = code },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AntiqueGold.copy(alpha = 0.2f),
                                selectedLabelColor = BrightGold,
                                containerColor = PlumShadow,
                                labelColor = MutedParchment
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = MutedParchment)
                    }
                    Button(
                        onClick = {
                            if (text.isNotBlank()) {
                                onSave(text, author, selectedCategory, selectedLanguage)
                                onDismiss()
                            }
                        },
                        enabled = text.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AntiqueGold,
                            contentColor = ObsidianVoid
                        ),
                        modifier = Modifier.testTag("save_custom_shayari_btn")
                    ) {
                        Text("Save Shayari")
                    }
                }
            }
        }
    }
}
