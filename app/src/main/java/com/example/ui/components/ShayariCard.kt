package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ShayariCategory
import com.example.data.ShayariEntity
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CrimsonHeart
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.NotoDevanagariFontFamily
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PlumShadow
import com.example.ui.theme.VelvetCharcoal
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WhatsAppGreen
import com.example.util.ShareAndExportHelper

@Composable
fun ShayariCard(
    shayari: ShayariEntity,
    fontScale: Float = 1f,
    showAuthor: Boolean = true,
    highlightQuery: String = "",
    onToggleFavorite: () -> Unit,
    onCustomize: () -> Unit,
    onDeleteCustom: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val category = ShayariCategory.fromId(shayari.categoryId)
    val quoteFont = if (shayari.language == "HI") NotoDevanagariFontFamily else PlayfairDisplayFontFamily

    val heartScale by animateFloatAsState(
        targetValue = if (shayari.isFavorite) 1.18f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "heart_scale"
    )
    val heartColor by animateColorAsState(
        targetValue = if (shayari.isFavorite) CrimsonHeart else MutedParchment,
        label = "heart_color"
    )

    val cardShape = RoundedCornerShape(22.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        category.secondaryColor.copy(alpha = 0.52f),
                        VelvetCharcoal,
                        PlumShadow.copy(alpha = 0.92f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        category.accentColor.copy(alpha = 0.45f),
                        Color(0xFF3A3022),
                        AntiqueGold.copy(alpha = 0.28f)
                    )
                ),
                shape = cardShape
            )
            .testTag("shayari_card_${shayari.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top bar: category pill + optional custom delete
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 8.dp, top = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = category.accentColor.copy(alpha = 0.14f),
                    border = androidx.compose.foundation.BorderStroke(
                        0.8.dp,
                        category.accentColor.copy(alpha = 0.45f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = category.icon,
                            contentDescription = null,
                            tint = category.accentColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = category.title.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = BrightGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (shayari.isCustom && onDeleteCustom != null) {
                    IconButton(
                        onClick = onDeleteCustom,
                        modifier = Modifier.testTag("delete_custom_${shayari.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Delete custom shayari",
                            tint = MutedParchment,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                } else {
                    Text(
                        text = if (shayari.language == "HI") "हिंदी" else "HINGLISH",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedParchment.copy(alpha = 0.72f),
                        modifier = Modifier.padding(end = 10.dp)
                    )
                }
            }

            // Shayari quote body
            val annotatedText = androidx.compose.runtime.remember(shayari.text, highlightQuery) {
                buildHighlightedText(shayari.text, highlightQuery)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "“",
                    fontFamily = PlayfairDisplayFontFamily,
                    fontSize = 32.sp,
                    color = AntiqueGold.copy(alpha = 0.55f),
                    lineHeight = 20.sp
                )
                Text(
                    text = annotatedText,
                    fontFamily = quoteFont,
                    fontSize = (17.5f * fontScale).sp,
                    lineHeight = (27f * fontScale).sp,
                    color = WarmIvory,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                )
                if (showAuthor && shayari.author.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "— ${shayari.author} —",
                        style = MaterialTheme.typography.bodySmall,
                        color = AntiqueGold.copy(alpha = 0.85f),
                        fontStyle = FontStyle.Italic,
                        textAlign = TextAlign.Center
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = AntiqueGold.copy(alpha = 0.14f)
            )

            // Bottom accessible action bar (all IconButtons >= 48dp touch target)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("fav_btn_${shayari.id}")
                ) {
                    Icon(
                        imageVector = if (shayari.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(R.string.action_favorite),
                        tint = heartColor,
                        modifier = Modifier
                            .size(22.dp)
                            .scale(heartScale)
                    )
                }

                IconButton(
                    onClick = { ShareAndExportHelper.copyText(context, shayari.text, shayari.author) },
                    modifier = Modifier.testTag("copy_btn_${shayari.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = stringResource(R.string.action_copy),
                        tint = WarmIvory.copy(alpha = 0.88f),
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = { ShareAndExportHelper.shareToWhatsApp(context, shayari.text, shayari.author) },
                    modifier = Modifier.testTag("whatsapp_btn_${shayari.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Chat,
                        contentDescription = stringResource(R.string.action_whatsapp),
                        tint = WhatsAppGreen,
                        modifier = Modifier.size(21.dp)
                    )
                }

                IconButton(
                    onClick = { ShareAndExportHelper.shareText(context, shayari.text, shayari.author) },
                    modifier = Modifier.testTag("share_btn_${shayari.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = stringResource(R.string.action_share),
                        tint = WarmIvory.copy(alpha = 0.88f),
                        modifier = Modifier.size(20.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(AntiqueGold.copy(alpha = 0.14f))
                        .border(0.8.dp, AntiqueGold.copy(alpha = 0.45f), RoundedCornerShape(50.dp))
                        .clickable { onCustomize() }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("customize_btn_${shayari.id}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Palette,
                        contentDescription = stringResource(R.string.action_customize),
                        tint = BrightGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Post",
                        style = MaterialTheme.typography.labelMedium,
                        color = BrightGold
                    )
                }
            }
        }
    }
}

@Composable
fun OrnamentalSectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(width = 3.dp, height = 18.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(listOf(BrightGold, AntiqueGold))
                        )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = WarmIvory
                )
            }
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedParchment,
                    modifier = Modifier.padding(start = 11.dp, top = 2.dp)
                )
            }
        }

        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = AntiqueGold,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onActionClick() }
                    .padding(horizontal = 10.dp, vertical = 10.dp)
            )
        }
    }
}

private fun buildHighlightedText(
    source: String,
    rawQuery: String
) = buildAnnotatedString {
    append(source)
    val tokens = rawQuery.trim()
        .lowercase()
        .split(Regex("\\s+"))
        .filter { it.length >= 2 }
        .distinct()
    if (tokens.isEmpty()) return@buildAnnotatedString

    val lowerSource = source.lowercase()
    tokens.forEach { token ->
        var startIndex = 0
        while (startIndex < lowerSource.length) {
            val found = lowerSource.indexOf(token, startIndex)
            if (found < 0) break
            addStyle(
                style = SpanStyle(
                    color = BrightGold,
                    background = AntiqueGold.copy(alpha = 0.22f),
                    fontWeight = FontWeight.SemiBold
                ),
                start = found,
                end = (found + token.length).coerceAtMost(source.length)
            )
            startIndex = found + token.length
        }
    }
}

