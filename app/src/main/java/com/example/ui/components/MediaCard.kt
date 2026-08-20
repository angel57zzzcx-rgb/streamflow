package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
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
fun MediaCardHorizontal(
    item: MediaItem,
    onPlay: () -> Unit,
    onDownloadClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDownloadMp3: (() -> Unit)? = null,
    onDownloadVideo: (() -> Unit)? = null,
    onEditMetadata: (() -> Unit)? = null,
    onTrimAudio: (() -> Unit)? = null,
    onConvertToAudio: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardSurfaceDark)
            .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
            .clickable { onPlay() }
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Thumbnail with duration and YouTube badge
        Box(
            modifier = Modifier
                .size(92.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(CardSurfaceHighlight)
        ) {
            AsyncImage(
                model = item.thumbnailUrl,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Play overlay icon in center
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Reproducir",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Duration badge
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.Black.copy(alpha = 0.8f))
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text(
                    text = item.formattedDuration,
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Media type or YouTube badge
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        if (item.youtubeVideoId.isNotEmpty()) Color(0xFFFF0000).copy(alpha = 0.9f)
                        else if (item.mediaType == MediaType.AUDIO) VioletSecondary.copy(alpha = 0.9f)
                        else CyanPrimary.copy(alpha = 0.9f)
                    )
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (item.youtubeVideoId.isNotEmpty()) {
                        Icon(Icons.Default.SmartDisplay, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
                        Text("YouTube", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    } else if (item.mediaType == MediaType.AUDIO) {
                        Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
                        Text("MP3", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Default.Movie, contentDescription = null, tint = Color.Black, modifier = Modifier.size(10.dp))
                        Text("MP4", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Info Column
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = item.title,
                color = TextPrimaryDark,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = item.artist,
                color = CyanPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (item.formattedViews.isNotEmpty()) {
                    Text(
                        text = item.formattedViews,
                        color = TextMutedDark,
                        fontSize = 11.sp
                    )
                    Text(text = "•", color = TextMutedDark, fontSize = 11.sp)
                }

                Text(
                    text = item.category,
                    color = VioletSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Action Download Button & Menu
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // Main Download selector button
            IconButton(
                onClick = onDownloadClick,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(CyanPrimary)
                    .testTag("download_button_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.Download,
                    contentDescription = "Descargar MP3 o Video",
                    tint = Color(0xFF381E72),
                    modifier = Modifier.size(20.dp)
                )
            }

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Opciones",
                        tint = TextSecondaryDark,
                        modifier = Modifier.size(18.dp)
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier.background(CardSurfaceDark)
                ) {
                    DropdownMenuItem(
                        text = { Text("Descargar MP3 (320 kbps)", color = CyanPrimary, fontWeight = FontWeight.Bold) },
                        leadingIcon = { Icon(Icons.Default.Headphones, contentDescription = null, tint = CyanPrimary) },
                        onClick = {
                            menuExpanded = false
                            if (onDownloadMp3 != null) onDownloadMp3() else onDownloadClick()
                        }
                    )

                    DropdownMenuItem(
                        text = { Text("Descargar Video MP4 (1080p/4K)", color = TextPrimaryDark, fontWeight = FontWeight.Bold) },
                        leadingIcon = { Icon(Icons.Default.Movie, contentDescription = null, tint = VioletSecondary) },
                        onClick = {
                            menuExpanded = false
                            if (onDownloadVideo != null) onDownloadVideo() else onDownloadClick()
                        }
                    )

                    DropdownMenuItem(
                        text = {
                            Text(
                                if (item.isFavorite) "Quitar de Favoritos" else "Añadir a Favoritos",
                                color = TextPrimaryDark
                            )
                        },
                        leadingIcon = {
                            Icon(
                                if (item.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = null,
                                tint = PinkAccent
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onToggleFavorite()
                        }
                    )

                    if (item.isDownloaded && onEditMetadata != null) {
                        DropdownMenuItem(
                            text = { Text("Editar Etiquetas ID3", color = TextPrimaryDark) },
                            onClick = {
                                menuExpanded = false
                                onEditMetadata()
                            }
                        )
                    }

                    if (item.isDownloaded && onTrimAudio != null) {
                        DropdownMenuItem(
                            text = { Text("Crear Tono de Llamada", color = TextPrimaryDark) },
                            onClick = {
                                menuExpanded = false
                                onTrimAudio()
                            }
                        )
                    }

                    if (item.mediaType == MediaType.VIDEO && onConvertToAudio != null) {
                        DropdownMenuItem(
                            text = { Text("Convertir a MP3", color = TextPrimaryDark) },
                            onClick = {
                                menuExpanded = false
                                onConvertToAudio()
                            }
                        )
                    }

                    if (item.isDownloaded && onDelete != null) {
                        DropdownMenuItem(
                            text = { Text("Eliminar Archivo", color = Color(0xFFF2B8B5)) },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VideoFeatureCard(
    item: MediaItem,
    onPlay: () -> Unit,
    onDownloadClick: () -> Unit,
    onDownloadMp3: () -> Unit,
    onDownloadVideo: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardSurfaceDark)
            .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
    ) {
        // Thumbnail & Video Player Trigger Area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .background(CardSurfaceHighlight)
                .clickable { onPlay() }
        ) {
            AsyncImage(
                model = item.thumbnailUrl,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Gradient overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                        )
                    )
            )

            // Center Play Icon with ripple
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(CyanPrimary.copy(alpha = 0.9f))
                    .border(2.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Reproducir Video en YouTube",
                    tint = Color(0xFF381E72),
                    modifier = Modifier.size(34.dp)
                )
            }

            // Duration badge
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.85f))
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Text(
                    text = item.formattedDuration,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // YouTube Quality badge
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFFFF0000).copy(alpha = 0.9f))
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.SmartDisplay, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                    Text(
                        text = "YouTube 4K 60FPS",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Info and Direct Dual Download Buttons
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Text(
                text = item.title,
                color = TextPrimaryDark,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "${item.artist} • ${item.formattedViews} • ${item.publishDate}",
                color = TextSecondaryDark,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Direct Action Buttons: MP3 and Video (MP4)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onDownloadMp3,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyanPrimary,
                        contentColor = Color(0xFF381E72)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .testTag("featured_download_mp3")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Headphones, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("Descargar MP3", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = onDownloadVideo,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VioletSecondary,
                        contentColor = Color(0xFF332D41)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .testTag("featured_download_video")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Movie, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("Descargar Video", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
