package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
import com.example.ui.components.MediaCardHorizontal
import com.example.ui.components.TopSearchBar
import com.example.ui.theme.CardSurfaceDark
import com.example.ui.theme.CardSurfaceHighlight
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.PinkAccent
import com.example.ui.theme.TextMutedDark
import com.example.ui.theme.TextPrimaryDark
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.theme.VioletSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    onPasteLink: (String) -> Unit,
    searchResults: List<MediaItem>,
    searchHistory: List<String>,
    liveSuggestions: List<String> = emptyList(),
    isSearching: Boolean,
    onPlayItem: (MediaItem) -> Unit,
    onDownloadItem: (MediaItem) -> Unit,
    onDownloadMp3: (MediaItem) -> Unit,
    onDownloadVideo: (MediaItem) -> Unit,
    onToggleFavorite: (MediaItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilterType by remember { mutableStateOf<MediaType?>(null) }

    val filteredResults = remember(searchResults, selectedFilterType) {
        if (selectedFilterType == null) searchResults
        else searchResults.filter { it.mediaType == selectedFilterType }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Search bar
        item {
            TopSearchBar(
                query = query,
                onQueryChange = onQueryChange,
                onSearch = onSearch,
                onPasteLink = onPasteLink,
                placeholderText = "Buscar cualquier video de YouTube o canción..."
            )
        }

        // Live YouTube Suggestions when typing
        if (query.isNotEmpty() && liveSuggestions.isNotEmpty() && !isSearching) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CardSurfaceDark)
                        .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
                        .padding(8.dp)
                ) {
                    Text(
                        text = "Sugerencias de YouTube en Vivo",
                        color = CyanPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                    liveSuggestions.forEach { suggestion ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    onQueryChange(suggestion)
                                    onSearch(suggestion)
                                }
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, tint = TextMutedDark, modifier = Modifier.size(16.dp))
                            Text(text = suggestion, color = TextPrimaryDark, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // Filter Pills when there's a search
        if (searchResults.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        null to "Todos los Resultados",
                        MediaType.AUDIO to "Solo Música (MP3)",
                        MediaType.VIDEO to "Solo Videos (MP4)"
                    ).forEach { (type, label) ->
                        val isSelected = selectedFilterType == type
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) CyanPrimary else CardSurfaceDark)
                                .border(1.dp, if (isSelected) CyanPrimary else GlassBorder, RoundedCornerShape(12.dp))
                                .clickable { selectedFilterType = type }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = label,
                                color = if (isSelected) Color(0xFF381E72) else TextPrimaryDark,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Loading indicator
        if (isSearching) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = CyanPrimary)
                }
            }
        }

        // Search History Section if query is empty
        if (query.isEmpty() && searchHistory.isNotEmpty()) {
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.History, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Búsquedas Recientes",
                            color = TextPrimaryDark,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        searchHistory.take(8).forEach { hist ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(CardSurfaceDark)
                                    .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                                    .clickable {
                                        onQueryChange(hist)
                                        onSearch(hist)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.Search, contentDescription = null, tint = TextMutedDark, modifier = Modifier.size(14.dp))
                                    Text(text = hist, color = TextSecondaryDark, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Trending search recommendations
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.TrendingUp, contentDescription = null, tint = PinkAccent, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Tendencias Populares para Descargar",
                            color = TextPrimaryDark,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    listOf(
                        "Bizarrap & Quevedo Session 52 MP3",
                        "Coldplay Viva La Vida 4K Video",
                        "Lofi Girl Beats para Estudiar",
                        "Luis Fonsi Despacito 1080p",
                        "Cyberpunk 2077 Night City 60FPS"
                    ).forEach { trendTag ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onQueryChange(trendTag)
                                    onSearch(trendTag)
                                }
                                .padding(vertical = 8.dp, horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(VioletSecondary.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.TrendingUp, contentDescription = null, tint = VioletSecondary, modifier = Modifier.size(16.dp))
                            }
                            Text(text = trendTag, color = TextPrimaryDark, fontSize = 14.sp)
                        }
                    }
                }
            }
        }

        // Search Results List
        if (query.isNotEmpty() && !isSearching) {
            if (filteredResults.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No se encontraron resultados para '$query'",
                            color = TextMutedDark,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                items(filteredResults, key = { it.id }) { item ->
                    MediaCardHorizontal(
                        item = item,
                        onPlay = { onPlayItem(item) },
                        onDownloadClick = { onDownloadItem(item) },
                        onDownloadMp3 = { onDownloadMp3(item) },
                        onDownloadVideo = { onDownloadVideo(item) },
                        onToggleFavorite = { onToggleFavorite(item) }
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}
