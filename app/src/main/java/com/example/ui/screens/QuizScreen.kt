package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuizQuestion
import com.example.ui.TopperViewModel
import com.example.ui.theme.OrangeAccent
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    viewModel: TopperViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToDashboard: () -> Unit
) {
    val course by viewModel.selectedCourse.collectAsState(initial = null)
    val quizzes by viewModel.selectedCourseQuizzes.collectAsState(initial = emptyList())

    val activeIndex by viewModel.activeQuestionIndex.collectAsState()
    val selectedAnswer by viewModel.quizSelectedAnswer.collectAsState()
    val isFinished by viewModel.quizIsFinished.collectAsState()
    val score by viewModel.quizScore.collectAsState()

    val leaderboard by viewModel.leaderboard.collectAsState(initial = emptyList())

    val scrollState = rememberScrollState()

    var timerSeconds by remember { mutableStateOf(45) }

    // Simulating Countdown Timer
    LaunchedEffect(isFinished, activeIndex) {
        timerSeconds = 45 // Reset timer to 45s for each question
        while (timerSeconds > 0 && !isFinished) {
            delay(1000)
            timerSeconds--
            if (timerSeconds == 0) {
                // Auto submit empty answer as wrong
                viewModel.submitQuizAnswer("TIMED_OUT")
            }
        }
    }

    if (course == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val currentCourse = course!!

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(bottom = 20.dp)
    ) {
        // App header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("quiz_back_btn")) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "${currentCourse.title} Practice Test",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )
        }

        if (quizzes.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.HourglassEmpty, contentDescription = "Empty", tint = OrangeAccent, modifier = Modifier.size(56.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text("No Quizzes Configured Yet", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(
                    "This new class doesn't have board questions registered. Access other spaces (like Class 5 or Computer Courses) to take quizzes.",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(12.dp)
                )
                Button(onClick = onNavigateBack) {
                    Text("Go Back")
                }
            }
            return
        }

        if (!isFinished) {
            val totalQuestions = quizzes.size
            val activeQuiz = quizzes.getOrNull(activeIndex) ?: quizzes.first()

            // Active Quiz Layout
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Progress Meter + Timer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Question ${activeIndex + 1} of $totalQuestions",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Colorful Timer Badges
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (timerSeconds < 10) Color.Red.copy(alpha = 0.1f) else OrangeAccent.copy(alpha = 0.1f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Timer",
                            tint = if (timerSeconds < 10) Color.Red else OrangeAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${timerSeconds}s",
                            color = if (timerSeconds < 10) Color.Red else OrangeAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = (activeIndex + 1).toFloat() / totalQuestions.toFloat(),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )

                // Question Box Panel
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(
                        text = activeQuiz.question,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 22.sp,
                        modifier = Modifier.padding(20.dp),
                        textAlign = TextAlign.Start
                    )
                }

                // MCQ Options Selectors
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val options = listOf(
                        Pair("A", activeQuiz.optionA),
                        Pair("B", activeQuiz.optionB),
                        Pair("C", activeQuiz.optionC),
                        Pair("D", activeQuiz.optionD)
                    )

                    options.forEach { opt ->
                        val isChosen = selectedAnswer == opt.first
                        Card(
                            onClick = { viewModel.selectQuizAnswer(opt.first) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("option_btn_${opt.first}"),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isChosen) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(
                                width = if (isChosen) 2.dp else 1.dp,
                                color = if (isChosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(if (isChosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = opt.first,
                                        color = if (isChosen) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = opt.second,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (isChosen) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Submit answer CTA
                Button(
                    onClick = { viewModel.submitQuizAnswer(activeQuiz.correctAnswer) },
                    enabled = selectedAnswer != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("submit_answer_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Submit Answer", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        } else {
            // Assessment Finished! Results view + Leaderboards
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Celebration Trophy Header
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(OrangeAccent.copy(alpha = 0.2f), Color.Transparent)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Success Trophy",
                        tint = OrangeAccent,
                        modifier = Modifier.size(52.dp)
                    )
                }

                Text(
                    text = "Practice Test Completed!",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                val percentage = (score * 100) / quizzes.size
                Text(
                    text = "You scored $score / ${quizzes.size} ($percentage%) and earned ${score * 50} Learning Coins!",
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (score >= 1) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = OrangeAccent.copy(alpha = 0.05f)),
                        border = BorderStroke(1.dp, OrangeAccent),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Verified, contentDescription = "Succeeded", tint = OrangeAccent, modifier = Modifier.size(32.dp))
                            Text("🎓 Free Certificate Unlocked!", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = OrangeAccent)
                            Text(
                                "Congratulations! Your score satisfies the certification pass threshold. Your printable credential 'Diploma of ${currentCourse.title}' is auto-generated inside your dashboard.",
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = onNavigateToDashboard,
                                colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                                modifier = Modifier.testTag("result_view_dashboard_btn")
                            ) {
                                Text("Navigate to Dashboard", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "❌ Try Again: You need at least 1 correct answer to earn the completion certificate. Review lessons and retry.",
                            modifier = Modifier.padding(12.dp),
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                // Re-taking trigger or back trigger CTA
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.resetQuiz() },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quiz_retry_btn"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Retake Test")
                    }

                    Button(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quiz_finish_back_btn"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Classroom Back")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Global Leaderboard Area
                Text(
                    text = "🏆 Student Leaderboard Standings",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.align(Alignment.Start)
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        leaderboard.sortedBy { it.rank }.forEach { item ->
                            val isMe = item.name.contains("You")
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isMe) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (item.rank <= 3) OrangeAccent else MaterialTheme.colorScheme.surfaceVariant
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            item.rank.toString(),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (item.rank <= 3) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Text(
                                        text = item.name,
                                        fontSize = 12.sp,
                                        fontWeight = if (isMe) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Text(
                                    text = "${item.score} pts",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
