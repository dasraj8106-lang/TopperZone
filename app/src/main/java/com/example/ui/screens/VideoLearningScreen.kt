package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.data.Lesson
import com.example.ui.TopperViewModel
import com.example.ui.theme.OrangeAccent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoLearningScreen(
    viewModel: TopperViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToQuiz: (Int) -> Unit
) {
    val course by viewModel.selectedCourse.collectAsState(initial = null)
    val lessons by viewModel.selectedCourseLessons.collectAsState(initial = emptyList())
    val activeLessonIndex by viewModel.currentLessonIndex.collectAsState()

    val scope = rememberCoroutineScope()

    var isPlaying by remember { mutableStateOf(true) }
    var videoProgress by remember { mutableStateOf(0.35f) }
    var isMuted by remember { mutableStateOf(false) }

    var isDownloadingNotes by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableStateOf(0f) }

    val scrollState = rememberScrollState()

    if (course == null || lessons.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val currentCourse = course!!
    val currentLesson = lessons.getOrNull(activeLessonIndex) ?: lessons.first()

    // Simulate video playing progress ticks
    LaunchedEffect(isPlaying, activeLessonIndex) {
        if (isPlaying) {
            while (videoProgress < 1.0f) {
                delay(3000)
                if (isPlaying) {
                    videoProgress += 0.05f
                    if (videoProgress > 1f) videoProgress = 1f
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(bottom = 20.dp)
    ) {
        // App header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("video_back_btn")) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = currentCourse.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { onNavigateToQuiz(currentCourse.id) }, modifier = Modifier.testTag("video_quiz_icon")) {
                Icon(Icons.Default.Quiz, contentDescription = "Quiz", tint = OrangeAccent)
            }
        }

        // Simulating the high-fidelity video player
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = rememberAsyncImagePainter(model = currentCourse.imageUrl),
                contentDescription = "Video placeholder image",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                alpha = 0.4f
            )

            // Dynamic video icon layers
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = { isPlaying = !isPlaying },
                    modifier = Modifier
                        .size(64.dp)
                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                        .testTag("video_play_pause_btn")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Text(
                    text = if (isPlaying) "Streaming in Clear 1080p..." else "Video Paused",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Bottom Player controls overlay
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                        )
                    )
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Slider timeline bar
                Slider(
                    value = videoProgress,
                    onValueChange = { videoProgress = it },
                    colors = SliderDefaults.colors(
                        activeTrackColor = OrangeAccent,
                        inactiveTrackColor = Color.White.copy(alpha = 0.3f),
                        thumbColor = OrangeAccent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(16.dp)
                        .testTag("video_timeline_slider")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(onClick = { isPlaying = !isPlaying }, modifier = Modifier.size(24.dp)) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play icon small",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        IconButton(onClick = { isMuted = !isMuted }, modifier = Modifier.size(24.dp)) {
                            Icon(
                                imageVector = if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                                contentDescription = "Muter",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        val progressSeconds = (videoProgress * 600).toInt()
                        val mStr = String.format("%02d:%02d / 10:00", progressSeconds / 60, progressSeconds % 60)
                        Text(
                            text = mStr,
                            color = Color.White,
                            fontSize = 10.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("1.0x Speed", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Active lecture text & Download Notes actions
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Lecture ${activeLessonIndex + 1}",
                        color = OrangeAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = currentLesson.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = { viewModel.toggleLessonCompleted(currentLesson) },
                    modifier = Modifier.testTag("lesson_check_indicator_${currentLesson.id}")
                ) {
                    Icon(
                        imageVector = if (currentLesson.isCompleted) Icons.Default.CheckCircle else Icons.Outlined.CheckCircle,
                        contentDescription = "Mark lesson complete",
                        tint = if (currentLesson.isCompleted) OrangeAccent else Color.LightGray,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            // Quick classroom status bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AssistChip(
                    onClick = { /* Simulated */ },
                    label = { Text("Quality: HD 1080p") },
                    leadingIcon = { Icon(Icons.Default.Hd, contentDescription = "HD", modifier = Modifier.size(14.dp)) }
                )
                AssistChip(
                    onClick = {
                        if (!isDownloadingNotes) {
                            isDownloadingNotes = true
                            downloadProgress = 0f
                            scope.launch {
                                while (downloadProgress < 1.0f) {
                                    delay(200)
                                    downloadProgress += 0.1f
                                }
                                isDownloadingNotes = false
                                viewModel.toggleLessonCompleted(currentLesson) // Also Auto-complete class when downloaded
                            }
                        }
                    },
                    label = { Text(if (isDownloadingNotes) "Downloading Study Book..." else "Download Revision Book") },
                    leadingIcon = { Icon(Icons.Outlined.FileDownload, contentDescription = "Download Notes", modifier = Modifier.size(14.dp)) },
                    modifier = Modifier.testTag("notes_download_btn")
                )
            }

            // Simulated Download Progress Bar
            AnimatedVisibility(visible = isDownloadingNotes) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LinearProgressIndicator(
                        progress = downloadProgress,
                        color = OrangeAccent,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        "Downloading: ${(downloadProgress * 100).toInt()}% Done (Auto completing lesson)",
                        fontSize = 11.sp,
                        color = OrangeAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Next lesson button or Complete course CTA
            val isLastLesson = activeLessonIndex >= lessons.size - 1
            Button(
                onClick = {
                    if (isLastLesson) {
                        onNavigateToQuiz(currentCourse.id)
                    } else {
                        viewModel.nextLesson()
                        videoProgress = 0f
                        isPlaying = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("next_lesson_btn"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isLastLesson) OrangeAccent else MaterialTheme.colorScheme.primary
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isLastLesson) "All Lectures Done! Take MCQ Quiz" else "Go to Next Lecture",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Icon(
                        imageVector = if (isLastLesson) Icons.Default.Quiz else Icons.Default.ArrowForward,
                        contentDescription = "Next"
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Lectures curriculum syllabus list in this view
            Text(
                text = "Class Playlist (${lessons.size} lectures)",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                lessons.forEachIndexed { index, lesson ->
                    val isActive = index == activeLessonIndex
                    Card(
                        onClick = {
                            viewModel.selectLesson(index)
                            videoProgress = 0f
                            isPlaying = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("playlist_item_$index"),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(1.dp, if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = (index + 1).toString(),
                                    fontWeight = FontWeight.Bold,
                                    color = if (isActive) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = lesson.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "Length • ${lesson.duration}",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (lesson.isCompleted) {
                                Icon(Icons.Default.Check, contentDescription = "Finished", tint = OrangeAccent, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
