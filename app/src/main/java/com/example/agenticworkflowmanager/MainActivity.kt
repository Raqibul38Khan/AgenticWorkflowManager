package com.example.agenticworkflowmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.agenticworkflowmanager.ui.theme.AgenticWorkflowManagerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AgenticWorkflowManagerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // We call our new Navigation Wrapper here
                    AgenticAppNavigation(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

// 1. THIS MANAGES WHICH SCREEN TO SHOW
@Composable
fun AgenticAppNavigation(modifier: Modifier = Modifier) {
    // Keep track of which screen we are on ("input" or "list")
    var currentScreen by remember { mutableStateOf("input") }
    // Keep track of what the user typed
    var userGoal by remember { mutableStateOf("") }

    if (currentScreen == "input") {
        InputScreen(
            goal = userGoal,
            onGoalChange = { userGoal = it },
            onGeneratePlan = { currentScreen = "list" }, // Switch to list screen
            modifier = modifier
        )
    } else {
        // This handles the Android hardware back button!
        BackHandler { currentScreen = "input" }

        TaskListScreen(
            userGoal = userGoal,
            onStartOver = {
                currentScreen = "input"
                userGoal = "" // Clear the input when starting over
            },
            modifier = modifier
        )
    }
}

// 2. THE NEW INPUT SCREEN (Updated to dismiss keyboard)
@Composable
fun InputScreen(
    goal: String,
    onGoalChange: (String) -> Unit,
    onGeneratePlan: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 1. Grab the focus manager
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier
            .fillMaxSize()
            // 2. Add this block to detect background taps and hide the keyboard
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                })
            }
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Agentic Workflow",
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "What massive objective do you want to break down into micro-tasks?",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = goal,
            onValueChange = onGoalChange,
            label = { Text("e.g., Plan a 2-day hackathon") },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 3
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                // Also clear focus when the button is clicked!
                focusManager.clearFocus()
                onGeneratePlan()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            // Button is disabled if the text field is empty
            enabled = goal.isNotBlank()
        ) {
            Text("Generate Action Plan")
        }
    }
}

// 3. THE UPDATED LIST SCREEN
@Composable
fun TaskListScreen(userGoal: String, onStartOver: () -> Unit, modifier: Modifier = Modifier) {
    var tasks by remember {
        mutableStateOf(
            listOf(
                Task(1, "Define hackathon theme", "Establish the core objective and technical focus to guide all subsequent planning decisions."),
                Task(2, "Secure a venue", "Book a space on campus that can accommodate 50 students with adequate seating and overnight access."),
                Task(3, "Verify technical capacity", "Confirm the venue has sufficient high-speed Wi-Fi and power outlets for 50 active laptops."),
                Task(4, "Set the date and time", "Select a 48-hour window that does not conflict with major exams or holidays."),
                Task(5, "Draft a budget", "Estimate costs for catering, swag, prizes, and marketing materials.")
            )
        )
    }

    Column(modifier = modifier
        .fillMaxSize()
        .padding(16.dp)) {

        Text(
            text = "Plan for: $userGoal", // Displays what the user typed!
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp, top = 8.dp)
        )

        // Weight(1f) ensures the list takes up available space, pushing the Start Over button to the bottom
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(tasks) { task ->
                TaskItem(
                    task = task,
                    onCheckedChange = { isChecked ->
                        tasks = tasks.map {
                            if (it.id == task.id) it.copy(isCompleted = isChecked) else it
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onStartOver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Start Over")
        }
    }
}

// 4. THE TASK CARD (Unchanged)
@Composable
fun TaskItem(task: Task, onCheckedChange: (Boolean) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = onCheckedChange
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = task.title,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = task.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}