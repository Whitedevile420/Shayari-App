package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.MidnightBase
import com.example.ui.theme.VelvetCharcoal

private val GoldFoilBrush = Brush.horizontalGradient(
    colors = listOf(
        Color(0xFFFFF4C8),
        Color(0xFFF6DE99),
        Color(0xFFDFB858),
        Color(0xFFFFF4C8)
    )
)

private val GoldGlowShadow = Shadow(
    color = Color(0xCCDFB858),
    offset = Offset(0f, 0f),
    blurRadius = 14f
)

@Composable
fun DeveloperTopRibbon(modifier: Modifier = Modifier) {
    val devName = stringResource(R.string.developer_name)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF1A120A),
                        Color(0xFF33230F),
                        Color(0xFF422C12),
                        Color(0xFF33230F),
                        Color(0xFF1A120A)
                    )
                )
            )
            .testTag("dev_top_ribbon")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0x33DFB858))
                    .border(
                        width = 1.dp,
                        brush = GoldFoilBrush,
                        shape = RoundedCornerShape(50.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "✦  $devName  ✦",
                    style = TextStyle(
                        brush = GoldFoilBrush,
                        fontFamily = CinzelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        letterSpacing = 1.2.sp,
                        shadow = GoldGlowShadow
                    ),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.2.dp)
                .background(GoldFoilBrush)
        )
    }
}

@Composable
fun DeveloperBottomRibbon(modifier: Modifier = Modifier) {
    val devName = stringResource(R.string.developer_name)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        VelvetCharcoal,
                        Color(0xFF2B1F10),
                        Color(0xFF3A2812),
                        Color(0xFF2B1F10),
                        MidnightBase
                    )
                )
            )
            .testTag("dev_bottom_ribbon")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.2.dp)
                .background(GoldFoilBrush)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0x2EDFB858))
                    .border(
                        width = 0.9.dp,
                        color = AntiqueGold.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(50.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "✦  $devName  ✦",
                    style = TextStyle(
                        brush = GoldFoilBrush,
                        fontFamily = CinzelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        letterSpacing = 1.0.sp,
                        shadow = GoldGlowShadow
                    ),
                    color = BrightGold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
