package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class Repository(private val dao: AppDao) {

    val allCourses: Flow<List<Course>> = dao.getAllCourses()
    val wishlistedCourses: Flow<List<Course>> = dao.getWishlistedCourses()
    val enrolledCourses: Flow<List<Course>> = dao.getEnrolledCourses()
    val leaderboard: Flow<List<LeaderboardUser>> = dao.getLeaderboard()
    val notifications: Flow<List<AppNotification>> = dao.getNotifications()
    val userProfile: Flow<UserProfile?> = dao.getUserProfile()
    val certificates: Flow<List<Certificate>> = dao.getCertificates()

    fun getCourseById(id: Int): Flow<Course?> = dao.getCourseById(id)
    fun getCoursesByCategory(category: String): Flow<List<Course>> = dao.getCoursesByCategory(category)
    fun getLessonsForCourse(courseId: Int): Flow<List<Lesson>> = dao.getLessonsForCourse(courseId)
    fun getQuizzesForCourse(courseId: Int): Flow<List<QuizQuestion>> = dao.getQuizzesForCourse(courseId)
    fun getNotesForCourse(courseId: Int): Flow<List<StudyNote>> = dao.getNotesForCourse(courseId)

    suspend fun enrollInCourse(courseId: Int) {
        dao.getCourseById(courseId).first()?.let { course ->
            dao.updateCourse(course.copy(enrolled = true))
        }
    }

    suspend fun toggleWishlist(courseId: Int) {
        dao.getCourseById(courseId).first()?.let { course ->
            dao.updateCourse(course.copy(isWishlisted = !course.isWishlisted))
        }
    }

    suspend fun updateLessonCompletion(lessonId: Int, isCompleted: Boolean, courseId: Int) {
        // Need to load the lessons, update, then calculate total progress
        // Inside Compose, dynamic calculation works.
    }

    suspend fun saveCourse(course: Course): Long {
        return dao.insertCourse(course)
    }

    suspend fun saveLesson(lesson: Lesson) {
        dao.insertLesson(lesson)
    }

    suspend fun saveStudyNote(note: StudyNote) {
        dao.insertStudyNote(note)
    }

    suspend fun saveQuizQuestion(question: QuizQuestion) {
        dao.insertQuizQuestion(question)
    }

    suspend fun saveNotification(notification: AppNotification) {
        dao.insertNotification(notification)
    }

    suspend fun deleteNotification(id: Int) {
        dao.deleteNotification(id)
    }

    suspend fun saveCertificate(certificate: Certificate) {
        dao.insertCertificate(certificate)
    }

    suspend fun updateProfile(profile: UserProfile) {
        dao.insertUserProfile(profile)
    }

    suspend fun checkAndPrepopulate() {
        val existing = dao.getAllCourses().first()
        if (existing.isEmpty()) {
            // First install, pre-populate standard interactive dummy courses
            val dummyCourses = listOf(
                Course(
                    id = 1,
                    title = "Primary Mathematics & Fun Calculations",
                    category = "Class 1–5",
                    teacher = "Mrs. Neha Sharma",
                    duration = "8 Hours",
                    rating = 4.8f,
                    ratingCount = 142,
                    description = "Learn numbers, basic algebra, geometric shapes and mental math tricks designed for primary kids with gamified visual worksheets.",
                    imageUrl = "https://images.unsplash.com/photo-1518133680790-3985ea3c5198?auto=format&fit=crop&q=80&w=600"
                ),
                Course(
                    id = 2,
                    title = "Interactive General Science Exploration",
                    category = "Class 6–8",
                    teacher = "Dr. Amit Verma",
                    duration = "10 Hours",
                    rating = 4.7f,
                    ratingCount = 210,
                    description = "A visual exploration into physical mechanics, elements, ecosystems, and human anatomy. Dynamic experiments and simplified model explanations included.",
                    imageUrl = "https://images.unsplash.com/photo-1532094349884-543bc11b234d?auto=format&fit=crop&q=80&w=600"
                ),
                Course(
                    id = 3,
                    title = "High School Physics, Chemistry & Biology Prep",
                    category = "Class 9–10",
                    teacher = "Prof. Rajesh Malhotra",
                    duration = "15 Hours",
                    rating = 4.9f,
                    ratingCount = 480,
                    description = "In-depth class syllabus preparation for Board Exams. Cover motion, chemical equations, optics, and cell genetics with detailed revision boards.",
                    imageUrl = "https://images.unsplash.com/photo-1507668077129-56e32842fceb?auto=format&fit=crop&q=80&w=600"
                ),
                Course(
                    id = 4,
                    title = "Calculus Masterclass: Limits, Derivatives & Integrals",
                    category = "Class 11–12",
                    teacher = "Dr. SK Sen",
                    duration = "18 Hours",
                    rating = 4.6f,
                    ratingCount = 312,
                    description = "Ace your senior secondary boards & engineering prep. Covering Limits, Continuity, Differentiation, Definite / Indefinite Integrals, and Vector spaces.",
                    imageUrl = "https://images.unsplash.com/photo-1453733190148-c44698c26588?auto=format&fit=crop&q=80&w=600"
                ),
                Course(
                    id = 5,
                    title = "Android App Development with Jetpack Compose & Kotlin",
                    category = "Computer Courses",
                    teacher = "Arjun Goel (AI Dev)",
                    duration = "24 Hours",
                    rating = 5.0f,
                    ratingCount = 950,
                    enrolled = true, // Enroll user in Jetpack Compose course out of the box!
                    description = "Build full-fledged, beautiful Android Applications from scratch. Covers state management, Room, Coil, Retrofit, Navigation, and modern M3 UI guidelines with real-world projects.",
                    imageUrl = "https://images.unsplash.com/photo-1607799279861-4dd421887fb3?auto=format&fit=crop&q=80&w=600"
                ),
                Course(
                    id = 6,
                    title = "Speak Fluent English in 30 Days",
                    category = "Spoken English",
                    teacher = "Sarah Henderson",
                    duration = "12 Hours",
                    rating = 4.9f,
                    ratingCount = 1320,
                    description = "Transform your public speaking confidence. Learn vocabulary, correct pronunciations, direct conversational scenarios, accent drills, and business speaking etiquettes.",
                    imageUrl = "https://images.unsplash.com/photo-1546410531-bb4caa6b424d?auto=format&fit=crop&q=80&w=600"
                ),
                Course(
                    id = 7,
                    title = "Competitive Exams Quantitative Aptitude & Reasoning Secrets",
                    category = "Competitive Exams",
                    teacher = "Govind Prasad",
                    duration = "35 Hours",
                    rating = 4.8f,
                    ratingCount = 2050,
                    description = "The ultimate toolkit for UPSC, Banking, SSC, and Railway exams. Fast logical shortcuts, Vedic math computations, calendar riddles, and time-distance tricks.",
                    imageUrl = "https://images.unsplash.com/photo-1434030216411-0b793f4b4173?auto=format&fit=crop&q=80&w=600"
                )
            )

            // Insert Courses
            for (c in dummyCourses) {
                dao.insertCourse(c)
            }

            // Create Profile
            dao.insertUserProfile(
                UserProfile(
                    id = 1,
                    name = "Topper Learner",
                    email = "topper.learner@topperzone.com",
                    coins = 380,
                    badgeName = "Knowledge Champion",
                    completedCourses = 1,
                    ranking = 12
                )
            )

            // Create Leaderboard Users
            val leaderList = listOf(
                LeaderboardUser(id = 1, name = "Ananya Roy", score = 1540, rank = 1),
                LeaderboardUser(id = 2, name = "Karan Juneja", score = 1480, rank = 2),
                LeaderboardUser(id = 3, name = "Aditya Verma", score = 1420, rank = 3),
                LeaderboardUser(id = 4, name = "Simran Kaur", score = 1290, rank = 4),
                LeaderboardUser(id = 5, name = "Amit Trivedi", score = 1180, rank = 5),
                LeaderboardUser(id = 6, name = "Topper Learner (You)", score = 920, rank = 12)
            )
            for (u in leaderList) {
                dao.insertLeaderboardUser(u)
            }

            // Insert Notification Items
            dao.insertNotification(
                AppNotification(
                    id = 1,
                    title = "Welcome to Topper Zone!",
                    message = "Let's kickstart your learning path. Explore 7+ top-rated courses spaning from primary to high school board exams & programming skills.",
                    date = "Today",
                    isRead = false
                )
            )
            dao.insertNotification(
                AppNotification(
                    id = 2,
                    title = "Jetpack Compose Course Unlocked!",
                    message = "Congratulations! Topper Zone gifted you free enrollments to 'Jetpack Compose Development'. Start watching now.",
                    date = "Yesterday",
                    isRead = true
                )
            )

            // Pre-populate Lessons for Course 5 (Compose App Dev)
            val composeLessons = listOf(
                Lesson(id = 101, courseId = 5, title = "Course Introduction & Setup Guidelines", duration = "12m", isCompleted = true, videoUrl = "introduction", notesUrl = "https://example.com/notes1"),
                Lesson(id = 102, courseId = 5, title = "Jetpack Compose Declarative Mindset Basics", duration = "25m", isCompleted = false, videoUrl = "declarative", notesUrl = "https://example.com/notes2"),
                Lesson(id = 103, courseId = 5, title = "Kotlin Coroutines & Flow Reactive Streams", duration = "34m", isCompleted = false, videoUrl = "coroutines", notesUrl = "https://example.com/notes3"),
                Lesson(id = 104, courseId = 5, title = "Integrating Room Database for Offline Storage", duration = "42m", isCompleted = false, videoUrl = "room_db", notesUrl = "https://example.com/notes4"),
                Lesson(id = 105, courseId = 5, title = "Visual Polish, Material Design 3 Themes & Edge-To-Edge", duration = "30m", isCompleted = false, videoUrl = "ui_polish", notesUrl = "https://example.com/notes5")
            )
            for (l in composeLessons) {
                dao.insertLesson(l)
            }

            // Pre-populate Lessons for other courses
            dao.insertLesson(Lesson(id = 201, courseId = 1, title = "Numbers & Fun Multiplications", duration = "15m", isCompleted = false, videoUrl = "math_nums", notesUrl = "https://example.com/mathn"))
            dao.insertLesson(Lesson(id = 301, courseId = 2, title = "Introduction to Newton's Laws", duration = "18m", isCompleted = false, videoUrl = "science_newton", notesUrl = "https://example.com/science_newtonn"))
            dao.insertLesson(Lesson(id = 401, courseId = 3, title = "Periodic Table Trends Simplified", duration = "22m", isCompleted = false, videoUrl = "chem_periodic", notesUrl = "https://example.com/chemp"))
            dao.insertLesson(Lesson(id = 501, courseId = 4, title = "Calculus limits first principles", duration = "30m", isCompleted = false, videoUrl = "math_limits", notesUrl = "https://example.com/limits"))
            dao.insertLesson(Lesson(id = 601, courseId = 6, title = "Pronunciation Rules & Vocal Drills", duration = "25m", isCompleted = false, videoUrl = "spoken_drill", notesUrl = "https://example.com/pronounce"))
            dao.insertLesson(Lesson(id = 701, courseId = 7, title = "Vedic Maths: Multiplying in 2 Seconds", duration = "40m", isCompleted = false, videoUrl = "aptitude_vedic", notesUrl = "https://example.com/vedic"))

            // Pre-populate Study Notes
            val notes = listOf(
                StudyNote(id = 1, courseId = 5, chapter = "Chapter 1", title = "Setup of Android SDK & Theme Settings", downloadCount = 192, pdfSize = "1.8 MB"),
                StudyNote(id = 2, courseId = 5, chapter = "Chapter 2", title = "Declarative UI State Layout Principles", downloadCount = 280, pdfSize = "3.2 MB"),
                StudyNote(id = 3, courseId = 5, chapter = "Chapter 3", title = "Room Annotations, DAO Queries Reference sheets", downloadCount = 422, pdfSize = "4.5 MB"),
                StudyNote(id = 4, courseId = 1, chapter = "Math-1", title = "Interactive Primary Multiplication Visual Tables", downloadCount = 89, pdfSize = "1.1 MB"),
                StudyNote(id = 5, courseId = 2, chapter = "Science-1", title = "Matter and Atomic Structures Board Sheets", downloadCount = 145, pdfSize = "2.6 MB"),
                StudyNote(id = 6, courseId = 6, chapter = "English-1", title = "300 Conversational Phrases for Dynamic Fluency", downloadCount = 680, pdfSize = "1.2 MB")
            )
            for (n in notes) {
                dao.insertStudyNote(n)
            }

            // Pre-populate Quizzes for Course 5
            val composeQuiz = listOf(
                QuizQuestion(
                    id = 1,
                    courseId = 5,
                    question = "Which keyword is used in Jetpack Compose to preserve state across recompositions?",
                    optionA = "saveStateOf",
                    optionB = "mutableStateOf",
                    optionC = "remember",
                    optionD = "persist",
                    correctAnswer = "C"
                ),
                QuizQuestion(
                    id = 2,
                    courseId = 5,
                    question = "Which Room database component is responsible for holding SQL query mappings?",
                    optionA = "Entity",
                    optionB = "DAO (Data Access Object)",
                    optionC = "Repository",
                    optionD = "Database",
                    correctAnswer = "B"
                ),
                QuizQuestion(
                    id = 3,
                    courseId = 5,
                    question = "Which modifier property is used to enforce minimum interactive tap sizes (48dp) in Compose?",
                    optionA = "Modifier.size(48.dp)",
                    optionB = "Modifier.minimumInteractiveComponentSize()",
                    optionC = "Modifier.padding(all = 48.dp)",
                    optionD = "Modifier.fillMaxTargetSize()",
                    correctAnswer = "B"
                )
            )
            for (q in composeQuiz) {
                dao.insertQuizQuestion(q)
            }

            // Populating quizzes for Course 1
            dao.insertQuizQuestion(
                QuizQuestion(
                    id = 4,
                    courseId = 1,
                    question = "What is 8 multiplied by 7?",
                    optionA = "52",
                    optionB = "54",
                    optionC = "56",
                    optionD = "58",
                    correctAnswer = "C"
                )
            )
            // Quiz for Course 2
            dao.insertQuizQuestion(
                QuizQuestion(
                    id = 5,
                    courseId = 2,
                    question = "Which of these is the chemical symbol for Helium?",
                    optionA = "H",
                    optionB = "He",
                    optionC = "Hu",
                    optionD = "Li",
                    correctAnswer = "B"
                )
            )
            // Quiz for Course 6
            dao.insertQuizQuestion(
                QuizQuestion(
                    id = 6,
                    courseId = 6,
                    question = "Select the correct spelling for public speaking instruction:",
                    optionA = "Pronunsiation",
                    optionB = "Pronunciation",
                    optionC = "Pronounciation",
                    optionD = "Pronouncation",
                    correctAnswer = "B"
                )
            )

            // Let's create an initial dummy Certificate for completion of Spoken English Course (just to show in screen out-of-the-box!)
            dao.insertCertificate(
                Certificate(
                    id = 1,
                    courseTitle = "Speak Fluent English in 30 Days",
                    studentName = "Topper Learner",
                    issueDate = "May 25, 2026",
                    grade = "Grade A+",
                    certificateId = "TZ-EN-9120-X"
                )
            )
        }
    }
}
