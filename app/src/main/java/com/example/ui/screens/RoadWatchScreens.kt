@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ComplaintCategory
import com.example.data.model.ComplaintEntity
import com.example.data.model.UserEntity
import com.example.data.model.DamageSeverity
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.RoadWatchViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * SCREEN 1: SPLASH VIEW
 * Shows loading progress and slides to onboarding
 */
@Composable
fun SplashScreenView(viewModel: RoadWatchViewModel) {
    val alphaAnim = remember { Animatable(0f) }
    var progressVal by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        alphaAnim.animateTo(1f, animationSpec = tween(1200))
        // Progress bar simulation
        while (progressVal < 1f) {
            delay(100)
            progressVal += 0.05f
        }
        viewModel.navigateTo(AppScreen.Onboarding1)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1D4ED8), Color(0xFF3730A3))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(110.dp)
                    .background(Color.White.copy(alpha = 0.15f), CircleShape)
                    .border(2.dp, Color.White, CircleShape)
                    .padding(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Construction,
                    contentDescription = "Logo icon",
                    tint = Color.White,
                    modifier = Modifier.size(54.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "ROADWATCH",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                letterSpacing = 2.sp
            )

            Text(
                text = "AI-POWERED INFRASTRUCTURE RESTORATION",
                fontSize = 11.sp,
                color = WarningYellow,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(48.dp))

            LinearProgressIndicator(
                progress = { progressVal },
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.2f),
                modifier = Modifier
                    .width(180.dp)
                    .height(6.dp)
                    .clip(CircleShape)
            )

            Text(
                text = "Initializing Municipal Sync...",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.padding(top = 12.dp)
            )
        }
        Text(
            text = "V1.0 - CITY DIGITAL ALLIANCE",
            fontSize = 9.sp,
            color = Color.White.copy(alpha = 0.5f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(24.dp)
        )
    }
}

/**
 * SCREEN 2: ONBOARDING STEPS (1 TO 3)
 */
@Composable
fun OnboardingView(viewModel: RoadWatchViewModel, step: Int) {
    val (title, body, icon, nextScreen) = when (step) {
        1 -> Quadruple(
            "Citizen Damage Auditing",
            "Help map severe road damage and city potholes. Snap pictures and pinpoint locations directly to municipal planners with automatic AI classification.",
            Icons.Default.AddAPhoto,
            AppScreen.Onboarding2
        )
        2 -> Quadruple(
            "Community Responders",
            "Empower local volunteers and civic groups to verify, accept, and repair localized surface issues, earning badges, points, and leaderboard standings.",
            Icons.Default.Groups,
            AppScreen.Onboarding3
        )
        else -> Quadruple(
            "Escalation & SLA Safety Zone",
            "Smart escalation monitors raise hazard parameters automatic if issues are unaddressed, placing warnings on authority heatmaps.",
            Icons.Default.Timer,
            AppScreen.RoleSelection
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("RoadWatch", color = OffBlack, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                TextButton(onClick = { viewModel.navigateTo(AppScreen.RoleSelection) }) {
                    Text("SKIP", color = SafetyOrange)
                }
            }

            // Body
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(130.dp)
                        .background(SlateMedium, CircleShape)
                        .border(1.dp, SlateLight, CircleShape)
                ) {
                    Icon(icon, null, tint = SafetyOrange, modifier = Modifier.size(60.dp))
                }

                Spacer(modifier = Modifier.height(36.dp))

                Text(
                    text = title,
                    color = OffBlack,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = body,
                    color = Color(0xFF64748B),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                // Dot trackers
                Row(modifier = Modifier.padding(top = 32.dp)) {
                    repeat(3) { dIdx ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .size(if (dIdx == (step - 1)) 24.dp else 8.dp, 8.dp)
                                .clip(CircleShape)
                                .background(if (dIdx == (step - 1)) SafetyOrange else SlateLight)
                        )
                    }
                }
            }

            // Navigation trigger
            Button(
                onClick = { viewModel.navigateTo(nextScreen) },
                colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (step == 3) "Get Started" else "Continue", color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, tint = Color.White)
                }
            }
        }
    }
}

data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

/**
 * SCREEN 5: ROLE SELECTION SCREEN
 * Allows instant demo switching under Reporter, Community User, or Admin Authority
 */
@Composable
fun RoleSelectionView(viewModel: RoadWatchViewModel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    "Welcome to RoadWatch",
                    color = OffBlack,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    "Select your login profile. You can switch roles easily at any point later on in the demo.",
                    color = Color(0xFF64748B),
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // REPORTER
                RoleCard(
                    title = "Citizen Reporter",
                    desc = "Document potholes, log issues, track repairs progress, and rate finished patches.",
                    icon = Icons.Default.Person,
                    color = SafetyOrange,
                    onClick = { viewModel.loginAsRole("REPORTER") }
                )

                // VOLUNTEER
                RoleCard(
                    title = "Community Volunteer Responder",
                    desc = "Scan local issues, verify authenticity, paint patches, and qualify for safety badges.",
                    icon = Icons.Default.Engineering,
                    color = WarningYellow,
                    onClick = { viewModel.loginAsRole("VOLUNTEER") }
                )

                // AUTHORITY
                RoleCard(
                    title = "Authority Official / Admin",
                    desc = "Monitor global heatmaps, dispatch repair assets, assess analytical graphs, manage SLA escalation alarms.",
                    icon = Icons.Default.Shield,
                    color = HazardRed,
                    onClick = { viewModel.loginAsRole("ADMIN") }
                )
            }

            Text(
                "MUNICIPAL INFRASTRUCTURE CONNECT SYSTEM",
                color = Color(0xFF94A3B8),
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun RoleCard(
    title: String,
    desc: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = SlateMedium),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, SlateLight),
        modifier = Modifier.fillMaxWidth().testTag("role_card_${title.take(5)}")
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .background(color.copy(alpha = 0.15f), CircleShape)
                    .border(1.dp, color, CircleShape)
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(title, color = OffBlack, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(desc, color = Color(0xFF64748B), fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

/**
 * MAIN SCREEN: CENTRAL DASHBOARD VIEWPORT
 * Implements Top Navbar, Dual collapsible panels, Multi-Tab screen selections and bottom navigation.
 */
@Composable
fun MainDashboardView(viewModel: RoadWatchViewModel) {
    val user by viewModel.currentUser.collectAsState()
    val currentScreen by viewModel.currentScreen.collectAsState()

    var activeTab by remember { mutableStateOf(0) } // 0: Explore/Map, 1: Portal/Tasks, 2: Analytics/Leaderboard, 3: Account/Notification

    val roleName = user?.role ?: "REPORTER"

    if (user?.accountStatus == "SUSPENDED") {
        Box(modifier = Modifier.fillMaxSize().background(SlateDark), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                Icon(Icons.Default.Block, null, tint = HazardRed, modifier = Modifier.size(72.dp))
                Text("Account Suspended 🚫", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
                Text(
                    "This account has been flagged by administrator audits due to malicious or spam reports.",
                    color = Color.LightGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )
                Button(
                    onClick = { viewModel.processLogout() },
                    colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange),
                    modifier = Modifier.padding(top = 24.dp)
                ) {
                    Text("Exit System", color = OffBlack)
                }
            }
        }
        return
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Construction, null, tint = OrangeAccent, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("RoadWatch", color = OffBlack, fontWeight = FontWeight.Black)
                        }
                    },
                    actions = {
                        // Quick switch accounts profile action dropdown header
                        Text(
                            text = when (roleName) {
                                "REPORTER" -> "Citizen Mode 👤"
                                "VOLUNTEER" -> "Volunteer Mode 👷"
                                else -> "Admin Board 🏛️"
                            },
                            color = SafetyOrange,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .border(1.dp, SafetyOrange, RoundedCornerShape(6.dp))
                                .clickable {
                                    // Switch profiles instantly
                                    viewModel.navigateTo(AppScreen.RoleSelection)
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = SlateDark,
                        titleContentColor = OffBlack
                    )
                )

                // Sub-header showing currently logged-in account
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SlateMedium)
                        .border(BorderStroke(1.dp, SlateLight))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(SafetyOrange, CircleShape)
                                .border(1.dp, SafetyOrange, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(user?.fullName?.firstOrNull()?.toString()?.uppercase() ?: "R", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(user?.fullName ?: "Anonymous", color = OffBlack, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, "Score", tint = WarningYellow, modifier = Modifier.size(12.dp))
                                Text(" ${user?.points ?: 0} PTS", color = WarningYellow, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                if (user?.badges?.isNotEmpty() == true) {
                                    Text(" | 🏅 ${user?.badges?.split(",")?.firstOrNull()?.trim()}", color = Color(0xFF64748B), fontSize = 10.sp)
                                }
                            }
                        }
                    }

                    // Logout trigger
                    IconButton(onClick = { viewModel.processLogout() }, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.ExitToApp, "Log Out", tint = Color(0xFF64748B), modifier = Modifier.size(18.dp))
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = SlateMedium,
                tonalElevation = 1.dp,
                modifier = Modifier.border(BorderStroke(1.dp, SlateLight))
            ) {
                NavigationBarItem(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    icon = { Icon(Icons.Default.Map, "Explorer Map") },
                    label = { Text("Map View") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = OrangeAccent,
                        selectedTextColor = OrangeAccent,
                        unselectedIconColor = Color(0xFF94A3B8),
                        unselectedTextColor = Color(0xFF94A3B8)
                    )
                )
                NavigationBarItem(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    icon = {
                        Icon(
                            imageVector = when (roleName) {
                                "REPORTER" -> Icons.Default.RateReview
                                "VOLUNTEER" -> Icons.Default.Engineering
                                else -> Icons.Default.PlaylistAddCheck
                            },
                            contentDescription = "Dynamic Center Panel"
                        )
                    },
                    label = {
                        Text(
                            text = when (roleName) {
                                "REPORTER" -> "My Reports"
                                "VOLUNTEER" -> "Repair Tasks"
                                else -> "Control Log"
                            }
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = OrangeAccent,
                        selectedTextColor = OrangeAccent,
                        unselectedIconColor = Color(0xFF94A3B8),
                        unselectedTextColor = Color(0xFF94A3B8)
                    )
                )
                NavigationBarItem(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    icon = {
                        Icon(
                            imageVector = when (roleName) {
                                "REPORTER" -> Icons.Default.Leaderboard
                                "VOLUNTEER" -> Icons.Default.Leaderboard
                                else -> Icons.Default.Analytics
                            },
                            contentDescription = "Progress statistics / ranks"
                        )
                    },
                    label = {
                        Text(
                            text = when (roleName) {
                                "ADMIN" -> "Analytics"
                                else -> "Leaderboard"
                            }
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = OrangeAccent,
                        selectedTextColor = OrangeAccent,
                        unselectedIconColor = Color(0xFF94A3B8),
                        unselectedTextColor = Color(0xFF94A3B8)
                    )
                )
                NavigationBarItem(
                    selected = activeTab == 3,
                    onClick = { activeTab = 3 },
                    icon = { Icon(Icons.Default.Notifications, "In-App Warnings Panel") },
                    label = { Text("Alerts") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = OrangeAccent,
                        selectedTextColor = OrangeAccent,
                        unselectedIconColor = Color(0xFF94A3B8),
                        unselectedTextColor = Color(0xFF94A3B8)
                    )
                )
            }
        },
        containerColor = SlateDark
    ) { paddingValues ->
        // Main Screen content switching logic
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (activeTab) {
                0 -> ExploreMapSection(viewModel)
                1 -> {
                    when (roleName) {
                        "REPORTER" -> ReporterMyReportsSection(viewModel)
                        "VOLUNTEER" -> VolunteerRepairSection(viewModel)
                        else -> AdminControlLogSection(viewModel)
                    }
                }
                2 -> {
                    when (roleName) {
                        "ADMIN" -> AdminAnalyticsSection(viewModel)
                        else -> LeaderboardSection(viewModel)
                    }
                }
                3 -> AlertsNotificationsSection(viewModel)
            }
        }
    }
}

/**
 * TAB 0: URBAN EXPLORATION MAP & REPORTS LIST SECTION
 */
@Composable
fun ExploreMapSection(viewModel: RoadWatchViewModel) {
    val items by viewModel.complaints.collectAsState()
    val selected by viewModel.selectedComplaintDetails.collectAsState()
    val scope = rememberCoroutineScope()

    var showDetailsSheet by remember { mutableStateOf(false) }

    LaunchedEffect(selected) {
        if (selected != null) {
            showDetailsSheet = true
        } else {
            showDetailsSheet = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Category Filter chips lists
                FilterChip(
                    selected = viewModel.selectedCategoryFilter.collectAsState().value == null,
                    onClick = { viewModel.setCategoryFilter(null) },
                    label = { Text(" All Categories ") },
                    colors = FilterChipDefaults.filterChipColors(selectedLabelColor = Color.White, labelColor = OffBlack)
                )
                ComplaintCategory.values().forEach { cat ->
                    FilterChip(
                        selected = viewModel.selectedCategoryFilter.collectAsState().value == cat.name,
                        onClick = { viewModel.setCategoryFilter(cat.name) },
                        label = { Text(cat.displayName) },
                        colors = FilterChipDefaults.filterChipColors(selectedLabelColor = Color.White, labelColor = OffBlack)
                    )
                }
            }

            // Interactive Canvas map
            val filteredList = items.filter { item ->
                val matchCat = viewModel.selectedCategoryFilter.collectAsState().value?.let { it == item.category } ?: true
                val matchSev = viewModel.selectedSeverityFilter.collectAsState().value?.let { it == item.severity } ?: true
                matchCat && matchSev
            }

            InteractiveVectorMap(
                complaints = filteredList,
                selected = selected,
                onSelect = { viewModel.selectComplaint(it) },
                modifier = Modifier
                    .weight(1.5f)
                    .fillMaxWidth()
                    .padding(8.dp)
            )
        }

        // Action float button for fast Citizens Report submitting (Only for reporters)
        val user by viewModel.currentUser.collectAsState()
        if (user?.role == "REPORTER") {
            FloatingActionButton(
                onClick = { viewModel.navigateTo(AppScreen.FormReport) },
                containerColor = SafetyOrange,
                contentColor = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .testTag("fab_file_complaint")
            ) {
                Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AddPhotoAlternate, "Snap Road Damage Icon")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Report Damage", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Detail Bottom Drawer Sheet
        if (showDetailsSheet && selected != null) {
            val item = selected!!
            AlertDialog(
                onDismissRequest = { viewModel.selectComplaint(null) },
                title = { Text(item.title, color = OffBlack) },
                text = {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .fillMaxWidth()
                    ) {
                        CategoryBadge(item.category)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(item.description, color = OffBlack, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, "Address", tint = OrangeAccent, modifier = Modifier.size(16.dp))
                            Text(" ${item.address}", color = Color(0xFF64748B), fontSize = 11.sp)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // SLA details
                        SLAEscalationTimer(createdAtMillis = item.createdAt, escalationLevel = item.escalationLevel)

                        Spacer(modifier = Modifier.height(12.dp))

                        Text("INTELLIGENT DIAGNOSTICS RESULTS:", color = OrangeAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SlateLight),
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("AI Predicted Severity: ${item.aiSeverity} (${String.format("%.1f", item.aiConfidence)}% confidence)", color = OffBlack, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("Accident Threat Index: ${item.accidentRiskScore}% (Risk zone classification)", color = OffBlack, fontSize = 11.sp)
                            }
                        }

                        // Display before and after images if completed
                        if (item.status == "COMPLETED") {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("REPAIR IMAGE VERIFICATION DETAILS:", color = SuccessGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("BEFORE REPORT:", color = Color(0xFF64748B), fontSize = 9.sp)
                                    ImageMockPlaceholder(item.beforeImageUrl, "Original defect")
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("AFTER VOLUNTEER WORK:", color = Color(0xFF64748B), fontSize = 9.sp)
                                    ImageMockPlaceholder(item.afterImageUrl ?: "", "Restored street")
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        // Rating input for Reporter if completed but not rated
                        val u = user
                        if (u?.id == item.reporterId && item.status == "COMPLETED" && item.rating == 0) {
                            Button(
                                onClick = {
                                    viewModel.selectComplaint(item)
                                    // Navigate to rating dialogue / section (handled below)
                                    // We can open a slider here directly
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange),
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Text("Rate Repair Works", color = Color.White)
                            }
                        }

                        TextButton(onClick = { viewModel.selectComplaint(null) }) {
                            Text("Close", color = OrangeAccent)
                        }
                    }
                },
                containerColor = SlateMedium
            )
        }
    }
}

@Composable
fun ImageMockPlaceholder(url: String, contentDesc: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(SlateMedium),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Default.Image, null, tint = SlateLight, modifier = Modifier.size(36.dp))
        Text(
            text = contentDesc,
            color = Color.White,
            fontSize = 11.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .background(Color.Black.copy(alpha = 0.6f))
                .fillMaxWidth()
                .padding(4.dp),
            textAlign = TextAlign.Center
        )
    }
}

/**
 * SCREEN 10-20: CITIZEN / REPORTER MODULE
 * Submits a report form + handles Simulated CAMERA & MAP PIN pick captures.
 */
@Composable
fun ReporterMyReportsSection(viewModel: RoadWatchViewModel) {
    val reports by viewModel.complaints.collectAsState()
    val user by viewModel.currentUser.collectAsState()

    val myItems = reports.filter { it.reporterId == user?.id }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Your Reported Road Issues", color = OffBlack, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text("Manage complaints, review ongoing repair schedules and certify final repairs.", color = Color(0xFF64748B), fontSize = 12.sp, modifier = Modifier.padding(bottom = 16.dp))

        if (myItems.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.CheckCircle, "No issues", tint = SuccessGreen, modifier = Modifier.size(48.dp))
                    Text("Zero Local Hazards Active!", color = OffBlack, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                    Text("Excellent work. Tap report buttons to catalog issues around your neighborhood.", color = Color(0xFF64748B), fontSize = 12.sp, textAlign = TextAlign.Center)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(myItems) { item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateMedium),
                        border = BorderStroke(1.dp, SlateLight),
                        modifier = Modifier.fillMaxWidth().clickable { viewModel.selectComplaint(item) }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(item.title, color = OffBlack, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                                StatusBadge(item.status)
                            }
                            Text("📍 ${item.address}", color = Color(0xFF64748B), fontSize = 11.sp, modifier = Modifier.padding(vertical = 4.dp))
                            Text(item.description, color = Color(0xFF64748B), fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Row {
                                    CategoryBadge(item.category)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    SeverityBadge(item.severity)
                                }

                                if (item.status == "COMPLETED" && item.rating == 0) {
                                    var openRatingDialog by remember { mutableStateOf(false) }
                                    Button(
                                        onClick = { openRatingDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange),
                                        modifier = Modifier.height(28.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp)
                                    ) {
                                        Text("Rate restoration", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    }

                                    if (openRatingDialog) {
                                        AlertDialog(
                                            onDismissRequest = { openRatingDialog = false },
                                            title = { Text("Rate Quality of Repair Work", color = OffBlack) },
                                            text = {
                                                Column {
                                                    Text("The city community appreciates your feedback. Grade the repair out of 5:", color = Color(0xFF64748B), fontSize = 12.sp)
                                                    Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                                                        repeat(5) { rIdx ->
                                                            Icon(
                                                                imageVector = if (rIdx < viewModel.feedbackRating.collectAsState().value) Icons.Default.Star else Icons.Default.StarBorder,
                                                                contentDescription = "Star",
                                                                tint = WarningYellow,
                                                                modifier = Modifier
                                                                    .size(36.dp)
                                                                    .clickable { viewModel.feedbackRating.value = rIdx + 1 }
                                                            )
                                                        }
                                                    }
                                                    OutlinedTextField(
                                                        value = viewModel.feedbackComment.collectAsState().value,
                                                        onValueChange = { viewModel.feedbackComment.value = it },
                                                        label = { Text("Quality comments / feedback", color = Color(0xFF64748B)) },
                                                        colors = OutlinedTextFieldDefaults.colors(
                                                            focusedBorderColor = SafetyOrange,
                                                            focusedLabelColor = SafetyOrange,
                                                            unfocusedBorderColor = SlateLight,
                                                            unfocusedLabelColor = Color(0xFF64748B)
                                                        )
                                                    )
                                                }
                                            },
                                            confirmButton = {
                                                Button(
                                                    onClick = {
                                                        viewModel.submitFeedback(item.id)
                                                        openRatingDialog = false
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange)
                                                ) {
                                                    Text("Submit Feedback & Claim Points", color = Color.White)
                                                }
                                            },
                                            dismissButton = {
                                                TextButton(onClick = { openRatingDialog = false }) { Text("Cancel") }
                                            },
                                            containerColor = SlateMedium
                                        )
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

/**
 * FORM TO CREATE REPORT
 * Full functional elements: picking categories, running AI analysis, duplicate checks, map pickups
 */
@Composable
fun ReporterReportFormView(viewModel: RoadWatchViewModel) {
    val title by viewModel.reportTitle.collectAsState()
    val desc by viewModel.reportDesc.collectAsState()
    val category by viewModel.reportCategory.collectAsState()
    val severity by viewModel.reportSeverity.collectAsState()
    val emergency by viewModel.reportEmergency.collectAsState()
    val address by viewModel.reportAddress.collectAsState()
    val beforeImage by viewModel.reportBeforeImageUrl.collectAsState()

    val camOpen by viewModel.isCameraMockOpen.collectAsState()
    val mapOpen by viewModel.isMapPickerOpen.collectAsState()
    val aiRunning by viewModel.isAiRunning.collectAsState()
    val duplicateWarning by viewModel.duplicateWarning.collectAsState()
    val showSuccess by viewModel.showSubmitSuccessDialog.collectAsState()

    if (camOpen) {
        CameraCaptureSimulation(
            onCapture = { captured -> viewModel.captureMockPhoto(captured) },
            onCancel = { viewModel.cancelMockCamera() }
        )
        return
    }

    if (mapOpen) {
        MapPickerSimulation(
            onConfirm = { la, ln, addr -> viewModel.confirmMapCoordinates(la, ln, addr) },
            onCancel = { viewModel.closeMapPicker() }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Report Street Damage", color = OffBlack, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.MainDashboard) }) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back", tint = OffBlack)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SlateDark,
                    titleContentColor = OffBlack
                )
            )
        },
        containerColor = SlateDark
    ) { paddingVals ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingVals)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(colors = CardDefaults.cardColors(containerColor = SlateMedium)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("📷 Visual Capture Verification", color = OffBlack, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Add a precise snapshot of the damaged asphalt. Real-time AI will immediately grade severity criteria.", color = Color(0xFF64748B), fontSize = 11.sp)

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SlateLight)
                                    .border(1.dp, SafetyOrange, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.PhotoCamera, null, tint = OrangeAccent, modifier = Modifier.size(32.dp))
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column {
                                Button(
                                    onClick = { viewModel.openMockCamera() },
                                    colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Open Camera Lens", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                Text("Captured preview mockup successfully.", color = SuccessGreen, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                    }
                }

                // Title and description
                OutlinedTextField(
                    value = title,
                    onValueChange = { viewModel.reportTitle.value = it },
                    label = { Text("Damage Case Title (e.g. Broken pavement)", color = Color(0xFF64748B)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SafetyOrange,
                        focusedLabelColor = SafetyOrange,
                        unfocusedBorderColor = SlateLight,
                        unfocusedLabelColor = Color(0xFF64748B)
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("form_title_input")
                )

                OutlinedTextField(
                    value = desc,
                    onValueChange = { viewModel.reportDesc.value = it },
                    label = { Text("Details & Pedestrian Threat Description", color = Color(0xFF64748B)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SafetyOrange,
                        focusedLabelColor = SafetyOrange,
                        unfocusedBorderColor = SlateLight,
                        unfocusedLabelColor = Color(0xFF64748B)
                    ),
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("form_desc_input")
                )

                // Category select
                Text("Select Category:", color = OffBlack, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ComplaintCategory.values().forEach { cat ->
                        FilterChip(
                            selected = category == cat.name,
                            onClick = { viewModel.reportCategory.value = cat.name },
                            label = { Text(cat.displayName) },
                            colors = FilterChipDefaults.filterChipColors(selectedLabelColor = Color.White, labelColor = OffBlack)
                        )
                    }
                }

                // Severity selector
                Text("Select Initial Severity Benchmark:", color = OffBlack, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DamageSeverity.values().forEach { sev ->
                        val isSel = severity == sev.name
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) SafetyOrange else SlateMedium)
                                .border(1.dp, if (isSel) SafetyOrange else SlateLight, RoundedCornerShape(8.dp))
                                .clickable { viewModel.reportSeverity.value = sev.name }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(sev.displayName, color = if (isSel) Color.White else OffBlack, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                // Location selector
                Card(colors = CardDefaults.cardColors(containerColor = SlateMedium)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PinDrop, "Pin location", tint = OrangeAccent)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("📍 GIS Pinpoint Coordinates", color = OffBlack, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Text("Address lookup: $address", color = Color(0xFF64748B), fontSize = 12.sp, modifier = Modifier.padding(vertical = 6.dp))

                        Button(
                            onClick = { viewModel.openMapPicker() },
                            colors = ButtonDefaults.buttonColors(containerColor = SlateLight),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Pin Location on Blueprint Map", color = OffBlack)
                        }
                    }
                }

                // Submit Action trigger
                Button(
                    onClick = { viewModel.fileReport() },
                    colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text("Analyze & Submit Safety Report", color = Color.White, fontWeight = FontWeight.Black)
                }
            }

            // AI loading scanner popup
            if (aiRunning) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Card(colors = CardDefaults.cardColors(containerColor = SlateMedium)) {
                        Column(
                            modifier = Modifier.padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = SafetyOrange)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("AI Diagnostics Assessing Damage...", color = OffBlack, fontWeight = FontWeight.Bold)
                            Text("Scanning pixel density, computing duplicate collision radiuses...", color = Color(0xFF64748B), fontSize = 11.sp, textAlign = TextAlign.Center)
                        }
                    }
                }
            }

            // Duplicate complaint alert dialogue
            if (duplicateWarning != null) {
                AlertDialog(
                    onDismissRequest = { viewModel.cancelDuplicateWarning() },
                    title = { Text("⚠️ Nearby Duplicate Detected", color = OffBlack) },
                    text = {
                        Column {
                            Text("AI duplicate check found an existing similar unresolved report nearby (within 100 meters distance):", color = Color(0xFF64748B), fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Card(colors = CardDefaults.cardColors(containerColor = SlateLight)) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(duplicateWarning!!.title, color = OffBlack, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("📍 ${duplicateWarning!!.address}", color = Color(0xFF64748B), fontSize = 11.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Would you like to support the existing report to help speed up priorities, or force a brand-new submission?", color = Color(0xFF64748B), fontSize = 12.sp)
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.cancelDuplicateWarning()
                                viewModel.navigateTo(AppScreen.MainDashboard)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                        ) {
                            Text("Upvote & Support Existing", color = Color.White)
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { viewModel.fileReport(force = true) } // Force bypass duplicates
                        ) {
                            Text("Force Submit New", color = HazardRed)
                        }
                    },
                    containerColor = SlateMedium
                )
            }

            // Submission Success Dialog
            if (showSuccess) {
                AlertDialog(
                    onDismissRequest = { viewModel.closeSubmitSuccessDialog() },
                    title = { Text("🎉 Report Filed Successfully", color = OffBlack) },
                    text = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.HourglassBottom, "Check", tint = WarningYellow, modifier = Modifier.size(54.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Municipal tracking ID registered. AI has assigned critical diagnostic tags.", color = Color(0xFF64748B), fontSize = 12.sp, textAlign = TextAlign.Center)
                            Text("Claim +10 Points upon moderator verify confirmation!", color = OrangeAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = { viewModel.closeSubmitSuccessDialog() },
                            colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange)
                        ) {
                            Text("Return to Feed", color = Color.White)
                        }
                    },
                    containerColor = SlateMedium
                )
            }
        }
    }
}

/**
 * SCREEN 29-42: VOLUNTEER MODULE / COMMUNITY DASHBOARD SCREEN
 */
@Composable
fun VolunteerRepairSection(viewModel: RoadWatchViewModel) {
    val reports by viewModel.complaints.collectAsState()
    val user by viewModel.currentUser.collectAsState()

    var jobTab by remember { mutableStateOf(0) } // 0: Available Jobs, 1: Accepted / My Works

    // Filter available vs accepted
    val availableJobs = reports.filter { it.status == "PENDING" || it.status == "VERIFIED" }
    val myActiveJobs = reports.filter { it.assignedToId == user?.id && it.status != "COMPLETED" }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        TabRow(
            selectedTabIndex = jobTab,
            containerColor = SlateDark,
            contentColor = SafetyOrange
        ) {
            Tab(selected = jobTab == 0, onClick = { jobTab = 0 }) {
                Text("Available Tasks (${availableJobs.size})", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold, color = if (jobTab == 0) SafetyOrange else Color(0xFF64748B))
            }
            Tab(selected = jobTab == 1, onClick = { jobTab = 1 }) {
                Text("Accepted Tasks (${myActiveJobs.size})", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold, color = if (jobTab == 1) SafetyOrange else Color(0xFF64748B))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (jobTab == 0) {
            // AVAILABLE REPORTS DETAILED LIST
            if (availableJobs.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text("No reports pending verifications.", color = Color(0xFF64748B))
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(availableJobs) { item ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SlateMedium),
                            border = BorderStroke(1.dp, SlateLight),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(item.title, color = OffBlack, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                                    SeverityBadge(item.severity)
                                }
                                Text("📍 ${item.address}", color = Color(0xFF64748B), fontSize = 11.sp, modifier = Modifier.padding(vertical = 4.dp))
                                Text(item.description, color = Color(0xFF64748B), fontSize = 12.sp)

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    // Verify modal action buttons
                                    Row {
                                        var openVerifyDialog by remember { mutableStateOf(false) }
                                        Button(
                                            onClick = { openVerifyDialog = true },
                                            colors = ButtonDefaults.buttonColors(containerColor = WarningYellow),
                                            modifier = Modifier.height(30.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp)
                                        ) {
                                            Text("Verify Case", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                        }

                                        if (openVerifyDialog) {
                                            AlertDialog(
                                                onDismissRequest = { openVerifyDialog = false },
                                                title = { Text("Submit Verification Audit", color = OffBlack) },
                                                text = {
                                                    Column {
                                                        Text("Is this reported hazard genuine? Update status with comments:", color = Color(0xFF64748B), fontSize = 12.sp)
                                                        OutlinedTextField(
                                                            value = viewModel.verifyComments.collectAsState().value,
                                                            onValueChange = { viewModel.verifyComments.value = it },
                                                            label = { Text("Verifier notes / observations", color = Color(0xFF64748B)) },
                                                            colors = OutlinedTextFieldDefaults.colors(
                                                                focusedBorderColor = SafetyOrange,
                                                                focusedLabelColor = SafetyOrange,
                                                                unfocusedBorderColor = SlateLight,
                                                                unfocusedLabelColor = Color(0xFF64748B)
                                                            ),
                                                            modifier = Modifier.padding(top = 8.dp)
                                                        )
                                                    }
                                                },
                                                confirmButton = {
                                                    Row {
                                                        Button(
                                                            onClick = {
                                                                viewModel.performVerification(item.id, isGenuine = false)
                                                                openVerifyDialog = false
                                                            },
                                                            colors = ButtonDefaults.buttonColors(containerColor = HazardRed)
                                                        ) {
                                                            Text("Spam (Fake)", color = Color.White)
                                                        }
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Button(
                                                            onClick = {
                                                                viewModel.performVerification(item.id, isGenuine = true)
                                                                openVerifyDialog = false
                                                            },
                                                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                                                        ) {
                                                            Text("Genuine (Verify)", color = Color.White)
                                                        }
                                                    }
                                                },
                                                containerColor = SlateMedium
                                            )
                                        }
                                    }

                                    // Accept task action
                                    if (item.status == "VERIFIED") {
                                        Button(
                                            onClick = { viewModel.acceptRepairTask(item.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange),
                                            modifier = Modifier.height(30.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp)
                                        ) {
                                            Text("Accept Repair", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // MY LABOUR ACTIVE BOARD LIST
            if (myActiveJobs.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text("All tasks fully repaved! Scan tasks board above.", color = Color(0xFF64748B))
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(myActiveJobs) { item ->
                        var isPatching by remember { mutableStateOf(false) }
                        var patchNotes by remember { mutableStateOf("") }
                        var showVerifyResults by remember { mutableStateOf(false) }

                        val aiScanResult by viewModel.aiVerifyResult.collectAsState()

                        Card(
                            colors = CardDefaults.cardColors(containerColor = SlateMedium),
                            border = BorderStroke(1.dp, SlateLight),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(item.title, color = OffBlack, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("📍 address: ${item.address}", color = Color(0xFF64748B), fontSize = 11.sp, modifier = Modifier.padding(vertical = 4.dp))
                                Text("Case status: ${item.status}", color = OrangeAccent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)

                                Spacer(modifier = Modifier.height(12.dp))

                                if (!isPatching) {
                                    Button(
                                        onClick = { isPatching = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Construction, null, tint = Color.White)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Update Work Progress / Complete", color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = patchNotes,
                                            onValueChange = { patchNotes = it },
                                            label = { Text("Progress logs (e.g. tar applied, leveling)", color = Color(0xFF64748B)) },
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = SafetyOrange,
                                                focusedLabelColor = SafetyOrange,
                                                unfocusedBorderColor = SlateLight,
                                                unfocusedLabelColor = Color(0xFF64748B)
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                            Button(
                                                onClick = { isPatching = false },
                                                colors = ButtonDefaults.buttonColors(containerColor = SlateLight)
                                            ) {
                                                Text("Cancel", color = OffBlack)
                                            }

                                            Button(
                                                onClick = {
                                                    // Complete & run AI checkers
                                                    viewModel.completeActiveRepair(
                                                        complaintId = item.id,
                                                        finalPatchImage = "https://images.unsplash.com/photo-completed-restored-road",
                                                        force = false
                                                    )
                                                    showVerifyResults = true
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                                            ) {
                                                Text("Verify repave & Complete", color = Color.White, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }

                                if (showVerifyResults && aiScanResult != null) {
                                    AlertDialog(
                                        onDismissRequest = {
                                            viewModel.clearVerifyResult()
                                            showVerifyResults = false
                                        },
                                        title = { Text("AI Repair Visual Check", color = OffBlack) },
                                        text = {
                                            Column {
                                                Text("Scanning before-and-after parameters...", color = Color(0xFF64748B), fontSize = 12.sp)
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text("AI Certification Match: ${aiScanResult!!.status}", color = if (aiScanResult!!.success) SuccessGreen else HazardRed, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                                Text("Score: ${String.format("%.1f", aiScanResult!!.confidence)}% Confidence Match", color = OffBlack, fontSize = 13.sp)
                                                if (!aiScanResult!!.success) {
                                                    Text("\nWarning: Repair texture similarity looks insufficient. Re-upload or adjustments requested.", color = HazardRed, fontSize = 11.sp)
                                                }
                                            }
                                        },
                                        confirmButton = {
                                            Button(
                                                onClick = {
                                                    viewModel.clearVerifyResult()
                                                    showVerifyResults = false
                                                    isPatching = false
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange)
                                            ) {
                                                Text("Accept", color = Color.White)
                                            }
                                        },
                                        containerColor = SlateMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * SCREEN 43-50: AUTHORITY / ADMIN MODULE SCREENS
 */
@Composable
fun AdminControlLogSection(viewModel: RoadWatchViewModel) {
    val reports by viewModel.complaints.collectAsState()
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text("Admin Central Control Log", color = OffBlack, fontWeight = FontWeight.Black, fontSize = 20.sp)
            Button(
                onClick = { viewModel.triggerOverdueEscalationsCheck() },
                colors = ButtonDefaults.buttonColors(containerColor = HazardRed),
                modifier = Modifier.height(30.dp),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Refresh, null, modifier = Modifier.size(14.dp), tint = Color.White)
                    Text(" Run Escalate Check ", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(reports) { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateMedium),
                    border = BorderStroke(1.dp, SlateLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(item.title, color = OffBlack, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                            if (item.escalationLevel > 0) {
                                Surface(color = HazardRed.copy(alpha = 0.2f), shape = RoundedCornerShape(4.dp), border = BorderStroke(1.dp, HazardRed)) {
                                    Text(" ESCALATED LEVEL ${item.escalationLevel} ", color = HazardRed, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(4.dp))
                                }
                            }
                        }
                        Text("📍 address: ${item.address}", color = Color(0xFF64748B), fontSize = 11.sp)
                        Text("Reporter ID: ${item.reporterId}", color = Color(0xFF64748B), fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Row {
                                StatusBadge(item.status)
                                Spacer(modifier = Modifier.width(6.dp))
                                SeverityBadge(item.severity)
                            }

                            // Dispatch overrides (Admins can override status/assign to volunteers directly)
                            var openAuditDialog by remember { mutableStateOf(false) }
                            Button(
                                onClick = { openAuditDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = SlateLight),
                                modifier = Modifier.height(28.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Text("Audit Account / Edit", fontSize = 10.sp, color = OffBlack)
                            }

                            if (openAuditDialog) {
                                AlertDialog(
                                    onDismissRequest = { openAuditDialog = false },
                                    title = { Text("Audit and Account Actions", color = OffBlack) },
                                    text = {
                                        Column {
                                            Text("Flag reported author of this post as suspect/malicious, or force manual repairs assignment override.", color = Color(0xFF64748B), fontSize = 12.sp)
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Button(
                                                onClick = {
                                                    viewModel.changeUserAuditStatus(item.reporterId, shouldSuspend = true)
                                                    openAuditDialog = false
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = HazardRed),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Icon(Icons.Default.Block, null, tint = Color.White)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("SUSPEND Reporter Account", color = Color.White)
                                            }
                                        }
                                    },
                                    confirmButton = {
                                        TextButton(onClick = { openAuditDialog = false }) { Text("Dismiss") }
                                    },
                                    containerColor = SlateMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * ADMIN TAB 2: METALLIC INFRASTRUCTURE ANALYTICS VISUALIZER
 */
@Composable
fun AdminAnalyticsSection(viewModel: RoadWatchViewModel) {
    val complaints by viewModel.complaints.collectAsState()

    val total = complaints.size
    val pending = complaints.count { it.status == "PENDING" }
    val underRepair = complaints.count { it.status == "UNDER_REPAIR" || it.status == "ASSIGNED" }
    val solved = complaints.count { it.status == "COMPLETED" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Infrastructure Compliance Ratios", color = OffBlack, fontWeight = FontWeight.Bold, fontSize = 20.sp)

        // Metrics grid
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            AnalyticsCard(title = "Submitted", count = pending.toString(), color = OrangeAccent, modifier = Modifier.weight(1f))
            AnalyticsCard(title = "In Progress", count = underRepair.toString(), color = SafetyOrange, modifier = Modifier.weight(1f))
            AnalyticsCard(title = "Restored", count = solved.toString(), color = SuccessGreen, modifier = Modifier.weight(1f))
        }

        // Custom Visual Barchart representing categories distribution
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateMedium),
            border = BorderStroke(1.dp, SlateLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Repairs Distribution by Road Category", color = OffBlack, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(16.dp))

                ComplaintCategory.values().forEach { cat ->
                    val cnt = complaints.count { it.category == cat.name }
                    val percent = if (total > 0) cnt.toFloat() / total.toFloat() else 0f

                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(cat.displayName, color = Color(0xFF64748B), fontSize = 11.sp)
                            Text("$cnt cases", color = OffBlack, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(SlateLight)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(fraction = percent.coerceIn(0.01f, 1.0f))
                                    .clip(CircleShape)
                                    .background(SafetyOrange)
                            )
                        }
                    }
                }
            }
        }

        // Simulating PDF exportation tool logs
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateMedium),
            border = BorderStroke(1.dp, SlateLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("📋 Municipal Report Exporter", color = OffBlack, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("Export the current cases list directory into highly professional PDF/Excel sheets spreadsheets directly.", color = Color(0xFF64748B), fontSize = 11.sp)

                var showsToast by remember { mutableStateOf(false) }

                Button(
                    onClick = { showsToast = true },
                    colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange),
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                ) {
                    Icon(Icons.Default.Download, null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Export Spreadsheets (.xlsx)", color = Color.White, fontWeight = FontWeight.Bold)
                }

                if (showsToast) {
                    Text(
                        "File downloaded successfully to storage: 'Municipal_Road_Audit_${System.currentTimeMillis()}.xlsx'",
                        color = SuccessGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AnalyticsCard(title: String, count: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateMedium),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, color = Color(0xFF64748B), fontSize = 11.sp)
            Text(count, color = color, fontSize = 28.sp, fontWeight = FontWeight.Black)
        }
    }
}

/**
 * TAB 2: GENERAL LEADERBOARDS (Citizens / Volunteers)
 */
@Composable
fun LeaderboardSection(viewModel: RoadWatchViewModel) {
    val board by viewModel.leaderboard.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Unified Municipal Contribution Board", color = OffBlack, fontWeight = FontWeight.Black, fontSize = 20.sp)
        Text("Weekly, Monthly, and All-Time ranks of local community champions & citizens.", color = Color(0xFF64748B), fontSize = 12.sp, modifier = Modifier.padding(bottom = 16.dp))

        if (board.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = SafetyOrange)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(board.toList().sortedByDescending { it.points }) { user ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateMedium),
                        border = BorderStroke(1.dp, SlateLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(SafetyOrange.copy(alpha = 0.15f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(user.fullName.take(1).uppercase(), color = SafetyOrange, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(user.fullName, color = OffBlack, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                if (user.badges.isNotEmpty()) {
                                    Text("🎖️ Badges: ${user.badges}", color = Color(0xFF64748B), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text("${user.points} PTS", color = OrangeAccent, fontWeight = FontWeight.Black, fontSize = 14.sp)
                                Surface(color = SlateLight, shape = RoundedCornerShape(4.dp)) {
                                    Text(" ${user.role} ", color = OffBlack, fontSize = 9.sp, modifier = Modifier.padding(2.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * TAB 3: SYSTEM NOTIFICATIONS & ALERTS WARNINGS LOG
 */
@Composable
fun AlertsNotificationsSection(viewModel: RoadWatchViewModel) {
    val items by viewModel.notifications.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text("In-App Incident Alerts", color = OffBlack, fontWeight = FontWeight.Black, fontSize = 20.sp)
            TextButton(onClick = { viewModel.clearAllNotifications() }) {
                Text("Mark All Read", color = SafetyOrange)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (items.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("No warning alerts pending. Have a nice drive!", color = Color(0xFF64748B))
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(items) { alarm ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (alarm.isRead) SlateMedium.copy(alpha = 0.6f) else SlateMedium),
                        border = BorderStroke(1.dp, if (alarm.isRead) SlateLight else SafetyOrange.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = if (alarm.title.contains("Badge") || alarm.title.contains("Successfully")) Icons.Default.Campaign else Icons.Default.Warning,
                                contentDescription = "Notification type",
                                tint = if (alarm.isRead) Color(0xFF94A3B8) else SafetyOrange,
                                modifier = Modifier.size(24.dp)
                              )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(alarm.title, color = OffBlack, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(alarm.message, color = Color(0xFF64748B), fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                                Text(
                                    text = "Logging: ${java.text.SimpleDateFormat("dd/MM HH:mm").format(java.util.Date(alarm.createdAt))}",
                                    color = Color(0xFF64748B),
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
