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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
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
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

private const val SCHEDULE_URL =
    "https://raw.githubusercontent.com/mindseymediadev/Intermission-videos-test/refs/heads/main/intermission_daily_videos%20(1).json"

private const val PREFS_NAME = "intermission_prefs"
private const val KEY_HAS_SEEN_INTRO = "has_seen_intro"
private const val KEY_SELECTED_THEME = "selected_theme"

private const val CHANNEL_ID = "intermission_daily_channel"
private const val NOTIFICATION_ID = 1001
private const val DAILY_ALARM_REQUEST_CODE = 2001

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

        // Schedule the next 6:00 PM UK alarm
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

    AndroidView(
        factory = { webView },
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(12.dp))
    )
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
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
        TextButton(onClick = onOpenThemePicker) {
            Text("Theme")
        }
    }
}

@Composable
fun IntroScreen(
    onContinue: () -> Unit,
    onOpenThemePicker: () -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(color = MaterialTheme.colorScheme.background) {
                IntermissionHeader(
                    subtitle = "One video a day",
                    onOpenThemePicker = onOpenThemePicker,
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                )
            }
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.background) {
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
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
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
            Text(
                text = getAppVersionLabel(context),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun IntermissionScreen(
    onOpenIntro: () -> Unit,
    onOpenThemePicker: () -> Unit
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

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(color = MaterialTheme.colorScheme.background) {
                IntermissionHeader(
                    subtitle = todayVideo?.date,
                    onOpenThemePicker = onOpenThemePicker,
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                errorMessage != null -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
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
                        Text(
                            text = getAppVersionLabel(context),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
                todayVideo == null -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("No video scheduled for today yet.")
                        OutlinedButton(onClick = { refreshKey++ }) {
                            Text("Refresh")
                        }
                        TextButton(onClick = onOpenIntro) {
                            Text("About Intermission")
                        }
                        Text(
                            text = getAppVersionLabel(context),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
                else -> {
                    val video = todayVideo!!
                    val minutes = video.durationSeconds / 60
                    val seconds = video.durationSeconds % 60
                    val videoId = remember(video.url) { extractYouTubeId(video.url) }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (videoId != null) {
                            YouTubeIframePlayer(videoId = videoId)
                        }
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
                        Text(
                            text = getAppVersionLabel(context),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }
            }
        }
    }
}
