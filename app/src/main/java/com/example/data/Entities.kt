package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "courses")
data class Course(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String, // e.g. "Class 1–5", "Class 6–8", "Class 9–10", "Class 11–12", "Computer Courses", "Spoken English", "Competitive Exams"
    val teacher: String,
    val duration: String, // e.g. "12 Hours"
    val rating: Float, // e.g. 4.8f
    val ratingCount: Int,
    val enrolled: Boolean = false,
    val isWishlisted: Boolean = false,
    val description: String,
    val imageUrl: String
)

@Entity(tableName = "lessons")
data class Lesson(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val courseId: Int,
    val title: String,
    val duration: String,
    val isCompleted: Boolean = false,
    val videoUrl: String = "", // Placeholders for videos
    val notesUrl: String = "" // Notes pdf URL placeholder
)

@Entity(tableName = "quizzes")
data class QuizQuestion(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val courseId: Int,
    val question: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctAnswer: String // "A", "B", "C", or "D"
)

@Entity(tableName = "study_notes")
data class StudyNote(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val courseId: Int,
    val chapter: String,
    val title: String,
    val downloadCount: Int = 120,
    val pdfSize: String = "2.4 MB"
)

@Entity(tableName = "leaderboard")
data class LeaderboardUser(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val score: Int,
    val rank: Int
)

@Entity(tableName = "notifications")
data class AppNotification(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val date: String,
    val isRead: Boolean = false
)

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1, // Single profile local configuration
    val name: String = "John Doe",
    val email: String = "student@topperzone.com",
    val coins: Int = 350,
    val badgeName: String = "Gold Achiever",
    val completedCourses: Int = 1,
    val ranking: Int = 14,
    val quizPoints: Int = 120
)

@Entity(tableName = "certificates")
data class Certificate(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val courseTitle: String,
    val studentName: String,
    val issueDate: String,
    val grade: String,
    val certificateId: String // Unique ID formatted like e.g. "TZ-9283-A"
)
