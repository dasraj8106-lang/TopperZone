package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class TopperViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = Repository(db.appDao())

    // UI States
    val allCourses = repository.allCourses
    val wishlistedCourses = repository.wishlistedCourses
    val enrolledCourses = repository.enrolledCourses
    val leaderboard = repository.leaderboard
    val notifications = repository.notifications
    val userProfile = repository.userProfile
    val certificates = repository.certificates

    // Authentication local state
    private val _isLoggedIn = MutableStateFlow(true) // Start as true for preview ease, but can toggle in UI
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _currentEmail = MutableStateFlow("topper.learner@topperzone.com")
    val currentEmail: StateFlow<String> = _currentEmail.asStateFlow()

    private val _currentName = MutableStateFlow("Topper Learner")
    val currentName: StateFlow<String> = _currentName.asStateFlow()

    // Dark Mode Local State
    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    // Active Search Query
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Selected Course detail context
    private val _selectedCourseId = MutableStateFlow(1)
    val selectedCourseId: StateFlow<Int> = _selectedCourseId.asStateFlow()

    val selectedCourse: StateFlow<Course?> = _selectedCourseId
        .flatMapLatest { id -> repository.getCourseById(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val selectedCourseLessons: StateFlow<List<Lesson>> = _selectedCourseId
        .flatMapLatest { id -> repository.getLessonsForCourse(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedCourseQuizzes: StateFlow<List<QuizQuestion>> = _selectedCourseId
        .flatMapLatest { id -> repository.getQuizzesForCourse(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedCourseNotes: StateFlow<List<StudyNote>> = _selectedCourseId
        .flatMapLatest { id -> repository.getNotesForCourse(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Lesson player states
    private val _currentLessonIndex = MutableStateFlow(0)
    val currentLessonIndex: StateFlow<Int> = _currentLessonIndex.asStateFlow()

    // Form inputs state holder (Authentication)
    var emailInput = ""
    var passwordInput = ""
    var nameInput = ""

    // Form inputs (Teacher Panel)
    var newCourseTitle = ""
    var newCourseCategory = "Class 11–12"
    var newCourseTeacher = "Prof. Topper Master"
    var newCourseDuration = "12 Hours"
    var newCourseDesc = ""
    var newCourseImage = "https://images.unsplash.com/photo-1516321318423-f06f85e504b3?auto=format&fit=crop&q=80&w=600"

    var newLessonTitle = ""
    var newLessonDuration = "15m"

    // Quiz dynamic assessment states
    private val _activeQuestionIndex = MutableStateFlow(0)
    val activeQuestionIndex: StateFlow<Int> = _activeQuestionIndex.asStateFlow()

    private val _quizSelectedAnswer = MutableStateFlow<String?>(null)
    val quizSelectedAnswer: StateFlow<String?> = _quizSelectedAnswer.asStateFlow()

    private val _quizScore = MutableStateFlow(0)
    val quizScore: StateFlow<Int> = _quizScore.asStateFlow()

    private val _quizIsFinished = MutableStateFlow(false)
    val quizIsFinished: StateFlow<Boolean> = _quizIsFinished.asStateFlow()

    private val _toastEvent = MutableSharedFlow<String>()
    val toastEvent = _toastEvent.asSharedFlow()

    init {
        // Initial setup prepopulation checks
        viewModelScope.launch {
            repository.checkAndPrepopulate()
        }
    }

    // Toggle Dark Mode
    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    // Update Search Query
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // Select active course
    fun selectCourse(id: Int) {
        _selectedCourseId.value = id
        _currentLessonIndex.value = 0
        resetQuiz()
    }

    // Lesson completed toggle
    fun toggleLessonCompleted(lesson: Lesson) {
        viewModelScope.launch {
            val updated = lesson.copy(isCompleted = !lesson.isCompleted)
            db.appDao().updateLesson(updated)

            // Reward progress coins when a lesson completes
            if (updated.isCompleted) {
                userProfile.first()?.let { profile ->
                    val newCoins = profile.coins + 20
                    rewardProfile(newCoins, profile.quizPoints)
                    _toastEvent.emit("Lesson Completed! Earned 20 Learning Coins! 🎉")
                    addAppNotification("Lesson Completed!", "You have completed '${lesson.title}'. 20 Coins added to your student profile.")
                }
            }
        }
    }

    fun selectLesson(index: Int) {
        _currentLessonIndex.value = index
    }

    fun nextLesson() {
        val currentList = selectedCourseLessons.value
        if (_currentLessonIndex.value < currentList.size - 1) {
            _currentLessonIndex.value += 1
        }
    }

    // Course Actions
    fun enrollInCourse(courseId: Int) {
        viewModelScope.launch {
            repository.enrollInCourse(courseId)
            _toastEvent.emit("Successfully enrolled in Course! 🎒")
            addAppNotification(
                "New Course Enrolled",
                "You have successfully joined the training path for this course! Start watching the lectures to build skills.",
                "Today"
            )
        }
    }

    fun toggleWishlist(courseId: Int) {
        viewModelScope.launch {
            repository.toggleWishlist(courseId)
            val updated = db.appDao().getCourseById(courseId).first()
            if (updated?.isWishlisted == true) {
                _toastEvent.emit("Added to My Wishlist ❤️")
            } else {
                _toastEvent.emit("Removed from Wishlist 💔")
            }
        }
    }

    // Quiz Assessment Systems
    fun selectQuizAnswer(answerCode: String) {
        _quizSelectedAnswer.value = answerCode
    }

    fun submitQuizAnswer(actualCorrect: String) {
        if (_quizSelectedAnswer.value == actualCorrect) {
            _quizScore.value += 1
        }
        _quizSelectedAnswer.value = null

        val quizzes = selectedCourseQuizzes.value
        if (_activeQuestionIndex.value < quizzes.size - 1) {
            _activeQuestionIndex.value += 1
        } else {
            finishQuizAssessment()
        }
    }

    private fun finishQuizAssessment() {
        _quizIsFinished.value = true
        val score = _quizScore.value
        val questionsCount = selectedCourseQuizzes.value.size
        val pointsEarned = score * 50

        viewModelScope.launch {
            userProfile.first()?.let { profile ->
                // Reward points
                val newCoins = profile.coins + pointsEarned
                val newPoints = profile.quizPoints + score * 10
                rewardProfile(newCoins, newPoints)

                // Log notification
                addAppNotification(
                    "Quiz Finished!",
                    "You solved $score/$questionsCount correct in the quiz. Rewards: $pointsEarned coins and ${score * 10} ranking points added!",
                    "Just Now"
                )

                _toastEvent.emit("Quiz Finished! Got $score / $questionsCount! Earned $pointsEarned Coins!")

                // Check for certificate criteria (passing with at least 1 correct)
                if (score >= 1) {
                    val course = selectedCourse.value
                    if (course != null) {
                        generateCertificate(course.title, profile.name)
                    }
                }
            }
        }
    }

    fun resetQuiz() {
        _activeQuestionIndex.value = 0
        _quizSelectedAnswer.value = null
        _quizScore.value = 0
        _quizIsFinished.value = false
    }

    private suspend fun rewardProfile(coins: Int, rankingPoints: Int) {
        userProfile.first()?.let { profile ->
            repository.updateProfile(
                profile.copy(
                    coins = coins,
                    badgeName = getAppropriateBadge(coins)
                )
            )
        }
    }

    private fun getAppropriateBadge(coins: Int): String {
        return when {
            coins > 1000 -> "Grand Topper Elite"
            coins > 600 -> "Platinum Scholar"
            coins > 400 -> "Gold Achiever"
            else -> "Knowledge Rookie"
        }
    }

    // Certificate generation
    private suspend fun generateCertificate(courseTitle: String, name: String) {
        // Check if certificate already generated for this course Title to avoid duplication
        val certs = repository.certificates.first()
        if (certs.any { it.courseTitle == courseTitle }) return

        val sdf = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault())
        val formattedDate = sdf.format(Date())
        val randId = "TZ-CERT-" + (1000..9999).random()

        val cert = Certificate(
            courseTitle = courseTitle,
            studentName = name,
            issueDate = formattedDate,
            grade = "Pass Grade A+",
            certificateId = randId
        )
        repository.saveCertificate(cert)
        addAppNotification("New Certificate Earned!", "Hooray! Auto-generated Certificate awarded for '$courseTitle'. Tap dashboard to view.", "Today")
        _toastEvent.emit("New Certificate Earned! Check Dashboard!")
    }

    // Teacher upload course
    fun teacherUploadCourse() {
        if (newCourseTitle.isBlank() || newCourseDesc.isBlank()) {
            viewModelScope.launch { _toastEvent.emit("Please enter Title and Description!") }
            return
        }

        viewModelScope.launch {
            val nextCourseId = (10..999).random()
            val newC = Course(
                id = nextCourseId,
                title = newCourseTitle,
                category = newCourseCategory,
                teacher = newCourseTeacher,
                duration = newCourseDuration,
                rating = 5.0f,
                ratingCount = 1,
                enrolled = false,
                isWishlisted = false,
                description = newCourseDesc,
                imageUrl = newCourseImage
            )
            val rowId = repository.saveCourse(newC)

            // Inject one starting Lesson
            repository.saveLesson(
                Lesson(
                    courseId = nextCourseId,
                    title = "Class 1: Getting Started and Syllabus Outline",
                    duration = "10m",
                    isCompleted = false,
                    videoUrl = "getting_started",
                    notesUrl = "https://example.com/start_notes"
                )
            )

            // Inject one MCQ Quiz question
            repository.saveQuizQuestion(
                QuizQuestion(
                    courseId = nextCourseId,
                    question = "What is the primary objective of this course as detailed in Class 1?",
                    optionA = "Passive memorization",
                    optionB = "Active visual learning and mastery",
                    optionC = "Skipping lessons",
                    optionD = "Standard assessments only",
                    correctAnswer = "B"
                )
            )

            // Inject Chapter 1 Study notes
            repository.saveStudyNote(
                StudyNote(
                    courseId = nextCourseId,
                    chapter = "Chapter 1",
                    title = "Syllabus, Resource Links and Reading List",
                    downloadCount = 0,
                    pdfSize = "1.5 MB"
                )
            )

            _toastEvent.emit("Course '$newCourseTitle' Uploaded Successfully! 🎉")
            addAppNotification("Teacher Added New Course", "'$newCourseTitle' is now live under key category '$newCourseCategory'!", "Today")

            // Clear inputs
            newCourseTitle = ""
            newCourseDesc = ""
        }
    }

    // Teacher upload lesson
    fun teacherUploadLesson(courseId: Int) {
        if (newLessonTitle.isBlank()) {
            viewModelScope.launch { _toastEvent.emit("Please enter Lesson Title!") }
            return
        }
        viewModelScope.launch {
            repository.saveLesson(
                Lesson(
                    courseId = courseId,
                    title = newLessonTitle,
                    duration = newLessonDuration,
                    isCompleted = false,
                    videoUrl = "lesson_video",
                    notesUrl = "https://example.com/notes_res"
                )
            )
            _toastEvent.emit("New lesson added successfully!")
            newLessonTitle = ""
        }
    }

    // Simulated Contact Submission
    fun submitContactRequest(name: String, email: String, message: String) {
        viewModelScope.launch {
            _toastEvent.emit("Submitting Contact form to Topper support...")
            _toastEvent.emit("Form Submitted! We will respond at $email. 💬")
            addAppNotification(
                "Inquiry Received",
                "Your help desk message ('${message.take(30)}...') has been registered. Our mentors will email you soon.",
                "Today"
            )
        }
    }

    // Helper notifications generator
    private suspend fun addAppNotification(title: String, message: String, date: String = "Today") {
        repository.saveNotification(
            AppNotification(
                title = title,
                message = message,
                date = date
            )
        )
    }

    // Auth flows
    fun logIn() {
        if (emailInput.isBlank() || passwordInput.isBlank()) {
            viewModelScope.launch { _toastEvent.emit("Please enter Email and Password") }
            return
        }
        viewModelScope.launch {
            _isLoggedIn.value = true
            _currentEmail.value = emailInput
            _currentName.value = if (nameInput.isNotBlank()) nameInput else "Topper Learner"
            // Update profile title
            userProfile.first()?.let { profile ->
                repository.updateProfile(
                    profile.copy(
                        name = _currentName.value,
                        email = _currentEmail.value
                    )
                )
            }
            _toastEvent.emit("Welcome back, ${_currentName.value}! 👋")
        }
    }

    fun signUp() {
        if (nameInput.isBlank() || emailInput.isBlank() || passwordInput.isBlank()) {
            viewModelScope.launch { _toastEvent.emit("Please fill in Name, Email and Password!") }
            return
        }
        viewModelScope.launch {
            _isLoggedIn.value = true
            _currentEmail.value = emailInput
            _currentName.value = nameInput
            userProfile.first()?.let { profile ->
                repository.updateProfile(
                    profile.copy(
                        name = nameInput,
                        email = emailInput,
                        coins = 100 // Welcome reward package!
                    )
                )
            }
            addAppNotification("Signup Bonus Received!", "Thanks for registering with Topper Zone. A startup bonus of 100 coins has been credited.")
            _toastEvent.emit("Account created successfully! Welcome 🎉")
        }
    }

    fun forgotPassword(email: String) {
        viewModelScope.launch {
            if (email.isBlank()) {
                _toastEvent.emit("Please enter your registered email address!")
            } else {
                _toastEvent.emit("Password reset links dispatched to $email! 📧")
            }
        }
    }

    fun logOut() {
        _isLoggedIn.value = false
        emailInput = ""
        passwordInput = ""
        nameInput = ""
    }
}
