package com.example.personaltaskmanagerapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.personaltaskmanagerapp.model.Task
import com.example.personaltaskmanagerapp.ui.AddEditTaskDialog
import com.example.personaltaskmanagerapp.ui.TaskListScreen
import com.example.personaltaskmanagerapp.ui.ManageTasksScreen
import com.example.personaltaskmanagerapp.ui.theme.PersonalTaskManagerAppTheme
import com.example.personaltaskmanagerapp.viewmodel.TaskViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PersonalTaskManagerAppTheme {
                MainApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(taskViewModel: TaskViewModel = viewModel()) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination?.route ?: "tasks"

    var showDialog by remember { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<Task?>(null) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "Task Manager", 
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.headlineMedium
                    ) 
                },
                actions = {
                    IconButton(onClick = { /* Settings Action */ }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        bottomBar = {
            NavigationBar(
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Tasks") },
                    label = { Text("My Tasks") },
                    selected = currentDestination == "tasks",
                    onClick = { 
                        if (currentDestination != "tasks") {
                            navController.navigate("tasks") {
                                popUpTo("tasks") { inclusive = true }
                            }
                        }
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Manage") },
                    label = { Text("Insights") },
                    selected = currentDestination == "manage",
                    onClick = { 
                        if (currentDestination != "manage") {
                            navController.navigate("manage") {
                                popUpTo("tasks")
                            }
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    taskToEdit = null
                    showDialog = true
                },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("New Task") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "tasks",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("tasks") {
                TaskListScreen(
                    viewModel = taskViewModel,
                    onEditTask = { task ->
                        taskToEdit = task
                        showDialog = true
                    }
                )
            }
            composable("manage") {
                ManageTasksScreen(viewModel = taskViewModel)
            }
        }

        if (showDialog) {
            AddEditTaskDialog(
                task = taskToEdit,
                onDismiss = { showDialog = false },
                onConfirm = { title, description, dueDate, priority ->
                    if (taskToEdit == null) {
                        taskViewModel.insert(
                            Task(
                                title = title, 
                                description = description, 
                                dueDate = dueDate,
                                priority = priority
                            )
                        )
                    } else {
                        taskViewModel.update(
                            taskToEdit!!.copy(
                                title = title, 
                                description = description, 
                                dueDate = dueDate,
                                priority = priority
                            )
                        )
                    }
                    showDialog = false
                }
            )
        }
    }
}
