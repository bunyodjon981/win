package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DesktopIconConfig
import com.example.data.IconGlyph
import com.example.data.IconPackStyle
import kotlinx.coroutines.launch

fun IconGlyph.toVector(): ImageVector = when (this) {
    IconGlyph.COMPUTER -> Icons.Rounded.Computer
    IconGlyph.FOLDER -> Icons.Rounded.Folder
    IconGlyph.BROWSER -> Icons.Rounded.Language
    IconGlyph.MUSIC -> Icons.Rounded.MusicNote
    IconGlyph.GALLERY -> Icons.Rounded.PhotoLibrary
    IconGlyph.GAMES -> Icons.Rounded.SportsEsports
    IconGlyph.SETTINGS -> Icons.Rounded.Settings
    IconGlyph.TRASH -> Icons.Rounded.Delete
    IconGlyph.TERMINAL -> Icons.Rounded.Terminal
    IconGlyph.CAMERA -> Icons.Rounded.PhotoCamera
    IconGlyph.SNOWFLAKE -> Icons.Rounded.AcUnit
    IconGlyph.STAR -> Icons.Rounded.Star
    IconGlyph.SHIELD -> Icons.Rounded.Security
    IconGlyph.CLOUD -> Icons.Rounded.Cloud
    IconGlyph.DOCUMENT -> Icons.Rounded.Description
    IconGlyph.VIDEO -> Icons.Rounded.Videocam
}

@Composable
fun DesktopIconTile(
    config: DesktopIconConfig,
    iconPack: IconPackStyle,
    showSnowCap: Boolean,
    modifier: Modifier = Modifier,
    iconSize: Dp = 58.dp,
    showLabel: Boolean = true,
    onClick: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val scaleAnim = remember { Animatable(1f) }
    var snowPileFactor by remember(showSnowCap, config.snowCapEnabled) {
        mutableFloatStateOf(if (showSnowCap && config.snowCapEnabled) 1f else 0f)
    }

    val cornerPercent = ((config.shape.cornerFraction + iconPack.cornerFraction) * 50f)
        .toInt()
        .coerceIn(8, 50)
    val shape = RoundedCornerShape(percent = cornerPercent)

    val customColor = Color(config.customColorArgb)
    val packBg = Color(iconPack.bgColorArgb)
    val packBorder = Color(iconPack.borderColorArgb)
    val glyphColor = Color(iconPack.glyphTintArgb)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .widthIn(min = 64.dp, max = 86.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable {
                scope.launch {
                    snowPileFactor = 0.2f
                    scaleAnim.animateTo(0.86f, spring(stiffness = 700f))
                    scaleAnim.animateTo(1.06f, spring(stiffness = 500f))
                    scaleAnim.animateTo(1f, spring(stiffness = 400f))
                    if (showSnowCap && config.snowCapEnabled) {
                        snowPileFactor = 1f
                    }
                }
                onClick()
            }
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .testTag("desktop_icon_${config.id}")
    ) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .scale(scaleAnim.value)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                customColor.copy(alpha = 0.42f),
                                packBg
                            )
                        )
                    )
                    .border(1.4.dp, packBorder.copy(alpha = 0.78f), shape)
            ) {
                Icon(
                    imageVector = config.glyph.toVector(),
                    contentDescription = config.title,
                    tint = glyphColor,
                    modifier = Modifier.size(iconSize * 0.54f)
                )
            }

            // Realistic snow cap piled on top of the app icon when snowy wallpaper/toggle is active
            if (showSnowCap && config.snowCapEnabled && snowPileFactor > 0.05f) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(y = (-3).dp)
                ) {
                    val w = size.width
                    val h = size.height * 0.34f * snowPileFactor
                    val snowPath = Path().apply {
                        moveTo(w * 0.06f, h * 0.55f)
                        cubicTo(w * 0.22f, -h * 0.18f, w * 0.45f, -h * 0.12f, w * 0.55f, h * 0.18f)
                        cubicTo(w * 0.68f, -h * 0.15f, w * 0.88f, 0f, w * 0.94f, h * 0.52f)
                        cubicTo(w * 0.85f, h * 0.95f, w * 0.72f, h * 0.62f, w * 0.60f, h * 0.88f)
                        cubicTo(w * 0.46f, h * 0.58f, w * 0.30f, h * 0.96f, w * 0.18f, h * 0.68f)
                        close()
                    }
                    drawPath(
                        path = snowPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White, Color(0xFFD8F0FF))
                        )
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.85f),
                        radius = w * 0.045f,
                        center = Offset(w * 0.25f, h * 0.25f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.85f),
                        radius = w * 0.035f,
                        center = Offset(w * 0.76f, h * 0.28f)
                    )
                }
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = config.title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .background(Color(0x70060B16), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}
