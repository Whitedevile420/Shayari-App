package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ShayariCategory
import com.example.data.ShayariEntity
import com.example.ui.StudioAspectRatio
import com.example.ui.components.OrnamentalSectionHeader
import com.example.ui.components.ShayariCard
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CrimsonHeart
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.NotoDevanagariFontFamily
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PlumShadow
import com.example.ui.theme.VelvetCharcoal
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WhatsAppGreen
import com.example.util.ShareAndExportHelper

@Composable
fun HomeScreen(
    dailyFeatured: ShayariEntity?,
    randomShayari: ShayariEntity?,
    randomCategoryFilter: String,
    instagramItems: List<ShayariEntity>,
    trendingItems: List<ShayariEntity>,
    categoryCounts: Map<String, Int>,
    totalCount: Int,
    fontScale: Float,
    showAuthor: Boolean,
    musicIsPlaying: Boolean,
    onOpenMusicSheet: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenCategory: (String) -> Unit,
    onSelectRandomCategory: (String) -> Unit,
    onShuffleRandom: () -> Unit,
    onToggleFavorite: (ShayariEntity) -> Unit,
    onOpenInStudio: (ShayariEntity, StudioAspectRatio?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val previewHeroPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_royal) else null

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val gridColumns = if (maxWidth >= 600.dp) 3 else 2

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Royal Top Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = AntiqueGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SHAYARI MAHAL",
                                fontFamily = CinzelFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                letterSpacing = 1.4.sp,
                                color = BrightGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "$totalCount+ Offline Royal & Broken Heart Shayari",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedParchment
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = if (musicIsPlaying) AntiqueGold.copy(alpha = 0.22f) else PlumShadow,
                            border = BorderStroke(
                                1.dp,
                                if (musicIsPlaying) AntiqueGold else GoldHairline
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .clickable { onOpenMusicSheet() }
                                .testTag("music_pill_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (musicIsPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.MusicNote,
                                    contentDescription = "Ambient music",
                                    tint = if (musicIsPlaying) BrightGold else MutedParchment,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (musicIsPlaying) "On" else "Music",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (musicIsPlaying) BrightGold else WarmIvory
                                )
                            }
                        }
                    }
                }
            }

            // 2. Daily Featured Hero Card
            if (dailyFeatured != null) {
                item {
                    val cat = ShayariCategory.fromId(dailyFeatured.categoryId)
                    val quoteFont = if (dailyFeatured.language == "HI") NotoDevanagariFontFamily else PlayfairDisplayFontFamily
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(255.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .border(
                                width = 1.2.dp,
                                brush = Brush.linearGradient(
                                    listOf(AntiqueGold.copy(alpha = 0.7f), GoldHairline, CrimsonHeart.copy(alpha = 0.45f))
                                ),
                                shape = RoundedCornerShape(26.dp)
                            )
                            .testTag("daily_hero_card")
                    ) {
                        AsyncImage(
                            model = R.drawable.img_hero_royal,
                            contentDescription = "Royal hero backdrop",
                            placeholder = previewHeroPainter,
                            error = previewHeroPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0xA60B0A0F),
                                            Color(0xCC0B0A0F),
                                            Color(0xEE0B0A0F)
                                        )
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50.dp),
                                    color = AntiqueGold.copy(alpha = 0.2f),
                                    border = BorderStroke(0.8.dp, AntiqueGold.copy(alpha = 0.6f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = BrightGold,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "AAJ KI KHAS SHAYARI",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BrightGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Text(
                                    text = cat.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MutedParchment
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            ) {
                                Text(
                                    text = dailyFeatured.text,
                                    fontFamily = quoteFont,
                                    fontSize = (18.5f * fontScale).sp,
                                    lineHeight = (27f * fontScale).sp,
                                    color = WarmIvory,
                                    textAlign = TextAlign.Center,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (showAuthor) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "— ${dailyFeatured.author} —",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontStyle = FontStyle.Italic,
                                        color = AntiqueGold
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { onToggleFavorite(dailyFeatured) }) {
                                    Icon(
                                        imageVector = if (dailyFeatured.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = "Favorite daily shayari",
                                        tint = if (dailyFeatured.isFavorite) CrimsonHeart else WarmIvory
                                    )
                                }
                                IconButton(onClick = {
                                    ShareAndExportHelper.copyText(context, dailyFeatured.text, dailyFeatured.author)
                                }) {
                                    Icon(
                                        imageVector = Icons.Outlined.ContentCopy,
                                        contentDescription = "Copy daily shayari",
                                        tint = WarmIvory
                                    )
                                }
                                IconButton(onClick = {
                                    ShareAndExportHelper.shareToWhatsApp(context, dailyFeatured.text, dailyFeatured.author)
                                }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Chat,
                                        contentDescription = "Share daily shayari to WhatsApp",
                                        tint = WhatsAppGreen
                                    )
                                }
                                Button(
                                    onClick = { onOpenInStudio(dailyFeatured, StudioAspectRatio.STORY) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AntiqueGold,
                                        contentColor = ObsidianVoid
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    shape = RoundedCornerShape(50.dp),
                                    modifier = Modifier.testTag("hero_create_post_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Palette,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Create Story", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }

            // 3. Random Shayari Generator Widget Card
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OrnamentalSectionHeader(
                        title = "Random Shayari",
                        subtitle = "Tap shuffle for an instant royal or broken heart line"
                    )

                    val quickMoods = listOf(
                        "ALL" to "All Moods",
                        ShayariCategory.BROKEN_HEART.id to "Dard",
                        ShayariCategory.ROYAL.id to "Royal",
                        ShayariCategory.ATTITUDE.id to "Attitude",
                        ShayariCategory.MOTIVATIONAL.id to "Motivational",
                        ShayariCategory.SAD.id to "Sad",
                        ShayariCategory.LOVE.id to "Ishq"
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(quickMoods) { (id, label) ->
                            FilterChip(
                                selected = randomCategoryFilter == id,
                                onClick = { onSelectRandomCategory(id) },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AntiqueGold.copy(alpha = 0.22f),
                                    selectedLabelColor = BrightGold,
                                    containerColor = PlumShadow,
                                    labelColor = MutedParchment
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = randomCategoryFilter == id,
                                    selectedBorderColor = AntiqueGold,
                                    borderColor = GoldHairline.copy(alpha = 0.5f)
                                )
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = VelvetCharcoal,
                        border = BorderStroke(1.dp, GoldHairline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("random_generator_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF1F1623), VelvetCharcoal, Color(0xFF1C1812))
                                    )
                                )
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AnimatedContent(
                                targetState = randomShayari,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "random_shayari_anim"
                            ) { item ->
                                if (item != null) {
                                    val qFont = if (item.language == "HI") NotoDevanagariFontFamily else PlayfairDisplayFontFamily
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = ShayariCategory.fromId(item.categoryId).hindiLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AntiqueGold
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = item.text,
                                            fontFamily = qFont,
                                            fontSize = (16.5f * fontScale).sp,
                                            lineHeight = (25f * fontScale).sp,
                                            color = WarmIvory,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "Loading shayari treasury...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedParchment
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = onShuffleRandom,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PlumShadow,
                                        contentColor = BrightGold
                                    ),
                                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.7f)),
                                    shape = RoundedCornerShape(50.dp),
                                    modifier = Modifier.testTag("shuffle_shayari_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shuffle,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Nayi Shayari")
                                }
                                if (randomShayari != null) {
                                    Spacer(modifier = Modifier.width(10.dp))
                                    IconButton(onClick = {
                                        ShareAndExportHelper.copyText(context, randomShayari.text, randomShayari.author)
                                    }) {
                                        Icon(
                                            imageVector = Icons.Outlined.ContentCopy,
                                            contentDescription = "Copy random shayari",
                                            tint = WarmIvory
                                        )
                                    }
                                    IconButton(onClick = {
                                        ShareAndExportHelper.shareToWhatsApp(context, randomShayari.text, randomShayari.author)
                                    }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Chat,
                                            contentDescription = "Share random shayari to WhatsApp",
                                            tint = WhatsAppGreen
                                        )
                                    }
                                    IconButton(onClick = { onOpenInStudio(randomShayari, null) }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Palette,
                                            contentDescription = "Customize random shayari",
                                            tint = BrightGold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Instagram Post Ready Captions Carousel
            if (instagramItems.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OrnamentalSectionHeader(
                            title = "Instagram Post Specials",
                            subtitle = "Royal, Attitude & 2-Line captions ready for 1:1 posts",
                            actionLabel = "See All",
                            onActionClick = { onOpenCategory(ShayariCategory.INSTA_ROYAL.id) }
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(instagramItems, key = { "ig_${it.id}" }) { igItem ->
                                val cat = ShayariCategory.fromId(igItem.categoryId)
                                val previewPainter = if (LocalInspectionMode.current) painterResource(cat.backdropRes) else null
                                Box(
                                    modifier = Modifier
                                        .width(230.dp)
                                        .height(172.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .border(1.dp, cat.accentColor.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                                        .clickable { onOpenInStudio(igItem, StudioAspectRatio.SQUARE) }
                                        .testTag("insta_special_${igItem.id}")
                                ) {
                                    AsyncImage(
                                        model = cat.backdropRes,
                                        contentDescription = cat.title,
                                        placeholder = previewPainter,
                                        error = previewPainter,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color(0xB80B0A0F))
                                    )
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = cat.title.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = cat.accentColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = igItem.text,
                                            fontFamily = if (igItem.language == "HI") NotoDevanagariFontFamily else PlayfairDisplayFontFamily,
                                            fontSize = 14.5.sp,
                                            lineHeight = 21.sp,
                                            color = WarmIvory,
                                            maxLines = 4,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Tap to design 1:1",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = BrightGold
                                            )
                                            Icon(
                                                imageVector = Icons.Outlined.Palette,
                                                contentDescription = null,
                                                tint = BrightGold,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. Poora Bhandar Categories Grid
            item {
                OrnamentalSectionHeader(
                    title = "Shayari Ka Bhandar",
                    subtitle = "12 royal categories • 100% offline reading"
                )
            }

            val categories = ShayariCategory.browsableCategories
            val rows = categories.chunked(gridColumns)
            items(rows) { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { category ->
                        val count = categoryCounts[category.id] ?: 0
                        CategoryTile(
                            category = category,
                            count = count,
                            onClick = { onOpenCategory(category.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(gridColumns - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // 6. Trending Royal & Dard Preview Feed
            if (trendingItems.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    OrnamentalSectionHeader(
                        title = "Mehfil-e-Khas",
                        subtitle = "Handpicked broken heart & royal attitude classics",
                        actionLabel = "Explore All",
                        onActionClick = { onOpenCategory("ALL") }
                    )
                }
                items(trendingItems, key = { "trend_${it.id}" }) { shayari ->
                    ShayariCard(
                        shayari = shayari,
                        fontScale = fontScale,
                        showAuthor = showAuthor,
                        onToggleFavorite = { onToggleFavorite(shayari) },
                        onCustomize = { onOpenInStudio(shayari, null) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryTile(
    category: ShayariCategory,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tileShape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .height(114.dp)
            .clip(tileShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        category.secondaryColor.copy(alpha = 0.85f),
                        VelvetCharcoal
                    )
                )
            )
            .border(1.dp, category.accentColor.copy(alpha = 0.42f), tileShape)
            .clickable { onClick() }
            .padding(14.dp)
            .testTag("category_tile_${category.id}")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(category.accentColor.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = null,
                        tint = category.accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = ObsidianVoid.copy(alpha = 0.55f)
                ) {
                    Text(
                        text = "$count",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrightGold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Column {
                Text(
                    text = category.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = category.hindiLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = category.accentColor.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
