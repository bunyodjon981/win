package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.ClickEffectType
import com.example.data.WallpaperItem
import com.example.ui.MainUiState
import com.example.ui.components.DesktopIconTile
import com.example.ui.components.InteractiveWallpaperCanvas
import com.example.ui.theme.AeroSurface
import com.example.ui.theme.AuroraMint
import com.example.ui.theme.FrostCyan
import com.example.ui.theme.SubtleBorder

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveDesktopScreen(
    state: MainUiState,
    onSelectClickEffect: (ClickEffectType) -> Unit,
    onToggleSnowOnIcons: (Boolean) -> Unit,
    onChangeSnowIntensity: (Float) -> Unit,
    onApplyStatic: (WallpaperItem) -> Unit,
    onApplyLive: (WallpaperItem) -> Unit,
    onEditIconsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val active = state.selectedWallpaper
    val snowActive = active.isSnowy || state.settings.snowOnIcons
    var tapCount by remember { mutableIntStateOf(0) }
    var showControls by remember { mutableStateOf(true) }

    Box(modifier = modifier.fillMaxSize().testTag("interactive_desktop_screen")) {
        // Real-time interactive wallpaper & click-burst canvas
        InteractiveWallpaperCanvas(
            item = active,
            clickEffect = state.settings.clickEffect,
            snowEnabled = snowActive,
            snowIntensity = state.settings.snowIntensity,
            animateContinuously = true,
            interactiveTouch = true,
            onBackgroundTap = { tapCount++ },
            modifier = Modifier.fillMaxSize()
        )

        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
        ) {
            // Top Status Strip (Windows 7 Aero Glass Pill)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xAA070B14),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, FrostCyan.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = active.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = AuroraMint,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Bo'sh ekranga bosing ($tapCount) • ${state.settings.clickEffect.labelUz}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFCBD5E1),
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = FrostCyan.copy(alpha = 0.2f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showControls = !showControls }
                            .testTag("toggle_desktop_controls")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Rounded.Tune, contentDescription = "Sozlamalar", tint = FrostCyan, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (showControls) "Yashirish" else "Boshqaruv",
                                style = MaterialTheme.typography.labelLarge,
                                color = FrostCyan
                            )
                        }
                    }
                }
            }

            // Desktop Icons Grid (Snow settles on top of icons when snowActive!)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                state.settings.desktopIcons.forEach { iconCfg ->
                    DesktopIconTile(
                        config = iconCfg,
                        iconPack = state.settings.iconPack,
                        showSnowCap = snowActive,
                        onClick = {
                            if (iconCfg.id == "settings") {
                                onEditIconsClick()
                            }
                        }
                    )
                }
            }

            // Bottom Control Panel & Win7 Aero Taskbar
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (showControls) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xCC0A1120),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, SubtleBorder, RoundedCornerShape(20.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.AcUnit, contentDescription = null, tint = FrostCyan, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Ikonkalar ustida qor",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                }
                                Switch(
                                    checked = snowActive,
                                    onCheckedChange = onToggleSnowOnIcons,
                                    modifier = Modifier.testTag("snow_on_icons_switch")
                                )
                            }

                            if (snowActive) {
                                Slider(
                                    value = state.settings.snowIntensity,
                                    onValueChange = onChangeSnowIntensity,
                                    valueRange = 0.25f..1.4f,
                                    colors = SliderDefaults.colors(thumbColor = FrostCyan, activeTrackColor = FrostCyan),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            Text(
                                text = "Bosish animatsiyasi:",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF94A3B8)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(ClickEffectType.entries) { eff ->
                                    val selected = state.settings.clickEffect == eff
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSelectClickEffect(eff) },
                                        label = { Text(eff.labelUz) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = FrostCyan.copy(alpha = 0.25f),
                                            selectedLabelColor = FrostCyan,
                                            containerColor = AeroSurface
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = { onApplyStatic(active) },
                                    colors = ButtonDefaults.buttonColors(containerColor = AeroSurface, contentColor = Color.White),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Wallpaper, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Statik fon")
                                }
                                Button(
                                    onClick = { onApplyLive(active) },
                                    colors = ButtonDefaults.buttonColors(containerColor = FrostCyan, contentColor = Color(0xFF070B14)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Jonli fon")
                                }
                            }
                        }
                    }
                }

                // Windows 7 Aero Glass Taskbar strip
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xBB091326),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0x557DD3FC), RoundedCornerShape(16.dp))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(FrostCyan.copy(alpha = 0.3f))
                                    .border(1.dp, FrostCyan, CircleShape)
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = "Start", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            Text(
                                text = "Win7 Aero • ${state.settings.iconPack.labelUz}",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                        Text(
                            text = "Ikonkani tahrirlash →",
                            style = MaterialTheme.typography.labelLarge,
                            color = AuroraMint,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onEditIconsClick() }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}
