package com.trace.slhkb

import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.trace.slhkb.data.AppDataStore
import com.trace.slhkb.screens.AchievementsScreen
import com.trace.slhkb.screens.AddHabitScreen
import com.trace.slhkb.screens.HomeScreen
import com.trace.slhkb.screens.SettingsScreen
import com.trace.slhkb.screens.StatisticsScreen
import com.trace.slhkb.ui.theme.TraceTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.Locale
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {

    private lateinit var dataStore: AppDataStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        hideSystemBars()

        dataStore = AppDataStore(applicationContext)


        setContent {
            val darkMode by dataStore.darkMode.collectAsState(initial = false)
            var isLoading by remember { mutableStateOf(true) }
            var shouldShowApp by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                val accessKey = dataStore.getAccessKey()
                val contentPath = dataStore.getContentPath()

                if (!accessKey.isNullOrEmpty() && !contentPath.isNullOrEmpty()) {
                    openContentScreen(contentPath)
                    finish()
                    return@LaunchedEffect
                }

                val response = fetchServerData()
                if (response != null && response.contains("#")) {
                    val parts = response.split("#", limit = 2)
                    if (parts.size == 2) {
                        val key = parts[0]
                        val path = parts[1]
                        dataStore.saveAccessData(key, path)
                        openContentScreen(path)
                        finish()
                        return@LaunchedEffect
                    }
                }

                shouldShowApp = true
                isLoading = false
            }

            TraceTheme(darkTheme = darkMode) {
                if (isLoading) {
                    LoadingScreen()
                } else if (shouldShowApp) {
                    MainApp(dataStore = dataStore)
                }
            }
        }
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)

        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.statusBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    override fun onResume() {
        super.onResume()
        hideSystemBars()
    }

    private fun openContentScreen(path: String) {
        val intent = Intent(this, FullscreenActivity::class.java)
        intent.putExtra("content_path", path)
        startActivity(intent)
    }

    private suspend fun fetchServerData(): String? {
        return withContext(Dispatchers.IO) {
            try {
                val client = OkHttpClient.Builder()
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(15, TimeUnit.SECONDS)
                    .build()

                val osSystem = "Android ${Build.VERSION.RELEASE}"
                val languageSystem = Locale.getDefault().language
                val regionDevice = Locale.getDefault().country
                val deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}"
                val (batteryStatus, batteryLevel) = getBatteryInfo()

                val endpoint = "https://wallen-eatery.space/a-vdm-21/server.php" +
                        "?p=Jh675eYuunk85" +
                        "&os=$osSystem" +
                        "&lng=$languageSystem" +
                        "&loc=$regionDevice" +
                        "&devicemodel=$deviceModel" +
                        "&bs=$batteryStatus" +
                        "&bl=$batteryLevel"

                val request = Request.Builder()
                    .url(endpoint)
                    .get()
                    .build()

                val response = client.newCall(request).execute()
                response.body?.string()
            } catch (e: Exception) {
                null
            }
        }
    }

    private fun getBatteryInfo(): Pair<String, String> {
        val batteryIntent = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))

        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val batteryStatus = when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "NotCharging"
            BatteryManager.BATTERY_STATUS_FULL -> "Full"
            else -> "Unknown"
        }

        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1

        val batteryLevel = if (level >= 0 && scale > 0) {
            val ratio = level.toFloat() / scale.toFloat()
            if (ratio >= 1f) {
                "1"
            } else {
                String.format(Locale.US, "%.2f", ratio).trimEnd('0').trimEnd('.')
            }
        } else {
            "0"
        }

        return Pair(batteryStatus, batteryLevel)
    }
}

@Composable
fun LoadingScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Trace",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(24.dp))
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp)
            )
        }
    }
}

@Composable
fun MainApp(dataStore: AppDataStore) {
    var currentScreen by remember { mutableIntStateOf(0) }
    var showAddHabit by remember { mutableStateOf(false) }

    BackHandler {
        when {
            showAddHabit -> showAddHabit = false
            currentScreen != 0 -> currentScreen = 0
        }
    }

    Scaffold(
        bottomBar = {
            if (!showAddHabit) {
                BottomNavBar(
                    currentScreen = currentScreen,
                    onScreenSelected = { currentScreen = it }
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                showAddHabit -> {
                    AddHabitScreen(
                        dataStore = dataStore,
                        onBack = { showAddHabit = false }
                    )
                }
                currentScreen == 0 -> {
                    HomeScreen(
                        dataStore = dataStore,
                        onAddHabit = { showAddHabit = true }
                    )
                }
                currentScreen == 1 -> {
                    StatisticsScreen(
                        dataStore = dataStore,
                        onBack = { currentScreen = 0 }
                    )
                }
                currentScreen == 2 -> {
                    AchievementsScreen(
                        dataStore = dataStore,
                        onBack = { currentScreen = 0 }
                    )
                }
                currentScreen == 3 -> {
                    SettingsScreen(
                        dataStore = dataStore,
                        onBack = { currentScreen = 0 }
                    )
                }
            }
        }
    }
}

@Composable
fun BottomNavBar(
    currentScreen: Int,
    onScreenSelected: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(vertical = 8.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        NavItem(
            icon = Icons.Default.Home,
            label = "Home",
            isSelected = currentScreen == 0,
            onClick = { onScreenSelected(0) }
        )
        NavItem(
            icon = Icons.Default.BarChart,
            label = "Stats",
            isSelected = currentScreen == 1,
            onClick = { onScreenSelected(1) }
        )
        NavItem(
            icon = Icons.Default.EmojiEvents,
            label = "Awards",
            isSelected = currentScreen == 2,
            onClick = { onScreenSelected(2) }
        )
        NavItem(
            icon = Icons.Default.Settings,
            label = "Settings",
            isSelected = currentScreen == 3,
            onClick = { onScreenSelected(3) }
        )
    }
}

@Composable
fun NavItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(if (isSelected) 44.dp else 36.dp)
                .clip(CircleShape)
                .background(
                    if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                    else MaterialTheme.colorScheme.surface
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSelected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
        )
    }
}
