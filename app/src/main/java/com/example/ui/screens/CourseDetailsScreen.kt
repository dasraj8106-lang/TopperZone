package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.ui.TopperViewModel
import com.example.ui.theme.OrangeAccent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseDetailsScreen(
    viewModel: TopperViewModel,
    onNavigateToVideo: (Int, Int) -> Unit,
    onNavigateToQuiz: (Int) -> Unit,
    onNavigateToNotes: (Int) -> Unit,
    onNavigateBack: () -> Unit
) {
    val course by viewModel.selectedCourse.collectAsState(initial = null)
    val lessons by viewModel.selectedCourseLessons.collectAsState(initial = emptyList())
    val quizzes by viewModel.selectedCourseQuizzes.collectAsState(initial = emptyList())

    val scrollState = rememberScrollState()

    var activeTab by remember { mutableStateOf("syllabus") } // syllabus, description, info

    if (course == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val currentCourse = course!!

    // Calculate progression details
    val completedCount = lessons.count { it.isCompleted }
    val totalCount = lessons.size
    val progressPercent = if (totalCount > 0) (completedCount.toFloat() / totalCount.toFloat()) else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(bottom = 20.dp)
    ) {
        // Thumbnail & Back button overlap
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
        ) {
            Image(
                painter = rememberAsyncImagePainter(model = currentCourse.imageUrl),
                contentDescription = currentCourse.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier
                    .padding(12.dp)
                    .align(Alignment.TopStart)
                    .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    .size(36.dp)
                    .testTag("back_btn")
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(OrangeAccent)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = currentCourse.category,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Title and Core Details
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = currentCourse.title,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = "Star", tint = OrangeAccent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "${currentCourse.rating}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(text = " (${currentCourse.ratingCount} reviews)", fontSize = 12.sp, color = Color.Gray)
                }

                Box(modifier = Modifier.width(1.dp).height(12.dp).background(Color.Gray))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Timer, contentDescription = "Time", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = currentCourse.duration, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }

            // Student enrollment CTA or Course Progression Ticker
            if (!currentCourse.enrolled) {
                Button(
                    onClick = { viewModel.enrollInCourse(currentCourse.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("enroll_banner_btn_${currentCourse.id}"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.AddBox, contentDescription = "Join")
                        Text("Enroll in Classroom Free", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "My Progress Tracker",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "$completedCount / $totalCount Lessons Completed",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        LinearProgressIndicator(
                            progress = progressPercent,
                            color = OrangeAccent,
                            trackColor = Color.White.copy(alpha = 0.5f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )

                        Text(
                            text = if (progressPercent >= 1f)
                                "🏆 Complete syllabus mastery achieved! Your certified diploma is generated!"
                            else
                                "📖 Keep watching! Solve the interactive MCQ quiz at the end to unlock your certificate.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Mentor Profile block
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(currentCourse.teacher.take(1), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(currentCourse.teacher, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Accredited Senior Educator, Topper Zone", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(OrangeAccent.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("PRO MENTOR", color = OrangeAccent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Tab Selection for details
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(4.dp)
            ) {
                arrayOf("syllabus", "description", "info").forEach { tab ->
                    Button(
                        onClick = { activeTab = tab },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (activeTab == tab) MaterialTheme.colorScheme.surface else Color.Transparent,
                            contentColor = if (activeTab == tab) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .testTag("detail_tab_$tab"),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            text = tab.replaceFirstChar { it.uppercase() },
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Tab Content
            when (activeTab) {
                "syllabus" -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Syllabus Curriculum", fontWeight = FontWeight.Bold, fontSize = 15.sp)

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onNavigateToNotes(currentCourse.id) },
                                    modifier = Modifier
                                        .height(32.dp)
                                        .testTag("course_notes_btn"),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.DownloadForOffline, contentDescription = "Notes", modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Study Notes", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = { onNavigateToQuiz(currentCourse.id) },
                                    modifier = Modifier
                                        .height(32.dp)
                                        .testTag("course_quiz_btn"),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.Quiz, contentDescription = "Quiz", modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Take Quiz", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        if (lessons.isEmpty()) {
                            Text("No lessons registered in this syllabus yet.")
                        } else {
                            lessons.forEachIndexed { idx, lesson ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (lesson.isCompleted) OrangeAccent.copy(alpha = 0.04f) else MaterialTheme.colorScheme.surface)
                                        .border(1.dp, if (lesson.isCompleted) OrangeAccent.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                                        .clickable {
                                            if (currentCourse.enrolled) {
                                                onNavigateToVideo(currentCourse.id, idx)
                                            } else {
                                                viewModel.enrollInCourse(currentCourse.id)
                                            }
                                        }
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (lesson.isCompleted) Icons.Outlined.CheckCircle else Icons.Outlined.PlayCircleOutline,
                                        contentDescription = "Status",
                                        tint = if (lesson.isCompleted) OrangeAccent else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Lecture ${idx + 1}: ${lesson.title}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = if (lesson.isCompleted) OrangeAccent else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Video Length • ${lesson.duration}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Icon(
                                        imageVector = Icons.Default.ChevronRight,
                                        contentDescription = "Play",
                                        tint = Color.LightGray
                                    )
                                }
                            }
                        }
                    }
                }

                "description" -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Course Blueprint", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            text = currentCourse.description,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Topper Zone curriculum targets deep concept formulation. Lectures start from basic rules and build up to complex Board Exam questions & competitive shortcuts. Every program features printable chapter files and auto-evaluated practice tests.",
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                "info" -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Credential & Quiz Policies", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                        Text("• Passing Criteria: Get at least 1 correct answer on the practice quiz to qualify for the syllabus completion certificate.", fontSize = 12.sp)
                        Text("• Double Reward Points: Successfully complete all lessons to double your learning coins structure! (2X Coins)", fontSize = 12.sp)
                        Text("• Print and Share: Academic diplomas can be verified and downloaded directly from the student dashboard.", fontSize = 12.sp)

                        Spacer(modifier = Modifier.height(10.dp))

                        Card(
                            colors = CardDefaults.cardColors(containerColor = OrangeAccent.copy(alpha = 0.05f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.WorkspacePremium, contentDescription = "Trust", tint = OrangeAccent, modifier = Modifier.size(32.dp))
                                Text("Accredited Topper Certifications", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = OrangeAccent)
                                Text(
                                    "Our study tracks are validated by senior board educators. Print and present your completed credential on your academic portfolio.",
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
