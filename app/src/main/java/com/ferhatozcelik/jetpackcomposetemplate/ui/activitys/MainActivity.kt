package com.ferhatozcelik.jetpackcomposetemplate.ui.activitys

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL
import java.time.LocalDate
import java.time.ZoneId

private const val SCHEDULE_URL =
    "https://raw.githubusercontent.com/mindseymediadev/Intermission-videos-test/refs/heads/main/intermission_daily_videos%20(1).json"

data class DailyVideo(
    val date: String,
    val title: String,
    val creator: String,
    val durationSeconds: Int,
    val summary: String,
    val url: String,
    val youtubeId: String
)

private fun extractYouTubeId(url: String): String {
    val uri = Uri.parse(url)
    uri.getQueryParameter("v")?.takeIf { it.isNotBlank() }?.let { return it }
    val segments = uri.pathSegments.orEmpty()
    if (segments.isNotEmpty()) {
        val last = segments.last()
        if (last.isNotBlank() && last != "watch") return last
    }
    return url
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    IntermissionScreen()
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubeEmbedPlayer(
    youtubeId: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val webView = remember(youtubeId) {
        WebView(context).apply {
            setBackgroundColor(Color.BLACK)
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()

            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                mediaPlaybackRequiresUserGesture = false
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            }

            val html = """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <style>
                        html, body {
                            margin: 0;
                            padding: 0;
                            background: #000;
                            width: 100%;
                            height: 100%;
                            overflow: hidden;
                        }
                        iframe {
                            width: 100%;
                            height: 100%;
                            border: 0;
                        }
                    </style>
                </head>
                <body>
                    <iframe
                        src="https://www.youtube-nocookie.com/embed/$youtubeId?playsinline=1&rel=0"
                        allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
                        allowfullscreen>
                    </iframe>
                </body>
                </html>
            """.trimIndent()

            loadDataWithBaseURL(
                "https://www.youtube-nocookie.com",
                html,
                "text/html",
                "utf-8",
                null
            )
        }
    }

    DisposableEffect(webView) {
        onDispose {
            webView.stopLoading()
            webView.destroy()
        }
    }

    AndroidView(
        factory = { webView },
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(16.dp))
    )
}

@Composable
fun IntermissionScreen() {
    val context = LocalContext.current
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var todayVideo by remember { mutableStateOf<DailyVideo?>(null) }

    LaunchedEffect(Unit) {
        try {
            val video = withContext(Dispatchers.IO) {
                val rawJson = URL(SCHEDULE_URL).readText()
                val root = JSONObject(rawJson)
                val entries = root.getJSONArray("entries")
                val today = LocalDate.now(ZoneId.of("Europe/London")).toString()

                var found: DailyVideo? = null
                for (i in 0 until entries.length()) {
                    val obj = entries.getJSONObject(i)
                    if (obj.optString("date") == today) {
                        val url = obj.getString("url")
                        val youtubeId = obj.optString("youtube_id").ifBlank { extractYouTubeId(url) }
                        found = DailyVideo(
                            date = obj.getString("date"),
                            title = obj.getString("title"),
                            creator = obj.getString("creator"),
                            durationSeconds = obj.getInt("duration_seconds"),
                            summary = obj.getString("summary"),
                            url = url,
                            youtubeId = youtubeId
                        )
                        break
                    }
                }
                found
            }
            todayVideo = video
        } catch (e: Exception) {
            errorMessage = "Could not load today's video: ${e.message}"
        } finally {
            isLoading = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        when {
            isLoading -> {
                CircularProgressIndicator()
            }
            errorMessage != null -> {
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error
                )
            }
            todayVideo == null -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Intermission",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No video scheduled for today yet.")
                }
            }
            else -> {
                val video = todayVideo!!
                val minutes = video.durationSeconds / 60
                val seconds = video.durationSeconds % 60
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    YouTubeEmbedPlayer(youtubeId = video.youtubeId)
                    Text(
                        text = "Intermission • ${video.date}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${video.creator} • ${minutes}m ${seconds}s",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = video.summary,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(video.url))
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Watch on YouTube")
                    }
                }
            }
        }
    }
}
