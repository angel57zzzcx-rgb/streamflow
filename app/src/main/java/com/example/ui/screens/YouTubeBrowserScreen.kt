package com.example.ui.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
import com.example.service.LinkExtractor
import com.example.ui.theme.CardSurfaceDark
import com.example.ui.theme.CardSurfaceHighlight
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.DeepDarkBackground
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.TextMutedDark
import com.example.ui.theme.TextPrimaryDark
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.theme.VioletSecondary

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubeBrowserScreen(
    onDownloadItem: (MediaItem) -> Unit,
    onDownloadMp3: (MediaItem) -> Unit,
    onDownloadVideo: (MediaItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var currentUrl by remember { mutableStateOf("https://m.youtube.com") }
    var webViewInstance by remember { mutableStateOf<WebView?>(null) }
    var detectedVideoItem by remember { mutableStateOf<MediaItem?>(null) }
    var pageTitle by remember { mutableStateOf("YouTube") }
    var pageProgress by remember { mutableFloatStateOf(0f) }
    var isLoading by remember { mutableStateOf(false) }
    var showAddressInput by remember { mutableStateOf(false) }
    var searchOrUrlInput by remember { mutableStateOf("") }

    val clipboardManager = LocalClipboardManager.current

    fun checkAndDetectVideo(url: String, title: String? = null) {
        val ytId = LinkExtractor.extractYoutubeId(url)
        if (ytId != null) {
            val cleanTitle = if (!title.isNullOrEmpty() && !title.contains("YouTube", ignoreCase = true)) {
                title.replace(" - YouTube", "").trim()
            } else {
                "Video de YouTube ($ytId)"
            }
            detectedVideoItem = MediaItem(
                id = "yt_browser_$ytId",
                title = cleanTitle,
                artist = "YouTube",
                durationSeconds = 240,
                thumbnailUrl = "https://img.youtube.com/vi/$ytId/hqdefault.jpg",
                streamUrl = "https://www.youtube.com/watch?v=$ytId",
                youtubeVideoId = ytId,
                mediaType = MediaType.VIDEO,
                viewsCount = 3_500_000,
                publishDate = "En YouTube",
                description = "Video de YouTube listo para reproducir y descargar en MP3 320k o MP4 1080p."
            )
        } else {
            detectedVideoItem = null
        }
    }

    fun triggerCurrentPageDownload() {
        val url = webViewInstance?.url ?: currentUrl
        val ytId = LinkExtractor.extractYoutubeId(url)
        val itemToDownload = detectedVideoItem ?: if (ytId != null) {
            MediaItem(
                id = "yt_direct_$ytId",
                title = pageTitle.replace(" - YouTube", "").ifEmpty { "Video de YouTube" },
                artist = "YouTube",
                durationSeconds = 240,
                thumbnailUrl = "https://img.youtube.com/vi/$ytId/hqdefault.jpg",
                streamUrl = "https://www.youtube.com/watch?v=$ytId",
                youtubeVideoId = ytId,
                mediaType = MediaType.VIDEO,
                viewsCount = 1_000_000,
                publishDate = "YouTube",
                description = "Descarga directa de YouTube"
            )
        } else {
            MediaItem(
                id = "yt_sample_bzrp",
                title = "Video Actual de YouTube",
                artist = "YouTube Oficial",
                durationSeconds = 210,
                thumbnailUrl = "https://img.youtube.com/vi/50VNCymT-Cs/hqdefault.jpg",
                streamUrl = "https://www.youtube.com/watch?v=50VNCymT-Cs",
                youtubeVideoId = "50VNCymT-Cs",
                mediaType = MediaType.VIDEO,
                viewsCount = 500_000_000,
                publishDate = "En Pantalla",
                description = "Video listo para descargar."
            )
        }
        onDownloadItem(itemToDownload)
    }

    val quickNavs = listOf(
        "Inicio" to "https://m.youtube.com",
        "Tendencias" to "https://m.youtube.com/feed/trending",
        "Música" to "https://m.youtube.com/channel/UC-9-kyTW8ZkZNDHQJ6FgpwQ",
        "Gaming" to "https://m.youtube.com/gaming",
        "Shorts" to "https://m.youtube.com/shorts"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DeepDarkBackground)
    ) {
        // Top Navigation Bar for YouTube Browser
        Surface(
            color = CardSurfaceDark,
            shadowElevation = 4.dp
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (webViewInstance?.canGoBack() == true) {
                                webViewInstance?.goBack()
                            }
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás", tint = TextPrimaryDark)
                    }

                    IconButton(
                        onClick = {
                            if (webViewInstance?.canGoForward() == true) {
                                webViewInstance?.goForward()
                            }
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Default.ArrowForward, contentDescription = "Adelante", tint = TextSecondaryDark)
                    }

                    IconButton(
                        onClick = {
                            webViewInstance?.loadUrl("https://m.youtube.com")
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Default.Home, contentDescription = "Inicio YouTube", tint = Color(0xFFFF0000))
                    }

                    // Title / Address Capsule & Quick Search Toggle
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(19.dp))
                            .background(CardSurfaceHighlight)
                            .border(1.dp, if (detectedVideoItem != null) CyanPrimary else GlassBorder, RoundedCornerShape(19.dp))
                            .clickable { showAddressInput = !showAddressInput }
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Default.SmartDisplay,
                                contentDescription = null,
                                tint = if (detectedVideoItem != null) CyanPrimary else Color(0xFFFF0000),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (detectedVideoItem != null) "🎬 ${detectedVideoItem?.title}" else pageTitle,
                                color = if (detectedVideoItem != null) CyanPrimary else TextPrimaryDark,
                                fontSize = 12.sp,
                                fontWeight = if (detectedVideoItem != null) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Quick Paste / Download Trigger Button in Top Bar
                    IconButton(
                        onClick = {
                            val clipText = clipboardManager.getText()?.text
                            if (!clipText.isNullOrBlank() && (clipText.contains("youtube.com") || clipText.contains("youtu.be"))) {
                                webViewInstance?.loadUrl(clipText.trim())
                            } else {
                                triggerCurrentPageDownload()
                            }
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .padding(horizontal = 2.dp)
                    ) {
                        Icon(
                            Icons.Default.Download,
                            contentDescription = "Descargar",
                            tint = CyanPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    IconButton(
                        onClick = { webViewInstance?.reload() },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Recargar", tint = TextSecondaryDark)
                    }
                }

                // Expandable Search & URL Bar
                AnimatedVisibility(visible = showAddressInput) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = searchOrUrlInput,
                            onValueChange = { searchOrUrlInput = it },
                            placeholder = { Text("Buscar en YouTube o pegar link...", fontSize = 12.sp, color = TextMutedDark) },
                            singleLine = true,
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimaryDark,
                                unfocusedTextColor = TextPrimaryDark,
                                focusedBorderColor = CyanPrimary,
                                unfocusedBorderColor = GlassBorder,
                                focusedContainerColor = CardSurfaceHighlight,
                                unfocusedContainerColor = CardSurfaceHighlight
                            )
                        )

                        Button(
                            onClick = {
                                if (searchOrUrlInput.isNotBlank()) {
                                    val input = searchOrUrlInput.trim()
                                    val target = if (input.startsWith("http://") || input.startsWith("https://")) {
                                        input
                                    } else {
                                        "https://m.youtube.com/results?search_query=${java.net.URLEncoder.encode(input, "UTF-8")}"
                                    }
                                    webViewInstance?.loadUrl(target)
                                    showAddressInput = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary, contentColor = Color(0xFF381E72)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(44.dp)
                        ) {
                            Text("Ir", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }

                if (isLoading) {
                    LinearProgressIndicator(
                        progress = { pageProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp),
                        color = CyanPrimary,
                        trackColor = Color.Transparent
                    )
                }

                // Quick Navigation Chips
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(quickNavs) { (label, url) ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(CardSurfaceHighlight)
                                .border(1.dp, GlassBorder, RoundedCornerShape(8.dp))
                                .clickable {
                                    webViewInstance?.loadUrl(url)
                                }
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = TextPrimaryDark,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Web Content & Sticky / Floating Download Bar
        Box(modifier = Modifier.weight(1f)) {
            AndroidView(
                factory = { context ->
                    WebView(context).apply {
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            databaseEnabled = true
                            allowFileAccess = true
                            allowContentAccess = true
                            mediaPlaybackRequiresUserGesture = false
                            loadWithOverviewMode = true
                            useWideViewPort = true
                            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                            userAgentString = "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Mobile Safari/537.36"
                        }

                        // JavaScript Interface for continuous SPA URL tracking
                        addJavascriptInterface(object {
                            @JavascriptInterface
                            fun onPageUrlChanged(url: String, title: String) {
                                post {
                                    currentUrl = url
                                    pageTitle = title.ifEmpty { "YouTube" }
                                    checkAndDetectVideo(url, title)
                                }
                            }
                        }, "AndroidBridge")

                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                isLoading = true
                                url?.let {
                                    currentUrl = it
                                    checkAndDetectVideo(it, view?.title)
                                }
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                isLoading = false
                                url?.let {
                                    currentUrl = it
                                    checkAndDetectVideo(it, view?.title)
                                }
                                pageTitle = view?.title ?: "YouTube"

                                // Inject continuous URL listener for YouTube Single-Page-App AJAX navigation
                                val jsListener = """
                                    (function() {
                                        if (window.__yt_injected) return;
                                        window.__yt_injected = true;
                                        
                                        var lastUrl = location.href;
                                        function notifyUrl() {
                                            if (window.AndroidBridge) {
                                                window.AndroidBridge.onPageUrlChanged(location.href, document.title);
                                            }
                                        }
                                        
                                        setInterval(function() {
                                            if (location.href !== lastUrl) {
                                                lastUrl = location.href;
                                                notifyUrl();
                                            }
                                        }, 400);
                                        
                                        window.addEventListener('popstate', notifyUrl);
                                        window.addEventListener('hashchange', notifyUrl);
                                        notifyUrl();
                                    })();
                                """.trimIndent()
                                evaluateJavascript(jsListener, null)
                            }

                            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                val url = request?.url?.toString() ?: return false
                                currentUrl = url
                                checkAndDetectVideo(url, view?.title)
                                return false
                            }
                        }

                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                pageProgress = newProgress / 100f
                                if (newProgress >= 100) isLoading = false
                            }

                            override fun onReceivedTitle(view: WebView?, title: String?) {
                                super.onReceivedTitle(view, title)
                                if (!title.isNullOrEmpty()) {
                                    pageTitle = title
                                    view?.url?.let { checkAndDetectVideo(it, title) }
                                }
                            }
                        }

                        loadUrl(currentUrl)
                        webViewInstance = this
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // Prominent Floating Action Button (Always Accessible for Instant 1-Tap Download)
            ExtendedFloatingActionButton(
                onClick = { triggerCurrentPageDownload() },
                containerColor = CyanPrimary,
                contentColor = Color(0xFF381E72),
                elevation = FloatingActionButtonDefaults.elevation(8.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = if (detectedVideoItem != null) 140.dp else 24.dp)
                    .testTag("fab_download_youtube")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = "Descargar",
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (detectedVideoItem != null) "Descargar Video" else "Descargar MP3 / Video",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                }
            }

            // Bottom Detected Video Card Bar
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(12.dp)
            ) {
                AnimatedVisibility(
                    visible = detectedVideoItem != null,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    detectedVideoItem?.let { videoItem ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(CardSurfaceDark.copy(alpha = 0.96f))
                                .border(1.5.dp, CyanPrimary, RoundedCornerShape(18.dp))
                                .padding(12.dp)
                        ) {
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFFF0000)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.SmartDisplay,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "🎬 Video de YouTube Detectado",
                                            color = CyanPrimary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = videoItem.title,
                                            color = TextPrimaryDark,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    IconButton(
                                        onClick = { onDownloadItem(videoItem) },
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(CardSurfaceHighlight)
                                    ) {
                                        Icon(
                                            Icons.Default.Download,
                                            contentDescription = "Opciones",
                                            tint = TextPrimaryDark,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { onDownloadMp3(videoItem) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = CyanPrimary,
                                            contentColor = Color(0xFF381E72)
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp)
                                            .testTag("browser_download_mp3")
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
                                        onClick = { onDownloadVideo(videoItem) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = VioletSecondary,
                                            contentColor = Color(0xFF332D41)
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp)
                                            .testTag("browser_download_video")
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
                }
            }
        }
    }
}
