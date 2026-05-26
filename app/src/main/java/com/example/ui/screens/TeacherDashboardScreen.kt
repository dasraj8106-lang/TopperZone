package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Course
import com.example.ui.TopperViewModel
import com.example.ui.theme.OrangeAccent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherDashboardScreen(
    viewModel: TopperViewModel
) {
    val courses by viewModel.allCourses.collectAsState(initial = emptyList())

    val scrollState = rememberScrollState()

    // Form states
    var titleState by remember { mutableStateOf("") }
    var descState by remember { mutableStateOf("") }
    var teacherState by remember { mutableStateOf("Prof. Topper Master") }
    var durationState by remember { mutableStateOf("12 Hours") }
    var categoryState by remember { mutableStateOf("Class 11–12") }

    var selectedCourseIdForLesson by remember { mutableStateOf<Int?>(null) }
    var lessonTitleState by remember { mutableStateOf("") }

    val categoriesList = listOf(
        "Class 1–5",
        "Class 6–8",
        "Class 9–10",
        "Class 11–12",
        "Computer Courses",
        "Spoken English",
        "Competitive Exams"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(bottom = 20.dp)
    ) {
        // Teacher Dashboard head
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .padding(24.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("MENTOR PANEL", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 9.sp)
                }

                Text("Topper Educator Dashboard", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Text(
                    "Upload lessons, manage course curriculum boards, add MCQ assessments, and inspect student learning metrics in real time.",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Analytics Row Cards
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.People, contentDescription = "Peers", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Class Students", fontSize = 11.sp, color = Color.Gray)
                    }
                    Text("2,480", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.HourglassFull, contentDescription = "Watch", tint = OrangeAccent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("View Minutes", fontSize = 11.sp, color = Color.Gray)
                    }
                    Text("42.8k hrs", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = OrangeAccent)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Upload Form Course
        Text(
            text = "➕ Upload New Course",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = titleState,
                    onValueChange = { titleState = it },
                    label = { Text("Course Title (e.g., Chemistry Board Prep)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("teacher_course_title"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = descState,
                    onValueChange = { descState = it },
                    label = { Text("Curriculum Syllabus Description") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp)
                        .testTag("teacher_course_desc"),
                    maxLines = 4
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = teacherState,
                        onValueChange = { teacherState = it },
                        label = { Text("Mentor Name") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("teacher_mentor_name"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = durationState,
                        onValueChange = { durationState = it },
                        label = { Text("Video Duration") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("teacher_duration"),
                        singleLine = true
                    )
                }

                // Category Spinner Selectors
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Classroom Syllabus Track Category", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categoriesList.forEach { cat ->
                            val isChosen = categoryState == cat
                            Button(
                                onClick = { categoryState = cat },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isChosen) OrangeAccent else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (isChosen) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(34.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp)
                            ) {
                                Text(cat, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Publish courses trigger
                Button(
                    onClick = {
                        viewModel.newCourseTitle = titleState
                        viewModel.newCourseDesc = descState
                        viewModel.newCourseTeacher = teacherState
                        viewModel.newCourseDuration = durationState
                        viewModel.newCourseCategory = categoryState
                        viewModel.teacherUploadCourse()

                        titleState = ""
                        descState = ""
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("teacher_submit_course_btn"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.CloudUpload, contentDescription = "Publish")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Publish Course Live", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Lecture Quick Insertion Form
        Text(
            text = "🎥 Add Lecture Video",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Select target Course for Upload:", fontSize = 12.sp, fontWeight = FontWeight.Bold)

                // Horizontal selector of courses
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    courses.forEach { course ->
                        val isChosen = selectedCourseIdForLesson == course.id
                        Button(
                            onClick = { selectedCourseIdForLesson = course.id },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isChosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isChosen) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(34.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Text(course.title, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                OutlinedTextField(
                    value = lessonTitleState,
                    onValueChange = { lessonTitleState = it },
                    label = { Text("Lecture Chapter Title Name") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("teacher_lesson_title"),
                    singleLine = true
                )

                Button(
                    onClick = {
                        val cid = selectedCourseIdForLesson
                        if (cid == null) {
                            return@Button
                        }
                        viewModel.newLessonTitle = lessonTitleState
                        viewModel.teacherUploadLesson(cid)

                        lessonTitleState = ""
                    },
                    enabled = selectedCourseIdForLesson != null && lessonTitleState.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("teacher_submit_lesson_btn"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent)
                ) {
                    Icon(Icons.Default.AddCircle, contentDescription = "Add")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Lecture Play Video", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}
