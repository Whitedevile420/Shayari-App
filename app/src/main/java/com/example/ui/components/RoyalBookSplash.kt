package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CrimsonHeart
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.WarmIvory
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Full-screen 3D royal leather-bound book-opening splash animation.
 * The cover hinges from the left spine and swings open alongside a fluttering gold-edged page,
 * revealing the inner title sheet before gracefully dissolving into the live app.
 */
@Composable
fun RoyalBookOpeningSplash(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val devName = stringResource(R.string.developer_name)
    val density = LocalDensity.current.density
    val scope = rememberCoroutineScope()

    val coverAngle = remember { Animatable(0f) }
    val innerPageAngle = remember { Animatable(0f) }
    val backdropAlpha = remember { Animatable(1f) }
    val zoomScale = remember { Animatable(1f) }

    val pulseTransition = rememberInfiniteTransition(label = "tap_pulse")
    val hintAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
        label = "hint_alpha"
    )

    suspend fun playOpenSequence() {
        // Swing hard front cover open like a real book hinged on left spine
        val coverJob = scope.launch {
            coverAngle.animateTo(
                targetValue = -112f,
                animationSpec = tween(durationMillis = 1050, easing = FastOutSlowInEasing)
            )
        }
        delay(220)
        // Flip delicate gold inner sheet right after the cover lifts
        val pageJob = scope.launch {
            innerPageAngle.animateTo(
                targetValue = -108f,
                animationSpec = tween(durationMillis = 880, easing = FastOutSlowInEasing)
            )
        }
        delay(420)
        // Gentle zoom & dissolve into live app Home page
        val zoomJob = scope.launch {
            zoomScale.animateTo(
                targetValue = 1.09f,
                animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing)
            )
        }
        val fadeJob = scope.launch {
            backdropAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing)
            )
        }
        coverJob.join()
        pageJob.join()
        zoomJob.join()
        fadeJob.join()
        onFinished()
    }

    LaunchedEffect(Unit) {
        delay(750)
        playOpenSequence()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .alpha(backdropAlpha.value)
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF1E1424), ObsidianVoid, Color(0xFF060508))
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                scope.launch {
                    playOpenSequence()
                }
            }
            .testTag("royal_book_splash"),
        contentAlignment = Alignment.Center
    ) {
        // Inner Revealed First Page (beneath the flipping sheets)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = zoomScale.value
                    scaleY = zoomScale.value
                }
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF1B1520), Color(0xFF110E16), Color(0xFF1D1510))
                    )
                )
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            OrnateBookBorder()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 42.dp, horizontal = 24.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(Color(0x33DFB858))
                        .border(1.dp, AntiqueGold, RoundedCornerShape(50.dp))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "✦  $devName  ✦",
                        fontFamily = CinzelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        letterSpacing = 1.3.sp,
                        color = BrightGold,
                        textAlign = TextAlign.Center
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "“",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontSize = 52.sp,
                        color = AntiqueGold.copy(alpha = 0.55f),
                        lineHeight = 28.sp
                    )
                    Text(
                        text = "Khushamdeed",
                        fontFamily = CinzelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        letterSpacing = 2.sp,
                        color = BrightGold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Toote hue dil ki khamoshi bhi\nek shayari hoti hai...",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontSize = 18.sp,
                        lineHeight = 28.sp,
                        fontStyle = FontStyle.Italic,
                        color = WarmIvory,
                        textAlign = TextAlign.Center
                    )
                }
                Text(
                    text = "1100+ Shayari & Quotes Ka Shahi Bhandar\n$devName",
                    fontFamily = CinzelFontFamily,
                    fontSize = 10.sp,
                    lineHeight = 16.sp,
                    letterSpacing = 1.2.sp,
                    color = MutedParchment,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Layer 2: Fluttering gold-edged translucent parchment page
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationY = innerPageAngle.value
                    cameraDistance = 18f * density
                    transformOrigin = TransformOrigin(0f, 0.5f)
                }
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFF231B12), Color(0xFF2E2419), Color(0xFF1F1811))
                    )
                )
                .border(
                    width = 1.5.dp,
                    color = AntiqueGold.copy(alpha = 0.55f)
                )
        ) {
            Box(
                modifier = Modifier
                    .width(26.dp)
                    .fillMaxHeight()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xAA000000), Color.Transparent)
                        )
                    )
            )
            // Subtle ruled gold lines simulating manuscript page
            Canvas(modifier = Modifier.fillMaxSize().padding(32.dp)) {
                var y = 60f
                while (y < size.height - 60f) {
                    drawLine(
                        color = AntiqueGold.copy(alpha = 0.08f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f
                    )
                    y += 42f
                }
            }
        }

        // Layer 3: Hard Leather-Bound Royal Front Book Cover (left-spine hinge!)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationY = coverAngle.value
                    cameraDistance = 18f * density
                    transformOrigin = TransformOrigin(0f, 0.5f)
                }
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF260F1A),
                            Color(0xFF130D19),
                            Color(0xFF1E1410)
                        )
                    )
                )
        ) {
            // Left Book Spine shadow & gold rib bands
            Box(
                modifier = Modifier
                    .width(34.dp)
                    .fillMaxHeight()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF0A060B),
                                Color(0xFF2E2216),
                                Color(0xFF0D080F),
                                Color.Transparent
                            )
                        )
                    )
            )

            // Outer ornate embossed gold border
            OrnateBookBorder(modifier = Modifier.padding(start = 28.dp, end = 22.dp, top = 42.dp, bottom = 42.dp))

            // Cover artwork, emblem, title, developer name
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 46.dp, end = 38.dp, top = 64.dp, bottom = 64.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(Color(0x38DFB858))
                            .border(1.2.dp, BrightGold, RoundedCornerShape(50.dp))
                            .padding(horizontal = 16.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "✦  $devName  ✦",
                            fontFamily = CinzelFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            letterSpacing = 1.3.sp,
                            color = BrightGold,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .width(120.dp)
                            .height(1.2.dp)
                            .background(AntiqueGold.copy(alpha = 0.85f))
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val logoPreview = if (LocalInspectionMode.current) painterResource(R.drawable.ic_shayari_logo) else null
                    Box(
                        modifier = Modifier
                            .size(124.dp)
                            .clip(CircleShape)
                            .border(2.dp, AntiqueGold, CircleShape)
                            .background(ObsidianVoid),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = R.drawable.ic_shayari_logo,
                            contentDescription = "Shayari Mahal Emblem",
                            placeholder = logoPreview,
                            error = logoPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "SHAYARI MAHAL",
                        fontFamily = CinzelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 27.sp,
                        letterSpacing = 2.6.sp,
                        color = BrightGold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Royal Edition • 1100+ Shayari & Quotes",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontSize = 15.sp,
                        fontStyle = FontStyle.Italic,
                        color = WarmIvory.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Broken Heart • Attitude • Royal • Motivational",
                        fontFamily = CinzelFontFamily,
                        fontSize = 9.5.sp,
                        letterSpacing = 1.1.sp,
                        color = CrimsonHeart.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Tap to open book",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontSize = 12.sp,
                        fontStyle = FontStyle.Italic,
                        color = MutedParchment,
                        modifier = Modifier.alpha(hintAlpha)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .width(96.dp)
                            .height(1.dp)
                            .background(AntiqueGold.copy(alpha = 0.6f))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(Color(0x38DFB858))
                            .border(1.2.dp, BrightGold, RoundedCornerShape(50.dp))
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "✦  $devName  ✦",
                            fontFamily = CinzelFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            letterSpacing = 1.3.sp,
                            color = BrightGold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrnateBookBorder(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val gold = AntiqueGold.copy(alpha = 0.78f)
        val dimGold = AntiqueGold.copy(alpha = 0.35f)
        val pad = 8f
        val innerPad = 20f

        drawRoundRect(
            color = gold,
            topLeft = Offset(pad, pad),
            size = androidx.compose.ui.geometry.Size(size.width - pad * 2, size.height - pad * 2),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f),
            style = Stroke(width = 3f)
        )
        drawRoundRect(
            color = dimGold,
            topLeft = Offset(innerPad, innerPad),
            size = androidx.compose.ui.geometry.Size(size.width - innerPad * 2, size.height - innerPad * 2),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f),
            style = Stroke(width = 1.5f)
        )

        // Four corner ornamental diamonds
        val cornerOffset = 34f
        val corners = listOf(
            Offset(cornerOffset, cornerOffset),
            Offset(size.width - cornerOffset, cornerOffset),
            Offset(cornerOffset, size.height - cornerOffset),
            Offset(size.width - cornerOffset, size.height - cornerOffset)
        )
        corners.forEach { c ->
            drawCircle(color = gold, radius = 5.5f, center = c)
            drawLine(
                color = gold,
                start = Offset(c.x - 14f, c.y),
                end = Offset(c.x + 14f, c.y),
                strokeWidth = 1.5f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = gold,
                start = Offset(c.x, c.y - 14f),
                end = Offset(c.x, c.y + 14f),
                strokeWidth = 1.5f,
                cap = StrokeCap.Round
            )
        }
    }
}
