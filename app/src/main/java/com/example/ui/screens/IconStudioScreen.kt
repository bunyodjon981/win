package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.DesktopIconConfig
import com.example.data.IconGlyph
import com.example.data.IconPackStyle
import com.example.data.IconShape
import com.example.ui.MainUiState
import com.example.ui.components.DesktopIconTile
import com.example.ui.components.toVector
import com.example.ui.theme.AeroSurface
import com.example.ui.theme.AuroraMint
import com.example.ui.theme.FrostCyan
import com.example.ui.theme.SubtleBorder

private val iconColorSwatches = listOf(
    0xFF38BDF8L, 0xFF2DD4BFL, 0xFFFBBF24L, 0xFFFB7185L,
    0xFFA78BFAL, 0xFF4ADE80L, 0xFF60A5FAL, 0xFFF472B6L
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IconStudioScreen(
    state: MainUiState,
    onSelectIconPack: (IconPackStyle) -> Unit,
    onUpdateIcon: (DesktopIconConfig) -> Unit,
    onResetIcons: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editingIcon by remember { mutableStateOf<DesktopIconConfig?>(null) }
    val showSnowPreview = state.selectedWallpaper.isSnowy || state.settings.snowOnIcons

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize().testTag("icon_studio_screen")
    ) {
        item {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Ikonkalar Studiyasi",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "Ilova ikonkalarini uslub, rang, shakl va qor qoplamasi bilan o'zgartiring",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = onResetIcons,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Qaytarish", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Qaytarish")
                }
            }
        }

        item {
            Text(
                text = "Tayyor Ikonka Paketlari (8 xil)",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(IconPackStyle.entries) { pack ->
                    val selected = pack == state.settings.iconPack
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) FrostCyan.copy(alpha = 0.16f) else AeroSurface,
                        modifier = Modifier
                            .width(146.dp)
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) FrostCyan else SubtleBorder,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelectIconPack(pack) }
                            .testTag("icon_pack_${pack.name.lowercase()}")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            DesktopIconTile(
                                config = state.settings.desktopIcons.first(),
                                iconPack = pack,
                                showSnowCap = showSnowPreview,
                                iconSize = 48.dp,
                                showLabel = false,
                                onClick = { onSelectIconPack(pack) }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = pack.labelUz,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) FrostCyan else Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Har bir ikonkani alohida o'zgartirish (bosing):",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = AeroSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SubtleBorder, RoundedCornerShape(22.dp))
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    state.settings.desktopIcons.forEach { iconCfg ->
                        DesktopIconTile(
                            config = iconCfg,
                            iconPack = state.settings.iconPack,
                            showSnowCap = showSnowPreview,
                            iconSize = 62.dp,
                            onClick = { editingIcon = iconCfg }
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF0E223D),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Qorli fonlarda avtomatik qor qoplamasi",
                        style = MaterialTheme.typography.titleMedium,
                        color = AuroraMint
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Qishki va qorli fon rasmlar yoqilganda, har bir ikonkaning ustiga yumshoq qor yog'ib yig'iladi. Windows 7 .EXE versiyasida bu bevosita ish stoli yorliqlari (.lnk) ustida ishlaydi.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFCBD5E1)
                    )
                }
            }
        }
    }

    editingIcon?.let { target ->
        IconEditorDialog(
            initial = target,
            onDismiss = { editingIcon = null },
            onSave = { updated ->
                onUpdateIcon(updated)
                editingIcon = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IconEditorDialog(
    initial: DesktopIconConfig,
    onDismiss: () -> Unit,
    onSave: (DesktopIconConfig) -> Unit
) {
    var title by remember { mutableStateOf(initial.title) }
    var glyph by remember { mutableStateOf(initial.glyph) }
    var colorArgb by remember { mutableLongStateOf(initial.customColorArgb) }
    var shape by remember { mutableStateOf(initial.shape) }
    var snowCap by remember { mutableStateOf(initial.snowCapEnabled) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0D1526),
        title = {
            Text("Ikonkani tahrirlash", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Ikonka nomi") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Belgisi (Ikonka):", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconGlyph.entries.forEach { g ->
                        val selected = g == glyph
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) FrostCyan.copy(alpha = 0.28f) else AeroSurface)
                                .border(1.dp, if (selected) FrostCyan else SubtleBorder, RoundedCornerShape(10.dp))
                                .clickable { glyph = g }
                        ) {
                            Icon(g.toVector(), contentDescription = g.labelUz, tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                    }
                }

                Text("Rangi:", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    iconColorSwatches.forEach { c ->
                        val selected = c == colorArgb
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color(c))
                                .border(2.dp, if (selected) Color.White else Color.Transparent, CircleShape)
                                .clickable { colorArgb = c }
                        ) {
                            if (selected) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                Text("Shakli:", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconShape.entries.forEach { s ->
                        val selected = s == shape
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) FrostCyan.copy(alpha = 0.25f) else AeroSurface,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, if (selected) FrostCyan else SubtleBorder, RoundedCornerShape(10.dp))
                                .clickable { shape = s }
                        ) {
                            Text(
                                text = s.labelUz,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Ustida qor to'plansin", style = MaterialTheme.typography.labelLarge)
                    Switch(checked = snowCap, onCheckedChange = { snowCap = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            title = title.ifBlank { initial.title },
                            glyph = glyph,
                            customColorArgb = colorArgb,
                            shape = shape,
                            snowCapEnabled = snowCap
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = FrostCyan, contentColor = Color(0xFF070B14))
            ) {
                Text("Saqlash")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Bekor qilish")
            }
        }
    )
}
