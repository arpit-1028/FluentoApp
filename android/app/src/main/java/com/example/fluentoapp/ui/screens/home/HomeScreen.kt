package com.example.fluentoapp.ui.screens.home

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fluentoapp.data.local.TokenDataStore
import com.example.fluentoapp.ui.theme.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onStartQuiz:          () -> Unit = {},
    onStartPronunciation: () -> Unit = {},
    onLogout:             () -> Unit = {}
) {
    val context          = LocalContext.current
    val tokenDataStore   = remember { TokenDataStore(context) }
    val scope            = rememberCoroutineScope()
    val drawerState      = rememberDrawerState(DrawerValue.Closed)

    // User ka naam DataStore se lo
    var userName by remember { mutableStateOf("Learner") }
    var userEmail by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        userName  = tokenDataStore.userNameFlow.first() ?: "Learner"
    }

    // Sidebar (Navigation Drawer) with main content
    ModalNavigationDrawer(
        drawerState   = drawerState,
        drawerContent = {
            SidebarContent(
                userName  = userName,
                onProfile = { scope.launch { drawerState.close() } },
                onLogout  = {
                    scope.launch {
                        tokenDataStore.clearAll() // token delete karo
                        onLogout()
                    }
                }
            )
        }
    ) {
        Scaffold(
            topBar = {
                HomeTopBar(
                    userName    = userName,
                    onMenuClick = { scope.launch { drawerState.open() } }
                )
            },
            containerColor = Background
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.height(20.dp))

                // Streak + XP banner
                DailyStreakBanner()

                Spacer(Modifier.height(24.dp))

                // Section title
                Text(
                    "Continue Learning",
                    style = MaterialTheme.typography.titleLarge,
                    color = Slate900
                )
                Spacer(Modifier.height(12.dp))

                // Main feature cards
                FeatureCard(
                    emoji       = "📝",
                    title       = "Translation Quiz",
                    description = "Translate Hindi to English\nEasy, Medium & Hard levels",
                    gradient    = listOf(Indigo600, Indigo500),
                    xpInfo      = "Up to 30 XP per answer",
                    onClick     = onStartQuiz
                )

                Spacer(Modifier.height(16.dp))

                FeatureCard(
                    emoji       = "🎤",
                    title       = "Pronunciation Test",
                    description = "Speak & get instant AI score\nImprove your English accent",
                    gradient    = listOf(Coral500, Color(0xFFE8580A)),
                    xpInfo      = "Up to 40 XP per word",
                    onClick     = onStartPronunciation
                )

                Spacer(Modifier.height(24.dp))

                // Quick stats row
                Text("Your Progress", style = MaterialTheme.typography.titleLarge, color = Slate900)
                Spacer(Modifier.height(12.dp))
                QuickStatsRow()

                Spacer(Modifier.height(24.dp))

                // Coming soon
                ComingSoonCard()

                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

// ── Top App Bar ────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopBar(userName: String, onMenuClick: () -> Unit) {
    TopAppBar(
        title = {
            Column {
                Text(
                    "Hello, ${userName.split(" ").first()} 👋",
                    style = MaterialTheme.typography.titleLarge,
                    color = Slate900
                )
                Text(
                    "Keep learning today!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate400
                )
            }
        },
        actions = {
            // Avatar circle — initials dikhata hai
            Box(
                modifier = Modifier
                    .padding(end = 8.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Indigo100)
                    .clickable { onMenuClick() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text  = userName.take(1).uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    color = Indigo600
                )
            }
        },
        navigationIcon = {
            IconButton(onClick = onMenuClick) {
                Icon(Icons.Outlined.Menu, contentDescription = "Menu", tint = Slate900)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.White
        )
    )
}

// ── Sidebar Content ────────────────────────────────────────
@Composable
private fun SidebarContent(
    userName: String,
    onProfile: () -> Unit,
    onLogout:  () -> Unit
) {
    ModalDrawerSheet(
        drawerShape          = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp),
        drawerContainerColor = Color.White
    ) {
        // Profile header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(Indigo600, Indigo500))
                )
                .padding(24.dp)
        ) {
            Column {
                // Avatar
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text     = userName.take(1).uppercase(),
                        fontSize = 28.sp,
                        color    = Color.White
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(userName, style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text("FluentoApp Member", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.75f))
            }
        }

        Spacer(Modifier.height(8.dp))

        // Menu items
        SidebarItem(icon = Icons.Outlined.Person,       label = "My Profile",   onClick = onProfile)
        SidebarItem(icon = Icons.Outlined.EmojiEvents,  label = "Achievements",  onClick = {})
        SidebarItem(icon = Icons.Outlined.Leaderboard,  label = "Leaderboard",   onClick = {})
        SidebarItem(icon = Icons.Outlined.Settings,     label = "Settings",      onClick = {})
        SidebarItem(icon = Icons.Outlined.HelpOutline,  label = "Help & FAQ",    onClick = {})

        Spacer(Modifier.weight(1f))

        // Divider
        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Slate100)
        Spacer(Modifier.height(4.dp))

        // Logout — red color
        NavigationDrawerItem(
            icon   = { Icon(Icons.Outlined.Logout, contentDescription = null, tint = Error) },
            label  = { Text("Sign Out", color = Error, style = MaterialTheme.typography.titleLarge) },
            selected = false,
            onClick  = onLogout,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun SidebarItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    NavigationDrawerItem(
        icon     = { Icon(icon, contentDescription = null, tint = Slate700) },
        label    = { Text(label, style = MaterialTheme.typography.titleLarge, color = Slate900) },
        selected = false,
        onClick  = onClick,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
    )
}

// ── Streak Banner ──────────────────────────────────────────
@Composable
private fun DailyStreakBanner() {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(20.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🔥", fontSize = 40.sp)
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Daily Streak", style = MaterialTheme.typography.bodyMedium, color = Slate400)
                Text("Keep it going!", style = MaterialTheme.typography.titleLarge, color = Slate900)
            }
            // Streak count badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Coral100)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text("0 days", style = MaterialTheme.typography.titleLarge, color = Coral500)
            }
        }
    }
}

// ── Feature Card ───────────────────────────────────────────
@Composable
private fun FeatureCard(
    emoji:       String,
    title:       String,
    description: String,
    gradient:    List<Color>,
    xpInfo:      String,
    onClick:     () -> Unit
) {
    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape     = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(gradient))
                .padding(24.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(emoji, fontSize = 36.sp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(title, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                        Text(
                            description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    // XP info pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("⭐ $xpInfo", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                    // Arrow
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("→", fontSize = 18.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

// ── Quick Stats ────────────────────────────────────────────
@Composable
private fun QuickStatsRow() {
    Row(
        modifier              = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCard("🏆", "XP Today",    "0",   Indigo600, Modifier.weight(1f))
        StatCard("✅", "Quiz Done",   "0",   Success,   Modifier.weight(1f))
        StatCard("🎤", "Pronunciations", "0", Coral500, Modifier.weight(1f))
    }
}

@Composable
private fun StatCard(emoji: String, label: String, value: String, color: Color, modifier: Modifier) {
    Card(
        modifier  = modifier,
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(
            modifier            = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(emoji, fontSize = 24.sp)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, color = color)
            Text(label, style = MaterialTheme.typography.bodyMedium, color = Slate400)
        }
    }
}

// ── Coming Soon Card ───────────────────────────────────────
@Composable
private fun ComingSoonCard() {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(20.dp),
        colors    = CardDefaults.cardColors(containerColor = Indigo50),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier          = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("📖", fontSize = 36.sp)
            Spacer(Modifier.width(16.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Paragraph Reading", style = MaterialTheme.typography.titleLarge, color = Slate900)
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Indigo100)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("Coming Soon", style = MaterialTheme.typography.bodyMedium, color = Indigo600)
                    }
                }
                Text("Read full passages & improve fluency", style = MaterialTheme.typography.bodyMedium, color = Slate400)
            }
        }
    }
}