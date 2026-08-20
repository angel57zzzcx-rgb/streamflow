package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CardSurfaceDark
import com.example.ui.theme.CardSurfaceHighlight
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.PinkAccent
import com.example.ui.theme.TextMutedDark
import com.example.ui.theme.TextPrimaryDark
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.theme.VioletSecondary

@Composable
fun SettingsScreen(
    turboMode: Boolean,
    onToggleTurboMode: (Boolean) -> Unit,
    onClearCache: () -> Unit,
    modifier: Modifier = Modifier
) {
    var defaultAudioQuality by remember { mutableStateOf("320 kbps (Hi-Fi)") }
    var defaultVideoQuality by remember { mutableStateOf("1080p Full HD") }
    var hardwareAcceleration by remember { mutableStateOf(true) }
    var autoEmbedThumbnails by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Column {
                Text(
                    text = "Ajustes & Optimización",
                    color = TextPrimaryDark,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Configuración del motor de descarga y reproducción",
                    color = TextSecondaryDark,
                    fontSize = 12.sp
                )
            }
        }

        // Performance & Turbo Section
        item {
            SettingsCategoryHeader(title = "Rendimiento y Descargas", icon = Icons.Default.Speed, iconTint = CyanPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardSurfaceDark)
                    .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SettingsSwitchRow(
                    title = "Modo Turbo Multi-Hilo (5x)",
                    subtitle = "Descarga en múltiples canales simultáneos para máxima velocidad",
                    checked = turboMode,
                    onCheckedChange = onToggleTurboMode
                )

                SettingsSwitchRow(
                    title = "Aceleración por Hardware (GPU 60/120fps)",
                    subtitle = "Renderizado ultra fluido sin lag en interfaz y video",
                    checked = hardwareAcceleration,
                    onCheckedChange = { hardwareAcceleration = it }
                )

                SettingsSwitchRow(
                    title = "Incrustar Carátula y Metadatos ID3",
                    subtitle = "Añadir automáticamente portada y nombre de artista en archivos MP3",
                    checked = autoEmbedThumbnails,
                    onCheckedChange = { autoEmbedThumbnails = it }
                )
            }
        }

        // Quality Defaults Section
        item {
            SettingsCategoryHeader(title = "Calidades Predeterminadas", icon = Icons.Default.Headphones, iconTint = VioletSecondary)
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardSurfaceDark)
                    .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SettingsActionRow(
                    title = "Calidad de Audio por Defecto",
                    value = defaultAudioQuality,
                    icon = Icons.Default.Headphones,
                    onClick = {
                        defaultAudioQuality = when (defaultAudioQuality) {
                            "320 kbps (Hi-Fi)" -> "FLAC Lossless"
                            "FLAC Lossless" -> "256 kbps"
                            else -> "320 kbps (Hi-Fi)"
                        }
                    }
                )

                SettingsActionRow(
                    title = "Calidad de Video por Defecto",
                    value = defaultVideoQuality,
                    icon = Icons.Default.Movie,
                    onClick = {
                        defaultVideoQuality = when (defaultVideoQuality) {
                            "1080p Full HD" -> "4K Ultra HD"
                            "4K Ultra HD" -> "720p HD"
                            else -> "1080p Full HD"
                        }
                    }
                )

                SettingsActionRow(
                    title = "Directorio de Almacenamiento",
                    value = "/Download/StreamFlow",
                    icon = Icons.Default.Folder,
                    onClick = {}
                )
            }
        }

        // Storage & Cache cleaner
        item {
            SettingsCategoryHeader(title = "Almacenamiento", icon = Icons.Default.CleaningServices, iconTint = EmeraldSuccess)
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardSurfaceDark)
                    .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Caché Temporal de Streaming", color = TextPrimaryDark, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text("Libera memoria RAM y espacio temporal", color = TextSecondaryDark, fontSize = 12.sp)
                    }

                    Button(
                        onClick = onClearCache,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess.copy(alpha = 0.2f), contentColor = EmeraldSuccess),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Limpiar", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // About StreamFlow
        item {
            SettingsCategoryHeader(title = "Acerca de la Aplicación", icon = Icons.Default.Info, iconTint = CyanPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardSurfaceDark)
                    .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("StreamFlow v2.5 Pro", color = CyanPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Diseñada para ofrecer la experiencia más rápida, fluida y sin interrupciones para buscar, escuchar, ver videos de YouTube y descargar todo tipo de música y videos gratis en la máxima calidad.",
                    color = TextSecondaryDark,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(90.dp))
        }
    }
}

@Composable
private fun SettingsCategoryHeader(title: String, icon: ImageVector, iconTint: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
        Text(text = title, color = TextPrimaryDark, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = TextPrimaryDark, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = TextSecondaryDark, fontSize = 11.sp, lineHeight = 14.sp)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = CyanPrimary,
                uncheckedThumbColor = TextMutedDark,
                uncheckedTrackColor = CardSurfaceHighlight
            )
        )
    }
}

@Composable
private fun SettingsActionRow(
    title: String,
    value: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(icon, contentDescription = null, tint = TextMutedDark, modifier = Modifier.size(18.dp))
            Text(title, color = TextPrimaryDark, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
        Text(value, color = CyanPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
