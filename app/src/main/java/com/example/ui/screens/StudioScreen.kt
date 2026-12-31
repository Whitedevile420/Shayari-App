package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatAlignLeft
import androidx.compose.material.icons.automirrored.rounded.FormatAlignRight
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FormatAlignCenter
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.StudioAspectRatio
import com.example.ui.StudioFont
import com.example.ui.StudioPresets
import com.example.ui.StudioState
import com.example.ui.StudioTextAlign
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.InstagramRose
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PlumShadow
import com.example.ui.theme.VelvetCharcoal
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WhatsAppGreen
import com.example.util.ShareAndExportHelper
import com.example.util.ShareTarget

@Composable
fun StudioScreen(
    state: StudioState,
    isExporting: Boolean,
    onUpdateStudio: ((StudioState) -> StudioState) -> Unit,
    onSaveGallery: ((Boolean) -> Unit) -> Unit,
    onShareImage: (ShareTarget) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var activeTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Theme", "Text & Font", "Style", "Edit")

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header + Aspect Ratio Pills
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Royal Card Studio",
                    style = MaterialTheme.typography.headlineLarge,
                    color = BrightGold
                )
                Text(
                    text = "Customize & export HD images for Instagram & WhatsApp",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedParchment
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudioAspectRatio.entries.forEach { ratio ->
                        FilterChip(
                            selected = state.aspectRatio == ratio,
                            onClick = { onUpdateStudio { it.copy(aspectRatio = ratio) } },
                            label = { Text(ratio.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AntiqueGold.copy(alpha = 0.24f),
                                selectedLabelColor = BrightGold,
                                containerColor = PlumShadow,
                                labelColor = MutedParchment
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = state.aspectRatio == ratio,
                                selectedBorderColor = AntiqueGold,
                                borderColor = GoldHairline.copy(alpha = 0.5f)
                            )
                        )
                    }
                }
            }
        }

        // Live Preview Canvas Card
        item {
            val maxPreviewWidth = when (state.aspectRatio) {
                StudioAspectRatio.SQUARE -> 340.dp
                StudioAspectRatio.PORTRAIT -> 300.dp
                StudioAspectRatio.STORY -> 235.dp
            }
            val previewPainter = if (LocalInspectionMode.current && state.background.imageRes != null) {
                painterResource(state.background.imageRes)
            } else null

            Box(
                modifier = Modifier
                    .widthIn(max = maxPreviewWidth)
                    .fillMaxWidth()
                    .aspectRatio(state.aspectRatio.ratio)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                state.background.startColor,
                                state.background.centerColor,
                                state.background.endColor
                            )
                        )
                    )
                    .border(1.dp, GoldHairline, RoundedCornerShape(20.dp))
                    .testTag("studio_preview_card")
            ) {
                if (state.background.imageRes != null) {
                    AsyncImage(
                        model = state.background.imageRes,
                        contentDescription = state.background.label,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Dim scrim
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF08070C).copy(alpha = state.overlayDim))
                )

                // Ornamental gold frame
                if (state.showGoldFrame) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                            .border(1.4.dp, AntiqueGold.copy(alpha = 0.72f), RoundedCornerShape(14.dp))
                            .padding(5.dp)
                            .border(0.7.dp, AntiqueGold.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(28.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (state.showCategoryTag) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = state.categoryLabel,
                                fontFamily = CinzelFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp,
                                letterSpacing = 1.6.sp,
                                color = BrightGold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .width(42.dp)
                                    .height(1.dp)
                                    .background(AntiqueGold.copy(alpha = 0.7f))
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Column(
                        horizontalAlignment = when (state.textAlign) {
                            StudioTextAlign.LEFT -> Alignment.Start
                            StudioTextAlign.CENTER -> Alignment.CenterHorizontally
                            StudioTextAlign.RIGHT -> Alignment.End
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "“",
                            fontFamily = StudioFont.PLAYFAIR.fontFamily,
                            fontSize = 28.sp,
                            color = AntiqueGold.copy(alpha = 0.55f),
                            lineHeight = 18.sp
                        )
                        Text(
                            text = state.text.ifBlank { "Apni shayari yahan likhein..." },
                            fontFamily = state.font.fontFamily,
                            fontWeight = if (state.isBold) FontWeight.Bold else FontWeight.Normal,
                            fontSize = (state.fontSizeSp * 0.76f).sp,
                            lineHeight = (state.fontSizeSp * 0.76f * state.lineHeightMultiplier).sp,
                            letterSpacing = state.letterSpacingSp.sp,
                            color = state.textColor,
                            textAlign = when (state.textAlign) {
                                StudioTextAlign.LEFT -> TextAlign.Start
                                StudioTextAlign.CENTER -> TextAlign.Center
                                StudioTextAlign.RIGHT -> TextAlign.End
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (state.showAuthor && state.author.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "— ${state.author} —",
                                fontFamily = CinzelFontFamily,
                                fontSize = 10.sp,
                                color = AntiqueGold.copy(alpha = 0.88f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    if (state.showWatermark) {
                        Text(
                            text = "SHAYARI MAHAL",
                            fontFamily = CinzelFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.5.sp,
                            letterSpacing = 2.sp,
                            color = MutedParchment.copy(alpha = 0.75f)
                        )
                    } else {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }

        // Export Action Row
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            onSaveGallery { ok ->
                                Toast.makeText(
                                    context,
                                    context.getString(
                                        if (ok) R.string.saved_gallery_toast else R.string.error_save_gallery
                                    ),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        enabled = !isExporting,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AntiqueGold,
                            contentColor = ObsidianVoid
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("studio_save_btn")
                    ) {
                        if (isExporting) {
                            CircularProgressIndicator(
                                color = ObsidianVoid,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save HD")
                    }

                    OutlinedButton(
                        onClick = { ShareAndExportHelper.copyText(context, state.text, state.author) },
                        border = BorderStroke(1.dp, GoldHairline),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = null, tint = WarmIvory, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy Text", color = WarmIvory)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onShareImage(ShareTarget.WHATSAPP) },
                        enabled = !isExporting,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WhatsAppGreen.copy(alpha = 0.2f),
                            contentColor = WhatsAppGreen
                        ),
                        border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("studio_whatsapp_btn")
                    ) {
                        Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("WhatsApp")
                    }

                    Button(
                        onClick = { onShareImage(ShareTarget.INSTAGRAM) },
                        enabled = !isExporting,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = InstagramRose.copy(alpha = 0.2f),
                            contentColor = InstagramRose
                        ),
                        border = BorderStroke(1.dp, InstagramRose.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("studio_insta_btn")
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Instagram")
                    }
                }
            }
        }

        // Customization Tabs Panel
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = VelvetCharcoal,
                border = BorderStroke(1.dp, GoldHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    TabRow(
                        selectedTabIndex = activeTab,
                        containerColor = Color.Transparent,
                        contentColor = BrightGold,
                        indicator = { tabPositions ->
                            if (activeTab < tabPositions.size) {
                                TabRowDefaults.SecondaryIndicator(
                                    modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                                    color = AntiqueGold
                                )
                            }
                        }
                    ) {
                        tabs.forEachIndexed { idx, title ->
                            Tab(
                                selected = activeTab == idx,
                                onClick = { activeTab = idx },
                                text = {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (activeTab == idx) BrightGold else MutedParchment,
                                        maxLines = 1
                                    )
                                }
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        when (activeTab) {
                            0 -> ThemeTabContent(state, onUpdateStudio)
                            1 -> FontTabContent(state, onUpdateStudio)
                            2 -> StyleTabContent(state, onUpdateStudio)
                            3 -> EditTextTabContent(state, onUpdateStudio)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeTabContent(
    state: StudioState,
    onUpdateStudio: ((StudioState) -> StudioState) -> Unit
) {
    Text("Royal Backdrops & Gradients", style = MaterialTheme.typography.labelLarge, color = WarmIvory)
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(StudioPresets.backgrounds) { bg ->
            val selected = bg.id == state.background.id
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { onUpdateStudio { it.copy(background = bg) } }
                    .testTag("studio_bg_${bg.id}")
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 66.dp, height = 78.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(bg.startColor, bg.centerColor, bg.endColor)))
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) BrightGold else GoldHairline,
                            shape = RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (bg.imageRes != null) {
                        val preview = if (LocalInspectionMode.current) painterResource(bg.imageRes) else null
                        AsyncImage(
                            model = bg.imageRes,
                            contentDescription = bg.label,
                            placeholder = preview,
                            error = preview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(AntiqueGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = ObsidianVoid, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = bg.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) BrightGold else MutedParchment
                )
            }
        }
    }

    SliderControlRow(
        label = "Background Darkness",
        valueText = "${(state.overlayDim * 100).toInt()}%",
        value = state.overlayDim,
        range = 0.05f..0.85f,
        onValueChange = { v -> onUpdateStudio { it.copy(overlayDim = v) } }
    )
}

@Composable
private fun FontTabContent(
    state: StudioState,
    onUpdateStudio: ((StudioState) -> StudioState) -> Unit
) {
    Text("Typography Family", style = MaterialTheme.typography.labelLarge, color = WarmIvory)
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(StudioFont.entries) { font ->
            val selected = state.font == font
            FilterChip(
                selected = selected,
                onClick = { onUpdateStudio { it.copy(font = font) } },
                label = {
                    Text(
                        text = font.label,
                        fontFamily = font.fontFamily,
                        fontSize = 14.sp
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AntiqueGold.copy(alpha = 0.24f),
                    selectedLabelColor = BrightGold,
                    containerColor = PlumShadow,
                    labelColor = WarmIvory
                )
            )
        }
    }

    Text("Text Color", style = MaterialTheme.typography.labelLarge, color = WarmIvory)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        StudioPresets.textColors.forEach { color ->
            val selected = state.textColor == color
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(
                        width = if (selected) 2.5.dp else 1.dp,
                        color = if (selected) BrightGold else GoldHairline,
                        shape = CircleShape
                    )
                    .clickable { onUpdateStudio { it.copy(textColor = color) } },
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = ObsidianVoid,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilterChip(
            selected = state.isBold,
            onClick = { onUpdateStudio { it.copy(isBold = !it.isBold) } },
            leadingIcon = { Icon(Icons.Rounded.FormatBold, contentDescription = null, modifier = Modifier.size(16.dp)) },
            label = { Text("Bold") },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = AntiqueGold.copy(alpha = 0.24f),
                selectedLabelColor = BrightGold,
                containerColor = PlumShadow,
                labelColor = MutedParchment
            )
        )
        FilterChip(
            selected = state.textAlign == StudioTextAlign.LEFT,
            onClick = { onUpdateStudio { it.copy(textAlign = StudioTextAlign.LEFT) } },
            label = { Icon(Icons.AutoMirrored.Rounded.FormatAlignLeft, contentDescription = "Align left", modifier = Modifier.size(18.dp)) }
        )
        FilterChip(
            selected = state.textAlign == StudioTextAlign.CENTER,
            onClick = { onUpdateStudio { it.copy(textAlign = StudioTextAlign.CENTER) } },
            label = { Icon(Icons.Rounded.FormatAlignCenter, contentDescription = "Align center", modifier = Modifier.size(18.dp)) }
        )
        FilterChip(
            selected = state.textAlign == StudioTextAlign.RIGHT,
            onClick = { onUpdateStudio { it.copy(textAlign = StudioTextAlign.RIGHT) } },
            label = { Icon(Icons.AutoMirrored.Rounded.FormatAlignRight, contentDescription = "Align right", modifier = Modifier.size(18.dp)) }
        )
    }
}

@Composable
private fun StyleTabContent(
    state: StudioState,
    onUpdateStudio: ((StudioState) -> StudioState) -> Unit
) {
    SliderControlRow(
        label = "Font Size",
        valueText = "${state.fontSizeSp.toInt()} sp",
        value = state.fontSizeSp,
        range = 14f..32f,
        onValueChange = { v -> onUpdateStudio { it.copy(fontSizeSp = v) } }
    )
    SliderControlRow(
        label = "Line Spacing",
        valueText = String.format("%.2fx", state.lineHeightMultiplier),
        value = state.lineHeightMultiplier,
        range = 1.1f..2.0f,
        onValueChange = { v -> onUpdateStudio { it.copy(lineHeightMultiplier = v) } }
    )
    SliderControlRow(
        label = "Letter Spacing",
        valueText = String.format("%.1f", state.letterSpacingSp),
        value = state.letterSpacingSp,
        range = 0f..3f,
        onValueChange = { v -> onUpdateStudio { it.copy(letterSpacingSp = v) } }
    )

    ToggleRow("Ornamental Gold Frame", state.showGoldFrame) { checked ->
        onUpdateStudio { it.copy(showGoldFrame = checked) }
    }
    ToggleRow("Show Author Signature", state.showAuthor) { checked ->
        onUpdateStudio { it.copy(showAuthor = checked) }
    }
    ToggleRow("Show Category Tag", state.showCategoryTag) { checked ->
        onUpdateStudio { it.copy(showCategoryTag = checked) }
    }
    ToggleRow("Show Shayari Mahal Watermark", state.showWatermark) { checked ->
        onUpdateStudio { it.copy(showWatermark = checked) }
    }
}

@Composable
private fun EditTextTabContent(
    state: StudioState,
    onUpdateStudio: ((StudioState) -> StudioState) -> Unit
) {
    OutlinedTextField(
        value = state.text,
        onValueChange = { txt -> onUpdateStudio { it.copy(text = txt) } },
        label = { Text("Edit Shayari Text") },
        minLines = 3,
        maxLines = 6,
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AntiqueGold,
            unfocusedBorderColor = GoldHairline,
            focusedTextColor = WarmIvory,
            unfocusedTextColor = WarmIvory,
            cursorColor = AntiqueGold
        )
    )
    OutlinedTextField(
        value = state.author,
        onValueChange = { auth -> onUpdateStudio { it.copy(author = auth) } },
        label = { Text("Author / Your Name") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AntiqueGold,
            unfocusedBorderColor = GoldHairline,
            focusedTextColor = WarmIvory,
            unfocusedTextColor = WarmIvory,
            cursorColor = AntiqueGold
        )
    )
    OutlinedTextField(
        value = state.categoryLabel,
        onValueChange = { tag -> onUpdateStudio { it.copy(categoryLabel = tag.uppercase()) } },
        label = { Text("Top Badge Label") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AntiqueGold,
            unfocusedBorderColor = GoldHairline,
            focusedTextColor = WarmIvory,
            unfocusedTextColor = WarmIvory,
            cursorColor = AntiqueGold
        )
    )
}

@Composable
private fun SliderControlRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = WarmIvory)
            Text(valueText, style = MaterialTheme.typography.labelMedium, color = BrightGold)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = BrightGold,
                activeTrackColor = AntiqueGold,
                inactiveTrackColor = PlumShadow
            )
        )
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = WarmIvory)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianVoid,
                checkedTrackColor = AntiqueGold,
                uncheckedThumbColor = MutedParchment,
                uncheckedTrackColor = PlumShadow
            )
        )
    }
}
