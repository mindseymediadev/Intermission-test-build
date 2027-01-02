package com.ferhatozcelik.jetpackcomposetemplate.ui.activitys

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.ferhatozcelik.jetpackcomposetemplate.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

private const val SCHEDULE_URL =
    "https://raw.githubusercontent.com/mindseymediadev/Intermission-videos-test/refs/heads/main/intermission_daily_videos%20(1).json"
private const val DONATION_URL = "https://ko-fi.com/intermissionapp"

private const val PREFS_NAME = "intermission_prefs"
private const val KEY_HAS_SEEN_INTRO = "has_seen_intro"
private const val KEY_SELECTED_THEME = "selected_theme"
private const val KEY_WATCHED_VIDEOS = "watched_videos"

private const val CHANNEL_ID = "intermission_daily_channel"
private const val NOTIFICATION_ID = 1001
private const val DAILY_ALARM_REQUEST_CODE = 2001

enum class AppTheme(
    val id: String,
    val label: String,
    val scheme: ColorScheme
) {
    enum class AppTheme(
    val id: String,
    val label: String,
    val scheme: ColorScheme
) {
    WARM_PROJECTION(
        id = "warm_projection",
        label = "Warm Projection",
        scheme = darkColorScheme(
            primary = Color(0xFFE8B86D),
            onPrimary = Color(0xFF141210),
            background = Color(0xFF141210),
            surface = Color(0xFF1E1A17),
            onBackground = Color(0xFFF4EFEA),
            onSurface = Color(0xFFF4EFEA),
            onSurfaceVariant = Color(0xFFA89F95)
        )
    ),
    MIDNIGHT_SLATE(
        id = "midnight_slate",
        label = "Midnight Slate",
        scheme = darkColorScheme(
            primary = Color(0xFF7DA8C9),
            onPrimary = Color(0xFF0F1419),
            background = Color(0xFF0F1419),
            surface = Color(0xFF182028),
            onBackground = Color(0xFFEAEFF4),
            onSurface = Color(0xFFEAEFF4),
            onSurfaceVariant = Color(0xFF96A5B4)
        )
    ),
    OLED_TRUE_BLACK(
        id = "oled_true_black",
        label = "OLED True Black",
        scheme = darkColorScheme(
            primary = Color(0xFFE5E5E5),
            onPrimary = Color(0xFF000000),
            background = Color(0xFF000000),
            surface = Color(0xFF121212),
            onBackground = Color(0xFFFFFFFF),
            onSurface = Color(0xFFFFFFFF),
            onSurfaceVariant = Color(0xFFA0A0A0)
        )
    ),
    DEEP_FOREST(
        id = "deep_forest",
        label = "Deep Forest",
        scheme = darkColorScheme(
            primary = Color(0xFF84B59F),
            onPrimary = Color(0xFF0F1512),
            background = Color(0xFF0F1512),
            surface = Color(0xFF17211C),
            onBackground = Color(0xFFEDF3EF),
            onSurface = Color(0xFFEDF3EF),
            onSurfaceVariant = Color(0xFF92A49A)
        )
    ),
    CINEMA_CRIMSON(
        id = "cinema_crimson",
        label = "Cinema Crimson",
        scheme = darkColorScheme(
            primary = Color(0xFFE50914),
            onPrimary = Color(0xFFFFFFFF),
            background = Color(0xFF0D0D0F),
            surface = Color(0xFF16161A),
            onBackground = Color(0xFFF3F3F5),
            onSurface = Color(0xFFF3F3F5),
            onSurfaceVariant = Color(0xFF9E9EA8)
        )
    ),
    ESPRESSO(
        id = "espresso",
        label = "Espresso",
        scheme = darkColorScheme(
            primary = Color(0xFFD4A373),
            onPrimary = Color(0xFF140F0C),
            background = Color(0xFF140F0C),
            surface = Color(0xFF211914),
            onBackground = Color(0xFFF5ECE3),
            onSurface = Color(0xFFF5ECE3),
            onSurfaceVariant = Color(0xFFAE9C8F)
        )
    ),
    DUSK_VIOLET(
        id = "dusk_violet",
        label = "Dusk Violet",
        scheme = darkColorScheme(
            primary = Color(0xFFB388EB),
            onPrimary = Color(0xFF12101C),
            background = Color(0xFF12101C),
            surface = Color(0xFF1D192B),
            onBackground = Color(0xFFECE8F7),
            onSurface = Color(0xFFECE8F7),
            onSurfaceVariant = Color(0xFF9E96B5)
        )
    ),
    PARCHMENT(
        id = "parchment",
        label = "Parchment",
        scheme = lightColorScheme(
            primary = Color(0xFF6B4F3B),
            onPrimary = Color(0xFFF6F1E7),
            background = Color(0xFFF6F1E7),
            surface = Color(0xFFECE4D5),
            onBackground = Color(0xFF231D18),
            onSurface = Color(0xFF231D18),
            onSurfaceVariant = Color(0xFF6B5F54)
        )
    );

    companion object {
        fun fromId(id: String?): AppTheme {
            return entries.firstOrNull { it.id == id } ?: WARM_PROJECTION
        }
    }
}

data class DailyVideo(
    val date: String,
    val title: String,
    val creator: String,
    val durationSeconds: Int,
    val summary: String,
    val url: String
)

private fun extractYouTubeId(url: String): String? {
    val uri = Uri.parse(url)
    return when {
        uri.host?.contains("youtu.be") == true -> uri.lastPathSegment
        uri.getQueryParameter("v") != null -> uri.getQueryParameter("v")
        uri.pathSegments?.contains("embed") == true -> uri.lastPathSegment
        uri.pathSegments?.contains("shorts") == true -> uri.lastPathSegment
        else -> null
    }
}

private fun videoTrackingKey(video: DailyVideo): String {
    return extractYouTubeId(video.url)
        ?: video.url.trim().ifEmpty { video.date }
}

private fun loadWatchedVideos(context: Context): Set<String> {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return prefs.getStringSet(KEY_WATCHED_VIDEOS, emptySet())?.toSet() ?: emptySet()
}

private fun toggleWatchedVideo(context: Context, current: Set<String>, key: String): Set<String> {
    val updated = current.toMutableSet()
    if (!updated.add(key)) {
        updated.remove(key)
    }
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit().putStringSet(KEY_WATCHED_VIDEOS, updated).apply()
    return updated
}

private fun getAppVersionLabel(context: Context): String {
    return try {
        val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.PackageInfoFlags.of(0)
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0)
        }
        val versionName = packageInfo.versionName ?: "?"
        val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageInfo.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            packageInfo.versionCode.toLong()
        }
        "v$versionName (build $versionCode)"
    } catch (_: Exception) {
        "Build info unavailable"
    }
}

class DailyIntermissionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        IntermissionNotifications.ensureChannel(context)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val canPost = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

        if (canPost) {
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("Intermission")
                .setContentText("Today's video is ready.")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(contentIntent)
                .setAutoCancel(true)
                .build()

            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        }

        IntermissionNotifications.scheduleDailySixPm(context)
    }
}
private object IntermissionNotifications {
    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Daily Intermission",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily 6:00 PM reminder for today's Intermission video"
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    fun scheduleDailySixPm(context: Context) {
        ensureChannel(context)
        val zone = ZoneId.of("Europe/London")
        val now = ZonedDateTime.now(zone)
        var target = now.withHour(18).withMinute(0).withSecond(0).withNano(0)
        if (!target.isAfter(now)) {
            target = target.plusDays(1)
        }

        val intent = Intent(context, DailyIntermissionReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            DAILY_ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(AlarmManager::class.java)
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            target.toInstant().toEpochMilli(),
            pendingIntent
        )
    }
}

class MainActivity : ComponentActivity() {
    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            IntermissionNotifications.scheduleDailySixPm(this)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            IntermissionNotifications.scheduleDailySixPm(this)
        }

        setContent {
            var currentTheme by remember {
                mutableStateOf(
                    AppTheme.fromId(prefs.getString(KEY_SELECTED_THEME, AppTheme.WARM_PROJECTION.id))
                )
            }
            var showThemePicker by remember { mutableStateOf(false) }

            MaterialTheme(colorScheme = currentTheme.scheme) {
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
                            },
                            onOpenThemePicker = { showThemePicker = true }
                        )
                    } else {
                        IntermissionScreen(
                            onOpenIntro = { showIntro = true },
                            onOpenThemePicker = { showThemePicker = true }
                        )
                    }

                    if (showThemePicker) {
                        ThemePickerDialog(
                            currentTheme = currentTheme,
                            onSelectTheme = { selected ->
                                currentTheme = selected
                                prefs.edit().putString(KEY_SELECTED_THEME, selected.id).apply()
                                showThemePicker = false
                            },
                            onDismiss = { showThemePicker = false }
                        )
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun YouTubeIframePlayer(
    videoId: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val webView = remember(videoId) {
        WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(AndroidColor.BLACK)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                    val target = url ?: return false
                    return if (
                        target.contains("youtube.com/embed/") ||
                        target.contains("youtube-nocookie.com/embed/")
                    ) {
                        false
                    } else {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(target)))
                        }
                        true
                    }
                }
            }

            val embedUrl =
                "https://www.youtube-nocookie.com/embed/$videoId?playsinline=1&rel=0&modestbranding=1"
            val html = """
                <!DOCTYPE html>
                <html>
                  <head>
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <style>
                      html, body { margin: 0; padding: 0; width: 100%; height: 100%; background: #000; overflow: hidden; }
                      iframe { width: 100%; height: 100%; border: 0; }
                    </style>
                  </head>
                  <body>
                    <iframe
                      src="$embedUrl"
                      title="YouTube video player"
                      allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
                      referrerpolicy="strict-origin-when-cross-origin"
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
            webView.loadUrl("about:blank")
            webView.clearHistory()
            webView.removeAllViews()
            webView.destroy()
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f),
                shape = RoundedCornerShape(14.dp)
            )
    ) {
        AndroidView(
            factory = { webView },
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun ThemePickerDialog(
    currentTheme: AppTheme,
    onSelectTheme: (AppTheme) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Theme") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppTheme.entries.forEach { theme ->
                    val isSelected = theme == currentTheme
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)
                                },
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { onSelectTheme(theme) }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(theme.scheme.primary)
                                    .border(
                                        width = 1.dp,
                                        color = theme.scheme.background,
                                        shape = CircleShape
                                    )
                            )
                            Text(
                                text = theme.label,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                        if (isSelected) {
                            Text(
                                text = "Active",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
@Composable
private fun IntermissionHeader(
    subtitle: String? = null,
    watchedCount: Int? = null,
    onOpenThemePicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Image(
                painter = painterResource(id = R.mipmap.ic_launcher),
                contentDescription = "Intermission",
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Column {
                Text(
                    text = "Intermission",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                val subtitleText = listOfNotNull(
                    subtitle,
                    watchedCount?.let { "Watched: $it" }
                ).joinToString(" • ")
                if (subtitleText.isNotEmpty()) {
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        TextButton(onClick = onOpenThemePicker) {
            Text("Theme")
        }
    }
}

@Composable
private fun IntroScreen(
    onContinue: () -> Unit,
    onOpenThemePicker: () -> Unit
) {
    val context = LocalContext.current
    var showSupportDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            IntermissionHeader(
                subtitle = "About",
                onOpenThemePicker = onOpenThemePicker
            )

            Text(
                text = "One thoughtful video a day.",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "No feeds, no autoplay queues, and no recommendation loops. Just a single video worth finishing.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedButton(
                onClick = { showSupportDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Support Intermission")
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Enter Intermission")
            }

            Text(
                text = getAppVersionLabel(context),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (showSupportDialog) {
        AlertDialog(
            onDismissRequest = { showSupportDialog = false },
            title = { Text("Support Intermission") },
            text = {
                Text(
                    "I built Intermission to share thoughtful videos free from endless scrolling and the usual algorithm. Good knowledge shouldn't sit behind a paywall, and I don't want to clutter the app with adverts. If you enjoy using it and want to help keep the lights on, donations are genuinely appreciated."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        runCatching {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(DONATION_URL))
                            context.startActivity(intent)
                        }
                        showSupportDialog = false
                    }
                ) {
                    Text("Support on Ko-fi")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSupportDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun IntermissionScreen(
    onOpenIntro: () -> Unit,
    onOpenThemePicker: () -> Unit
) {
    val context = LocalContext.current
    val zone = remember { ZoneId.of("Europe/London") }

    var watchedIds by remember { mutableStateOf(loadWatchedVideos(context)) }
    var refreshKey by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var todayVideo by remember { mutableStateOf<DailyVideo?>(null) }

    LaunchedEffect(Unit) {
        var lastDate = LocalDate.now(zone)
        while (true) {
            delay(60_000L)
            val currentDate = LocalDate.now(zone)
            if (currentDate != lastDate) {
                lastDate = currentDate
                todayVideo = null
                refreshKey++
            }
        }
    }

    LaunchedEffect(refreshKey) {
        isLoading = true
        errorMessage = null
        val targetDate = LocalDate.now(zone).toString()

        val result = withContext(Dispatchers.IO) {
            runCatching {
                val rawJson = URL(SCHEDULE_URL).readText()
                val root = JSONObject(rawJson)
                val videosArray = root.getJSONArray("entries")
                var matched: DailyVideo? = null

                for (i in 0 until videosArray.length()) {
                    val item = videosArray.getJSONObject(i)
                    if (item.optString("date") == targetDate) {
                        matched = DailyVideo(
                            date = item.optString("date"),
                            title = item.optString("title"),
                            creator = item.optString("creator"),
                            durationSeconds = item.optInt("duration_seconds", 0),
                            summary = item.optString("summary"),
                            url = item.optString("url")
                        )
                        break
                    }
                }
                matched
            }
        }

        result.onSuccess { video ->
            todayVideo = video
            isLoading = false
        }.onFailure { err ->
            errorMessage = err.message ?: "Unable to load today's schedule."
            isLoading = false
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            IntermissionHeader(
                subtitle = LocalDate.now(zone).toString(),
                watchedCount = watchedIds.size,
                onOpenThemePicker = onOpenThemePicker
            )

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                errorMessage != null -> {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Couldn't load today's video",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = errorMessage ?: "Unknown error",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(onClick = { refreshKey++ }) {
                                Text("Refresh")
                            }
                        }
                    }
                }

                todayVideo == null -> {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "No video scheduled for today yet.",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            OutlinedButton(onClick = { refreshKey++ }) {
                                Text("Refresh")
                            }
                        }
                    }
                }

                else -> {
                    val video = todayVideo!!
                    val videoId = extractYouTubeId(video.url)
                    val trackingKey = videoTrackingKey(video)
                    val isWatched = trackingKey in watchedIds

                    if (videoId != null) {
                        YouTubeIframePlayer(videoId = videoId)
                    }

                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val minutes = video.durationSeconds / 60
                        val seconds = video.durationSeconds % 60
                        listOf(
                            video.creator,
                            "${minutes}m ${seconds}s"
                        ).filter { it.isNotBlank() }.forEach { label ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(999.dp)
                                )
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    if (video.summary.isNotBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(16.dp)
                                )
                        ) {
                            Text(
                                text = video.summary,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            watchedIds = toggleWatchedVideo(context, watchedIds, trackingKey)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        Text(if (isWatched) "Watched" else "Mark as Watched")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(video.url)))
                                }
                            },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 12.dp)
                        ) {
                            Text("Watch on YouTube")
                        }
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, video.title)
                                        putExtra(Intent.EXTRA_TEXT, "${video.title} — ${video.url}")
                                    }
                                    context.startActivity(
                                        Intent.createChooser(shareIntent, "Share Intermission")
                                    )
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Text("Share")
                        }
                        OutlinedButton(
                            onClick = { refreshKey++ },
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Text("Refresh")
                        }
                    }
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onOpenIntro) {
                    Text("About Intermission")
                }
                Text(
                    text = getAppVersionLabel(context),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
}
