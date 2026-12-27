package com.example.a212291_nurimandarwisy_drnorizal_project1

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay

import com.example.a212291_nurimandarwisy_drnorizal_project1.R
import com.example.a212291_nurimandarwisy_drnorizal_project1.ui.theme.DinoFocusTheme

private const val TAG = "DinoFocusProject1"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DinoFocusTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    DinoFocusMainApp()
                }
            }
        }
    }
}

// MAIN NAVIGATION HOST & 6 SCREEN CONTROLLER
@Composable
fun DinoFocusMainApp(
    dinoViewModel: DinoFocusViewModel = viewModel(),
    navController: NavHostController = rememberNavController()
) {
    val uiState by dinoViewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isTimerRunning, uiState.timeLeftInSeconds) {
        if (uiState.isTimerRunning && uiState.timeLeftInSeconds > 0) {
            delay(1000L)
            dinoViewModel.tickTimer()
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: DinoScreen.Home.name

    Scaffold(
        bottomBar = {
            DinoBottomNavigationBar(
                currentRoute = currentRoute,
                onNavigate = { screen ->
                    Log.d(TAG, "Navigating to: ${screen.name}")

                    navController.navigate(screen.name) {
                        launchSingleTop = true
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = DinoScreen.Home.name,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Home Screen
            composable(route = DinoScreen.Home.name) {
                DinoFocusHomeScreen(
                    uiState = uiState,
                    dinoViewModel = dinoViewModel,
                    onProfileClick = { navController.navigate(DinoScreen.ProfileDetail.name) }
                )
            }
            // Add Study Task Screen
            composable(route = DinoScreen.AddTask.name) {
                DinoAddStudyTaskScreen(
                    dinoViewModel = dinoViewModel,
                    onTaskAdded = {
                        navController.navigate(DinoScreen.TaskSummary.name)
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }
            // Task Summary Screen
            composable(route = DinoScreen.TaskSummary.name) {
                DinoTaskSummaryScreen(
                    uiState = uiState,
                    dinoViewModel = dinoViewModel,
                    onAddNewClick = { navController.navigate(DinoScreen.AddTask.name) },
                    onBackClick = { navController.popBackStack() }
                )
            }
            // Achievements Screen
            composable(route = DinoScreen.Achievements.name) {
                DinoAchievementsScreen(
                    uiState = uiState,
                    onBackClick = { navController.popBackStack() }
                )
            }
            // Settings Screen
            composable(route = DinoScreen.Settings.name) {
                DinoSettingsScreen(
                    uiState = uiState,
                    dinoViewModel = dinoViewModel,
                    onOpenProfileDetail = { navController.navigate(DinoScreen.ProfileDetail.name) },
                    onBackClick = { navController.popBackStack() }
                )
            }
            // Profile Detail Screen
            composable(route = DinoScreen.ProfileDetail.name) {
                DinoProfileDetailScreen(
                    uiState = uiState,
                    dinoViewModel = dinoViewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}

// SCREEN 1: HOME SCREEN
@Composable
fun DinoFocusHomeScreen(
    uiState: DinoFocusUiState,
    dinoViewModel: DinoFocusViewModel,
    onProfileClick: () -> Unit
) {
    var isTimerCardExpanded by remember { mutableStateOf(false) }

    val minutes = uiState.timeLeftInSeconds / 60
    val seconds = uiState.timeLeftInSeconds % 60
    val formattedTime = String.format("%02d : %02d", minutes, seconds)

    val currentDinoImage = when {
        uiState.timeLeftInSeconds > (uiState.totalTimeInSeconds * 0.75) -> R.drawable.ic_dino_egg
        uiState.timeLeftInSeconds > (uiState.totalTimeInSeconds * 0.50) -> R.drawable.ic_dino_hatching
        uiState.timeLeftInSeconds > (uiState.totalTimeInSeconds * 0.25) -> R.drawable.ic_baby_dino
        else -> R.drawable.ic_big_dino
    }

    val currentStageText = when {
        uiState.timeLeftInSeconds > (uiState.totalTimeInSeconds * 0.75) -> "Stage 1: Dino Egg"
        uiState.timeLeftInSeconds > (uiState.totalTimeInSeconds * 0.50) -> "Stage 2: Hatching!"
        uiState.timeLeftInSeconds > (uiState.totalTimeInSeconds * 0.25) -> "Stage 3: Baby Dino!"
        else -> "Stage 4: Fully Grown Dino!"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.ic_dino_logo),
                    contentDescription = "Dino Logo",
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "DinoFocus",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Serif,
                        letterSpacing = 0.5.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Quality Education & Study Focus",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = FontFamily.SansSerif,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            //  PROFILE BUTTON
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                    .clickable(onClick = onProfileClick),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_profile),
                    contentDescription = "Profile Detail",
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            Text(
                text = "Hi, ${uiState.studentName}!",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Pending Study Tasks: ${uiState.studyTasks.count { !it.isCompleted }}",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp),
            contentAlignment = Alignment.Center
        ) {
            Crossfade(
                targetState = currentDinoImage,
                animationSpec = tween(durationMillis = 800),
                label = "DinoGrowthAnimation"
            ) { drawableId ->
                Image(
                    painter = painterResource(id = drawableId),
                    contentDescription = "Dino Growth Stage",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxHeight()
                )
            }
        }

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp)
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )
                .clickable { isTimerCardExpanded = !isTimerCardExpanded }
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_clock),
                            contentDescription = "Clock Icon",
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "CURRENT FOCUS SESSION",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif,
                            letterSpacing = 0.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (uiState.strictFocusMode) {
                        Text(
                            text = "STRICT MODE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = formattedTime,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    color = MaterialTheme.colorScheme.primary
                )

                if (isTimerCardExpanded) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Evolution Stage: $currentStageText",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Session Goal: ${uiState.totalTimeInSeconds / 60} minutes of uninterrupted study.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (!uiState.isTimerRunning) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = uiState.customMinutesInput,
                                onValueChange = { input -> dinoViewModel.updateCustomMinutesInput(input) },
                                label = { Text("Custom Mins", fontSize = 12.sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )

                            Button(
                                onClick = {
                                    val enteredMins = uiState.customMinutesInput.toIntOrNull() ?: 25
                                    if (enteredMins > 0) {
                                        dinoViewModel.setCustomTimer(enteredMins)
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Text("Set", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { dinoViewModel.toggleTimer() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (uiState.isTimerRunning) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_play),
                            contentDescription = "Play Icon",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (uiState.isTimerRunning) "Focusing..." else "Start Focus",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Today's Progress",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val progressRatio = (uiState.completedSessions.toFloat() / uiState.targetSessions.toFloat()).coerceIn(0f, 1f)

                    LinearProgressIndicator(
                        progress = { progressRatio },
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = MaterialTheme.colorScheme.secondary,
                        trackColor = MaterialTheme.colorScheme.primaryContainer
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = "${uiState.completedSessions} / ${uiState.targetSessions} sessions",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Image(
                        painter = painterResource(id = R.drawable.ic_dino_paw),
                        contentDescription = "Paw Icon",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

// SCREEN 2: ADD STUDY TASK SCREEN
@Composable
fun DinoAddStudyTaskScreen(
    dinoViewModel: DinoFocusViewModel,
    onTaskAdded: () -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    var subjectInput by remember { mutableStateOf("") }
    var topicInput by remember { mutableStateOf("") }
    var durationInput by remember { mutableStateOf("25") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Image(
                    painter = painterResource(id = R.drawable.ic_back),
                    contentDescription = "Back",
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Add Study Task",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Text(
            text = "Plan your study goals and track them in Task Summary.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = subjectInput,
            onValueChange = { subjectInput = it },
            label = { Text("Subject / Course Name") },
            placeholder = { Text("e.g., Mobile App Development") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = topicInput,
            onValueChange = { topicInput = it },
            label = { Text("Study Topic / Task") },
            placeholder = { Text("e.g., Complete Project 1 ViewModel") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = durationInput,
            onValueChange = { if (it.all { char -> char.isDigit() }) durationInput = it },
            label = { Text("Focus Duration (Minutes)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Button(
            onClick = {
                if (subjectInput.trim().isBlank() || topicInput.trim().isBlank() || durationInput.trim().isBlank()) {
                    Toast.makeText(context, "Please fill in all task details!", Toast.LENGTH_SHORT).show()
                } else {
                    val mins = durationInput.toIntOrNull() ?: 25
                    dinoViewModel.addStudyTask(
                        subject = subjectInput.trim(),
                        topic = topicInput.trim(),
                        durationMins = mins
                    )
                    Toast.makeText(context, "Study task added!", Toast.LENGTH_SHORT).show()
                    onTaskAdded()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Add Task to List", fontWeight = FontWeight.Bold)
        }
    }
}

// SCREEN 3: TASK SUMMARY SCREEN
@Composable
fun DinoTaskSummaryScreen(
    uiState: DinoFocusUiState,
    dinoViewModel: DinoFocusViewModel,
    onAddNewClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val completedCount = uiState.studyTasks.count { it.isCompleted }
    val totalCount = uiState.studyTasks.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBackClick) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_back),
                        contentDescription = "Back",
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Task Summary",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Button(
                onClick = onAddNewClick,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text("+ Add", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Tasks Completed: $completedCount / $totalCount",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "Total: ${uiState.studyTasks.sumOf { it.durationMins }} mins",
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        if (uiState.studyTasks.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No study tasks yet. Tap '+ Add' to create one!",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(uiState.studyTasks, key = { it.id }) { task ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Checkbox(
                                    checked = task.isCompleted,
                                    onCheckedChange = { dinoViewModel.toggleTaskCompletion(task.id) }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = task.subject,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = task.topic,
                                        fontSize = 13.sp,
                                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = "${task.durationMins}m",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }
    }
}

// SCREEN 4: ACHIEVEMENT SCREEN
@Composable
fun DinoAchievementsScreen(
    uiState: DinoFocusUiState,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Image(
                    painter = painterResource(id = R.drawable.ic_back),
                    contentDescription = "Back",
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Dino Achievements",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Student: ${uiState.studentName} (${uiState.matricNo})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "${uiState.faculty} • ${uiState.course}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                HorizontalDivider()
                Text(text = "Completed Focus Sessions: ${uiState.completedSessions}")
                Text(text = "Daily Session Target: ${uiState.targetSessions} Sessions")
                Text(text = "Study Tasks Completed: ${uiState.studyTasks.count { it.isCompleted }} / ${uiState.studyTasks.size}")
                Text(
                    text = "Current Focus Duration: ${uiState.totalTimeInSeconds / 60} Minutes",
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// SCREEN 5: SETTING SCREEN
@Composable
fun DinoSettingsScreen(
    uiState: DinoFocusUiState,
    dinoViewModel: DinoFocusViewModel,
    onOpenProfileDetail: () -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    var targetInput by remember { mutableStateOf(uiState.targetSessions.toString()) }
    var showResetDialog by remember { mutableStateOf(false) }
    var selectedPresetMins by remember { mutableStateOf(uiState.totalTimeInSeconds / 60) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Image(
                    painter = painterResource(id = R.drawable.ic_back),
                    contentDescription = "Back",
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "App Settings",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // STUDENT PROFILE CARD
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenProfileDetail)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_profile),
                            contentDescription = "Profile",
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = uiState.studentName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${uiState.matricNo} • ${uiState.faculty}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Tap to edit User Profile Details >",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
        // FOCUS & STUDY GOALS CARD
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Focus & Study Goals",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "Default Focus Timer (Selected: $selectedPresetMins mins)",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )


                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(15, 25, 45).forEach { mins ->
                        FilterChip(
                            selected = selectedPresetMins == mins,
                            onClick = { selectedPresetMins = mins },
                            label = { Text("${mins}m") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                OutlinedTextField(
                    value = targetInput,
                    onValueChange = { if (it.all { char -> char.isDigit() }) targetInput = it },
                    label = { Text("Daily Session Target") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )


                Button(
                    onClick = {
                        val target = targetInput.toIntOrNull()
                        if (target == null || target <= 0) {
                            Toast.makeText(context, "Please enter a valid target!", Toast.LENGTH_SHORT).show()
                        } else {
                            dinoViewModel.setCustomTimer(selectedPresetMins)
                            dinoViewModel.updateTargetSessions(target)
                            Toast.makeText(context, "Focus & Study Goals saved!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Focus Goals")
                }
            }
        }

        // 3. KAD APP PREFERENCES (Switches)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "App Preferences",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Session Completion Sound", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        Text("Play alert when Dino hatches", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = uiState.soundEnabled,
                        onCheckedChange = { dinoViewModel.toggleSoundEnabled(it) }
                    )
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Strict Focus Mode", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        Text("Show strict reminder banner on Home", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = uiState.strictFocusMode,
                        onCheckedChange = { dinoViewModel.toggleStrictFocusMode(it) }
                    )
                }
            }
        }

        // SDG CARD & RESET BUTTON
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "About DinoFocus",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Designed to support Malaysia SDG 4 (Quality Education) by helping university students overcome procrastination and manage study sessions effectively.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedButton(
                    onClick = { showResetDialog = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Reset Today's Progress")
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Progress?") },
            text = { Text("This will reset your completed focus sessions today back to 0.") },
            confirmButton = {
                Button(
                    onClick = {
                        dinoViewModel.resetTodayProgress()
                        showResetDialog = false
                        Toast.makeText(context, "Progress reset to 0", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// SCREEN 6: PROFILE DETAIL SCREEN
@Composable
fun DinoProfileDetailScreen(
    uiState: DinoFocusUiState,
    dinoViewModel: DinoFocusViewModel,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    var nameInput by remember { mutableStateOf(uiState.studentName) }
    var matricInput by remember { mutableStateOf(uiState.matricNo) }
    var facultyInput by remember { mutableStateOf(uiState.faculty) }
    var courseInput by remember { mutableStateOf(uiState.course) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Image(
                    painter = painterResource(id = R.drawable.ic_back),
                    contentDescription = "Back to Settings",
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "User Profile Details",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }


        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_profile),
                    contentDescription = "User Avatar",
                    modifier = Modifier.size(42.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Personalize your student identity",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        OutlinedTextField(
            value = nameInput,
            onValueChange = { nameInput = it },
            label = { Text("Student Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = matricInput,
            onValueChange = { matricInput = it },
            label = { Text("Matric Number") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = facultyInput,
            onValueChange = { facultyInput = it },
            label = { Text("University / Faculty") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = courseInput,
            onValueChange = { courseInput = it },
            label = { Text("Program / Course") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Button(
            onClick = {
                if (nameInput.trim().isBlank() || matricInput.trim().isBlank()) {
                    Toast.makeText(context, "Name and Matric No cannot be empty!", Toast.LENGTH_SHORT).show()
                } else {
                    dinoViewModel.updateStudentProfile(
                        name = nameInput.trim(),
                        matric = matricInput.trim(),
                        faculty = facultyInput.trim(),
                        course = courseInput.trim()
                    )
                    Toast.makeText(context, "Profile details saved!", Toast.LENGTH_SHORT).show()
                    onBackClick() // Auto kembali ke skrin sebelumnya selepas simpan
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Save Profile Details", fontWeight = FontWeight.Bold)
        }
    }
}

// ── BOTTOM NAVIGATION BAR (5 TABS) ──
@Composable
fun DinoBottomNavigationBar(
    currentRoute: String,
    onNavigate: (DinoScreen) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavBarItem(
                iconRes = R.drawable.ic_home,
                label = "Home",
                isSelected = currentRoute == DinoScreen.Home.name,
                onClick = { onNavigate(DinoScreen.Home) }
            )
            NavBarItem(
                iconRes = R.drawable.ic_add,
                label = "Add Task",
                isSelected = currentRoute == DinoScreen.AddTask.name,
                onClick = { onNavigate(DinoScreen.AddTask) }
            )
            NavBarItem(
                iconRes = R.drawable.ic_tasks,
                label = "Tasks",
                isSelected = currentRoute == DinoScreen.TaskSummary.name,
                onClick = { onNavigate(DinoScreen.TaskSummary) }
            )
            NavBarItem(
                iconRes = R.drawable.ic_stats,
                label = "Stats",
                isSelected = currentRoute == DinoScreen.Achievements.name,
                onClick = { onNavigate(DinoScreen.Achievements) }
            )
            NavBarItem(
                iconRes = R.drawable.ic_settings,
                label = "Settings",
                isSelected = currentRoute == DinoScreen.Settings.name || currentRoute == DinoScreen.ProfileDetail.name,
                onClick = { onNavigate(DinoScreen.Settings) }
            )
        }
    }
}

@Composable
private fun NavBarItem(
    iconRes: Int,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = label,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Normal,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DinoFocusPreview() {
    DinoFocusTheme {
        DinoFocusMainApp()
    }
}