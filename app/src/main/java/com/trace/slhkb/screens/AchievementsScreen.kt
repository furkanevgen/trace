package com.trace.slhkb.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trace.slhkb.data.AppDataStore

data class Achievement(
    val id: String,
    val icon: String,
    val title: String,
    val description: String,
    val requirement: Int,
    val currentProgress: Int,
    val color: Long
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementsScreen(
    dataStore: AppDataStore,
    onBack: () -> Unit
) {
    val habits by dataStore.habits.collectAsState(initial = emptyList())
    
    val totalCompletions = habits.sumOf { it.completedDates.size }
    val totalHabits = habits.size
    val maxStreak = habits.maxOfOrNull { calculateStreak(it.completedDates) } ?: 0
    
    val achievements = remember(habits) {
        listOf(
            Achievement(
                id = "first_habit",
                icon = "🌱",
                title = "First Step",
                description = "Create your first habit",
                requirement = 1,
                currentProgress = totalHabits,
                color = 0xFF4ECDC4
            ),
            Achievement(
                id = "habit_collector",
                icon = "📚",
                title = "Habit Collector",
                description = "Create 5 habits",
                requirement = 5,
                currentProgress = totalHabits,
                color = 0xFF6C5CE7
            ),
            Achievement(
                id = "getting_started",
                icon = "⭐",
                title = "Getting Started",
                description = "Complete 10 habit check-ins",
                requirement = 10,
                currentProgress = totalCompletions,
                color = 0xFFFFD93D
            ),
            Achievement(
                id = "dedicated",
                icon = "💪",
                title = "Dedicated",
                description = "Complete 50 habit check-ins",
                requirement = 50,
                currentProgress = totalCompletions,
                color = 0xFFFF6B6B
            ),
            Achievement(
                id = "unstoppable",
                icon = "🚀",
                title = "Unstoppable",
                description = "Complete 100 habit check-ins",
                requirement = 100,
                currentProgress = totalCompletions,
                color = 0xFFE17055
            ),
            Achievement(
                id = "streak_starter",
                icon = "🔥",
                title = "Streak Starter",
                description = "Reach a 3-day streak",
                requirement = 3,
                currentProgress = maxStreak,
                color = 0xFFFF6B6B
            ),
            Achievement(
                id = "week_warrior",
                icon = "🏆",
                title = "Week Warrior",
                description = "Reach a 7-day streak",
                requirement = 7,
                currentProgress = maxStreak,
                color = 0xFFFFD93D
            ),
            Achievement(
                id = "habit_master",
                icon = "👑",
                title = "Habit Master",
                description = "Reach a 30-day streak",
                requirement = 30,
                currentProgress = maxStreak,
                color = 0xFF6C5CE7
            ),
            Achievement(
                id = "legend",
                icon = "🌟",
                title = "Legend",
                description = "Complete 500 habit check-ins",
                requirement = 500,
                currentProgress = totalCompletions,
                color = 0xFF00B894
            )
        )
    }
    
    val unlockedCount = achievements.count { it.currentProgress >= it.requirement }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Achievements",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.secondary
                                    )
                                )
                            )
                            .padding(24.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "🏅",
                                fontSize = 48.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "$unlockedCount / ${achievements.size}",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Achievements Unlocked",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "All Achievements",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            items(achievements) { achievement ->
                AchievementCard(achievement)
            }
            
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun AchievementCard(achievement: Achievement) {
    val isUnlocked = achievement.currentProgress >= achievement.requirement
    val progress = (achievement.currentProgress.toFloat() / achievement.requirement).coerceIn(0f, 1f)
    
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 500),
        label = "progress"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isUnlocked) 1f else 0.7f),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) 
                Color(achievement.color).copy(alpha = 0.15f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        if (isUnlocked) Color(achievement.color).copy(alpha = 0.3f)
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = achievement.icon,
                    fontSize = 28.sp,
                    modifier = Modifier.alpha(if (isUnlocked) 1f else 0.5f)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = achievement.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isUnlocked) Color(achievement.color)
                        else MaterialTheme.colorScheme.onSurface
                    )
                    if (isUnlocked) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "✓",
                            color = Color(achievement.color),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = achievement.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = Color(achievement.color),
                    trackColor = Color(achievement.color).copy(alpha = 0.2f)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${achievement.currentProgress.coerceAtMost(achievement.requirement)} / ${achievement.requirement}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

