package com.ferhatozcelik.jetpackcomposetemplate.ui.activitys

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ferhatozcelik.jetpackcomposetemplate.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL
import java.time.LocalDate
import java.time.ZoneId

private const val SCHEDULE_URL =
    "https://raw.githubusercontent.com/mindseymediadev/Intermission-videos-test/refs/heads/main/intermission_daily_videos%20(1).json"

private const val PREFS_NAME = "intermission_prefs"
private const val KEY_HAS_SEEN_INTRO = "has_seen_intro"

data class DailyVideo(
    val date: String,
    val title: String,
    val creator: String,
    val durationSeconds: Int,
    val summary: String,
    val url: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var showIntro by remember {
                        mutableStateOf(!prefs.getBoolean(KEY_HAS_SEEN_INTRO, false))
                    }

                    if (showIntro) {
                        IntroScreen(
                            onContinue = {
                                prefs.edit().putBoolean(KEY_HAS_SEEN_INTRO, true).apply()
                                showIntro = false
                            }
                        )
                    } else {
                        IntermissionScreen(
                            onOpenIntro = { showIntro = true }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IntermissionHeader(
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Image(
            painter = painterResource(id = R.mipmap.ic_launcher),
            contentDescription = "Intermission logo",
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
        )
        Column {
            Text(
                text = "Intermission",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun IntroScreen(
    onContinue: () -> Unit
) {
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 0.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                ) {
                    Button(
                        onClick = onContinue,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("See today's video")
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            IntermissionHeader(subtitle = "One video a day")
            Text(
                text = "Welcome to Intermission.",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Intermission is a break from endless scrolling and the usual algorithm rabbit holes. Every day, it gives you one hand-picked video worth your time, along with who made it, how long it is, and a quick rundown of what it's about. Watch it, close the app, and come back tomorrow for the next one.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun IntermissionScreen(
    onOpenIntro: () -> Unit
) {
    val context = LocalContext.current
    var refreshKey by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var todayVideo by remember { mutableStateOf<DailyVideo?>(null) }

    LaunchedEffect(refreshKey) {
        isLoading = true
        errorMessage = null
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
                        found = DailyVideo(
                            date = obj.getString("date"),
                            title = obj.getString("title"),
                            creator = obj.getString("creator"),
                            durationSeconds = obj.getInt("duration_seconds"),
                            summary = obj.getString("summary"),
                            url = obj.getString("url")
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
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        when {
            isLoading -> {
                CircularProgressIndicator()
            }
            errorMessage != null -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error
                    )
                    OutlinedButton(onClick = { refreshKey++ }) {
                        Text("Refresh")
                    }
                    TextButton(onClick = onOpenIntro) {
                        Text("About Intermission")
                    }
                }
            }
            todayVideo == null -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IntermissionHeader()
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("No video scheduled for today yet.")
                    OutlinedButton(onClick = { refreshKey++ }) {
                        Text("Refresh")
                    }
                    TextButton(onClick = onOpenIntro) {
                        Text("About Intermission")
                    }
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
                    IntermissionHeader(subtitle = video.date)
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
                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(video.url))
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Watch on YouTube")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Today's Intermission: ${video.title} by ${video.creator} - ${video.url}"
                                    )
                                }
                                context.startActivity(
                                    Intent.createChooser(shareIntent, "Share today's video")
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Share")
                        }
                        OutlinedButton(
                            onClick = { refreshKey++ },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Refresh")
                        }
                    }
                    TextButton(
                        onClick = onOpenIntro,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("About Intermission")
                    }
                }
            }
        }
    }
}
