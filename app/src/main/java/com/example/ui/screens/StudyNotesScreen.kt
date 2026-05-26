package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FileOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StudyNote
import com.example.ui.TopperViewModel
import com.example.ui.theme.OrangeAccent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyNotesScreen(
    viewModel: TopperViewModel,
    onNavigateBack: () -> Unit
) {
    val course by viewModel.selectedCourse.collectAsState(initial = null)
    val notes by viewModel.selectedCourseNotes.collectAsState(initial = emptyList())

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var activeDownloadingId by remember { mutableStateOf<Int?>(null) }
    var downloadProgress by remember { mutableStateOf(0f) }

    val downloadedList = remember { mutableStateListOf<Int>() }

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
        // Simple header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("notes_back_btn")) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "${currentCourse.title} Revision Workbooks",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }

        // Section visual header banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.secondary)
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("PDF STUDY NOTES", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 9.sp)
                }
                Text("Board Exam Fast Track PDF Revision Books", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(
                    "Download offline workbooks, formulas sheets, solved previous papers curated by Mrs. Neha Sharma & Dr. Amit Verma.",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Study List Cards
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (notes.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No notebooks uploaded yet. Ask mentor in Contact form to release curriculum guidelines.", textAlign = TextAlign.Center, fontSize = 12.sp)
                }
            } else {
                notes.forEach { note ->
                    val isDownloading = activeDownloadingId == note.id
                    val isDownloaded = downloadedList.contains(note.id)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("note_card_${note.id}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, if (isDownloaded) OrangeAccent else MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.FileOpen,
                                        contentDescription = "PDF type",
                                        tint = OrangeAccent,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(note.chapter, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = OrangeAccent)
                                        Text(note.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }

                            Divider(color = MaterialTheme.colorScheme.surfaceVariant)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text("Size: ${note.pdfSize}", fontSize = 11.sp, color = Color.Gray)
                                    Text("Downloads: ${note.downloadCount + (if (isDownloaded) 1 else 0)} students", fontSize = 11.sp, color = Color.Gray)
                                }

                                if (isDownloaded) {
                                    Button(
                                        onClick = { /* Open simulated PDF */ },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                        modifier = Modifier
                                            .height(32.dp)
                                            .testTag("open_note_btn_${note.id}"),
                                        contentPadding = PaddingValues(horizontal = 12.dp),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Icon(Icons.Default.Launch, contentDescription = "Open", modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Open Notes", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            if (activeDownloadingId == null) {
                                                activeDownloadingId = note.id
                                                downloadProgress = 0f
                                                scope.launch {
                                                    while (downloadProgress < 1.0f) {
                                                        delay(150)
                                                        downloadProgress += 0.1f
                                                    }
                                                    downloadedList.add(note.id)
                                                    activeDownloadingId = null
                                                }
                                            }
                                        },
                                        enabled = activeDownloadingId == null,
                                        colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                                        modifier = Modifier
                                            .height(32.dp)
                                            .testTag("download_note_btn_${note.id}"),
                                        contentPadding = PaddingValues(horizontal = 12.dp),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Icon(Icons.Default.Download, contentDescription = "Download", modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Download PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            // Download Tracker Indicator inside card
                            AnimatedVisibility(visible = isDownloading) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    LinearProgressIndicator(
                                        progress = downloadProgress,
                                        color = OrangeAccent,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text("Progress: ${(downloadProgress * 100).toInt()}%", fontSize = 10.sp, color = OrangeAccent, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
