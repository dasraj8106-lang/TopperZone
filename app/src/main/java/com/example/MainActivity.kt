package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.data.Certificate
import com.example.ui.TopperViewModel
import com.example.ui.screens.*
import com.example.ui.theme.TopperZoneTheme

class MainActivity : ComponentActivity() {

    private val viewModel: TopperViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()

            TopperZoneTheme(darkTheme = isDarkMode) {
                val context = LocalContext.current

                // Handle Shared Flow Toast Events
                LaunchedEffect(Unit) {
                    viewModel.toastEvent.collect { msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                }

                TopperAppContainer(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TopperAppContainer(
    viewModel: TopperViewModel
) {
    val navController = rememberNavController()
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()

    var activeCertificateAlert by remember { mutableStateOf<Certificate?>(null) }

    // Observe active nav destination to toggle bottom navbar selected cells
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (isLoggedIn) {
                NavigationBar(
                    modifier = Modifier.testTag("app_bottom_bar")
                ) {
                    NavigationBarItem(
                        selected = currentRoute == "home",
                        onClick = {
                            navController.navigate("home") {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.School, contentDescription = "Home") },
                        label = { Text("Home Study") },
                        modifier = Modifier.testTag("nav_item_home")
                    )

                    NavigationBarItem(
                        selected = currentRoute?.startsWith("courses") == true,
                        onClick = {
                            navController.navigate("courses/ALL") {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.MenuBook, contentDescription = "Courses") },
                        label = { Text("Rooms") },
                        modifier = Modifier.testTag("nav_item_rooms")
                    )

                    NavigationBarItem(
                        selected = currentRoute == "dashboard",
                        onClick = {
                            navController.navigate("dashboard") {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.AccountCircle, contentDescription = "Dashboard") },
                        label = { Text("Dashboard") },
                        modifier = Modifier.testTag("nav_item_dashboard")
                    )

                    NavigationBarItem(
                        selected = currentRoute == "teacher",
                        onClick = {
                            navController.navigate("teacher") {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.SupervisorAccount, contentDescription = "Teacher") },
                        label = { Text("Mentor") },
                        modifier = Modifier.testTag("nav_item_teacher")
                    )
                }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (!isLoggedIn) {
                AuthScreen(
                    viewModel = viewModel,
                    onAuthSuccess = {
                        // User enters main system
                    }
                )
            } else {
                NavHost(
                    navController = navController,
                    startDestination = "home",
                    modifier = Modifier.fillMaxSize()
                ) {
                    // 1. Home Page
                    composable("home") {
                        HomeScreen(
                            viewModel = viewModel,
                            onNavigateToCategory = { cat ->
                                navController.navigate("courses/$cat")
                            },
                            onNavigateToCourse = { id ->
                                viewModel.selectCourse(id)
                                navController.navigate("course_details")
                            },
                            onNavigateToContact = {
                                navController.navigate("contact")
                            },
                            onNavigateToTeacher = {
                                navController.navigate("teacher")
                            }
                        )
                    }

                    // 2. Courses Listing Filter Page
                    composable(
                        route = "courses/{category}",
                        arguments = listOf(navArgument("category") { type = NavType.StringType })
                    ) { backStack ->
                        val cat = backStack.arguments?.getString("category") ?: "ALL"
                        CoursesScreen(
                            viewModel = viewModel,
                            initialCategory = cat,
                            onNavigateToCourse = { id ->
                                viewModel.selectCourse(id)
                                navController.navigate("course_details")
                            }
                        )
                    }

                    // 3. Single Course details
                    composable("course_details") {
                        CourseDetailsScreen(
                            viewModel = viewModel,
                            onNavigateToVideo = { courseId, lessonIdx ->
                                viewModel.selectCourse(courseId)
                                viewModel.selectLesson(lessonIdx)
                                navController.navigate("video_player")
                            },
                            onNavigateToQuiz = { id ->
                                viewModel.selectCourse(id)
                                viewModel.resetQuiz()
                                navController.navigate("quiz_challenge")
                            },
                            onNavigateToNotes = { id ->
                                viewModel.selectCourse(id)
                                navController.navigate("study_notes")
                            },
                            onNavigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    // 4. Video view play page
                    composable("video_player") {
                        VideoLearningScreen(
                            viewModel = viewModel,
                            onNavigateBack = {
                                navController.popBackStack()
                            },
                            onNavigateToQuiz = { id ->
                                viewModel.selectCourse(id)
                                viewModel.resetQuiz()
                                navController.navigate("quiz_challenge")
                            }
                        )
                    }

                    // 5. Timed MCQ Simulator
                    composable("quiz_challenge") {
                        QuizScreen(
                            viewModel = viewModel,
                            onNavigateBack = {
                                navController.popBackStack()
                            },
                            onNavigateToDashboard = {
                                navController.navigate("dashboard") {
                                    popUpTo("home")
                                }
                            }
                        )
                    }

                    // 6. Notes PDF list Page
                    composable("study_notes") {
                        StudyNotesScreen(
                            viewModel = viewModel,
                            onNavigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    // 7. Student stats & profile Dashboard
                    composable("dashboard") {
                        DashboardScreen(
                            viewModel = viewModel,
                            onNavigateToCourse = { id ->
                                viewModel.selectCourse(id)
                                navController.navigate("course_details")
                            },
                            onOpenCertificate = { cert ->
                                activeCertificateAlert = cert
                            }
                        )
                    }

                    // 8. Teacher content-publisher Dashboard
                    composable("teacher") {
                        TeacherDashboardScreen(
                            viewModel = viewModel
                        )
                    }

                    // 9. Contact Mentors page
                    composable("contact") {
                        ContactScreen(
                            viewModel = viewModel,
                            onNavigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }

            // High Fidelity Overlay: Complete printable Certificate layout
            if (activeCertificateAlert != null) {
                CertificateLayout(
                    certificate = activeCertificateAlert!!,
                    onClose = { activeCertificateAlert = null }
                )
            }
        }
    }
}
