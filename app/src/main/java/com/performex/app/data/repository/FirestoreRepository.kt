package com.performex.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.performex.app.data.HRLevel
import com.performex.app.data.Task
import com.performex.app.data.User
import com.performex.app.data.UserRole
import com.performex.app.data.EmployeeProfile
import com.performex.app.data.HRProfile
import com.performex.app.data.LeaveRequest
import com.performex.app.data.AttendanceRecord
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import com.performex.app.utils.SecurityUtils

class FirestoreRepository {
    private val db = FirebaseFirestore.getInstance()
    private val usersCollection = db.collection("users")

    suspend fun saveUser(user: User, employeeProfile: EmployeeProfile? = null, hrProfile: HRProfile? = null) {
        // Determine denormalized fields from profiles if available
        val finalDesignation = when {
            employeeProfile != null -> employeeProfile.designation
            hrProfile != null -> hrProfile.hrLevel.name
            else -> user.designation
        }
        
        val finalDepartment = when {
            employeeProfile != null -> employeeProfile.department
            hrProfile != null -> hrProfile.departmentManaged
            else -> user.department
        }

        val userData = User(
            uid = user.uid,
            role = user.role,
            name = user.name,
            email = user.email,
            phone = user.phone,
            password = SecurityUtils.hashPassword(user.password), // Hash password before saving
            officeBranch = user.officeBranch,
            verificationDocUrl = user.verificationDocUrl,
            gender = user.gender,
            dateOfBirth = user.dateOfBirth,
            createdAt = user.createdAt,
            profilePictureUrl = user.profilePictureUrl,
            digitalId = user.digitalId,
            cardTier = user.cardTier,
            designation = finalDesignation,
            department = finalDepartment
        ) 
        
        // Save base user data
        usersCollection.document(user.uid).set(userData).await()
        
        // Save role specific profile
        if (employeeProfile != null) {
            usersCollection.document(user.uid).collection("profile").document("employee").set(employeeProfile).await()
        }
        if (hrProfile != null) {
            usersCollection.document(user.uid).collection("profile").document("hr").set(hrProfile).await()
        }
    }

    suspend fun getUser(uid: String): User? {
        return try {
            // First fetch the base user to check role
            val userSnapshot = usersCollection.document(uid).get().await()
            val user = userSnapshot.toObject(User::class.java) ?: return null

            // Then fetch the specific profile
            when (user.role) {
                UserRole.EMPLOYEE -> {
                    val profileSnapshot = usersCollection.document(uid).collection("profile").document("employee").get().await()
                    if (profileSnapshot.exists()) {
                        val profile = profileSnapshot.toObject(EmployeeProfile::class.java)
                        profile?.copy(
                            uid = user.uid,
                            role = user.role,
                            name = user.name,
                            email = user.email,
                            phone = user.phone,
                            password = user.password,
                            officeBranch = user.officeBranch,
                            verificationDocUrl = user.verificationDocUrl,
                            gender = user.gender,
                            dateOfBirth = user.dateOfBirth,
                            createdAt = user.createdAt,
                            profilePictureUrl = user.profilePictureUrl,
                            digitalId = user.digitalId,
                            cardTier = user.cardTier
                        )
                    } else {
                        user // Return base user if profile missing
                    }
                }
                UserRole.HR -> {
                    val profileSnapshot = usersCollection.document(uid).collection("profile").document("hr").get().await()
                    if (profileSnapshot.exists()) {
                        val profile = profileSnapshot.toObject(HRProfile::class.java)
                        profile?.copy(
                            uid = user.uid,
                            role = user.role,
                            name = user.name,
                            email = user.email,
                            phone = user.phone,
                            password = user.password,
                            officeBranch = user.officeBranch,
                            verificationDocUrl = user.verificationDocUrl,
                            gender = user.gender,
                            dateOfBirth = user.dateOfBirth,
                            createdAt = user.createdAt,
                            profilePictureUrl = user.profilePictureUrl,
                            digitalId = user.digitalId,
                            cardTier = user.cardTier
                        )
                    } else {
                        user
                    }
                }
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getUserByEmail(email: String): User? {
        return try {
            val snapshot = usersCollection.whereEqualTo("email", email).get().await()
            if (!snapshot.isEmpty) {
                snapshot.documents[0].toObject(User::class.java)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    // --- Task Management ---
    suspend fun saveTask(task: Task): Result<Unit> {
        return try {
            // Assuming task has an ID, if not generate one or use auto-id
            val taskId = if (task.id.isEmpty()) java.util.UUID.randomUUID().toString() else task.id
            val taskToSave = task.copy(id = taskId)
            
            // Save task in a top-level 'tasks' collection for easier querying by assignee.
            db.collection("tasks").document(taskId).set(taskToSave).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateTaskStatus(taskId: String, isCompleted: Boolean): Result<Unit> {
        return try {
            val status = if (isCompleted) "Completed" else "Pending"
            db.collection("tasks").document(taskId).update("status", status).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTasksForUser(userId: String): List<Task> {
        return try {
            val snapshot = db.collection("tasks")
                .whereEqualTo("assignedTo", userId)
                .get().await()
            val tasks = snapshot.toObjects(Task::class.java)
            
            // Self-healing: Filter and delete garbage or empty tasks
            val garbageTitles = listOf("hey", "bla bla", "asdf", "test", "demo", "title", "description")
            val (validTasks, garbageTasks) = tasks.partition { task ->
                task.title.isNotBlank() && 
                task.description.isNotBlank() &&
                task.title.lowercase() !in garbageTitles && 
                task.description.lowercase() != "description"
            }
            
            // Delete garbage tasks in background
            if (garbageTasks.isNotEmpty()) {
                val batch = db.batch()
                garbageTasks.forEach { task ->
                    if (task.id.isNotEmpty()) {
                        batch.delete(db.collection("tasks").document(task.id))
                    }
                }
                batch.commit()
            }
            
            // If no valid tasks exist (or only garbage existed), seed demo tasks for THIS user
            if (validTasks.isEmpty()) {
                val demoTasks = listOf(
                    Task(id = "task_${userId}_1", title = "Q1 Performance Review", description = "Complete self-assessment for Q1 performance cycle.", assignedTo = userId, assignedBy = "hr_sanzie", deadline = "Jan 15, 2026", status = "Pending", priority = "High"),
                    Task(id = "task_${userId}_2", title = "Update Skills Profile", description = "Add recent certifications and skills to your profile.", assignedTo = userId, assignedBy = "hr_sanzie", deadline = "Jan 20, 2026", status = "In Progress", priority = "Medium"),
                    Task(id = "task_${userId}_3", title = "Compliance Training", description = "Complete the annual data security and compliance training.", assignedTo = userId, assignedBy = "hr_sanzie", deadline = "Jan 25, 2026", status = "Pending", priority = "High"),
                    Task(id = "task_${userId}_4", title = "Prepare Project Presentation", description = "Draft slides for the upcoming client meeting on Friday.", assignedTo = userId, assignedBy = userId, deadline = "Tomorrow, 10 AM", status = "Pending", priority = "High"),
                    Task(id = "task_${userId}_5", title = "Code Refactoring", description = "Refactor the legacy authentication module for better security.", assignedTo = userId, assignedBy = userId, deadline = "Next Week", status = "In Progress", priority = "Medium"),
                    Task(id = "task_${userId}_6", title = "Team Lunch Plan", description = "Book a table at The Spice Garden for Friday team lunch.", assignedTo = userId, assignedBy = userId, deadline = "Thursday", status = "Completed", progress = 1.0f, priority = "Low")
                )
                
                demoTasks.forEach { task ->
                    saveTask(task)
                }
                return demoTasks
            }
            
            validTasks
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun updateTask(task: Task) {
        if (task.id.isNotEmpty()) {
            db.collection("tasks").document(task.id).set(task, com.google.firebase.firestore.SetOptions.merge()).await()
        }
    }

    suspend fun getTasksAssignedBy(assignerId: String): List<Task> {
        return try {
            val snapshot = db.collection("tasks")
                .whereEqualTo("assignedBy", assignerId)
                .get().await()
            snapshot.toObjects(Task::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getTasksForUserFlow(userId: String): kotlinx.coroutines.flow.Flow<List<Task>> = callbackFlow {
        val listener = db.collection("tasks")
            .whereEqualTo("assignedTo", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    trySend(snapshot.toObjects(Task::class.java))
                }
            }
        awaitClose { listener.remove() }
    }

    fun getTasksAssignedByFlow(assignerId: String): kotlinx.coroutines.flow.Flow<List<Task>> = callbackFlow {
        val listener = db.collection("tasks")
            .whereEqualTo("assignedBy", assignerId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    trySend(snapshot.toObjects(Task::class.java))
                }
            }
        awaitClose { listener.remove() }
    }

    // --- Attendance ---
    suspend fun checkIn(userId: String) {
        val today = java.time.LocalDate.now().toString()
        val recordId = "${userId}_$today"
        val data = mapOf(
            "userId" to userId,
            "date" to today,
            "checkIn" to java.time.LocalTime.now().toString(),
            "status" to "PRESENT"
        )
        db.collection("attendance").document(recordId).set(data, com.google.firebase.firestore.SetOptions.merge()).await()
    }

    suspend fun checkOut(userId: String): Result<Unit> {
        return try {
            val today = java.time.LocalDate.now().toString()
            val recordId = "${userId}_$today"
            val updateData = mapOf(
                "checkOutTime" to java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")),
                "status" to "Present" // Confirm status is present on checkout
            )
            db.collection("attendance").document(recordId).update(updateData).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAttendance(userId: String, month: java.time.YearMonth): List<AttendanceRecord> {
        return try {
            val startDate = month.atDay(1).toString()
            val endDate = month.atEndOfMonth().toString()
            
            val snapshot = db.collection("attendance")
                .whereEqualTo("userId", userId)
                .whereGreaterThanOrEqualTo("date", startDate)
                .whereLessThanOrEqualTo("date", endDate)
                .get()
                .await()
            snapshot.toObjects(AttendanceRecord::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    // --- Leave Management ---
    suspend fun saveLeaveRequest(leaveRequest: LeaveRequest): Result<Unit> {
        return try {
            db.collection("leave_requests").add(leaveRequest).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getLeaveRequests(userId: String): List<LeaveRequest> {
        return try {
            val snapshot = db.collection("leave_requests")
                .whereEqualTo("userId", userId)
                .get()
                .await()
            snapshot.toObjects(LeaveRequest::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun approveLeaveRequest(requestId: String, userId: String, days: Int): Result<Unit> {
        return try {
            db.runTransaction { transaction ->
                val userProfileRef = usersCollection.document(userId).collection("profile").document("employee")
                val snapshot = transaction.get(userProfileRef)
                val currentBalance = snapshot.getLong("leaveBalance")?.toInt() ?: 12
                val newBalance = (currentBalance - days).coerceAtLeast(0)
                
                transaction.update(userProfileRef, "leaveBalance", newBalance)
            }.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- User Profile Updates ---
    suspend fun updateUser(user: User): Result<Unit> {
        return try {
            val userData = mapOf(
                "name" to user.name,
                "phone" to user.phone,
                "officeBranch" to user.officeBranch,
                "gender" to user.gender,
                "dateOfBirth" to user.dateOfBirth,
                "profilePictureUrl" to user.profilePictureUrl
            )
            db.collection("users").document(user.uid).set(userData, com.google.firebase.firestore.SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateEmployeeProfile(uid: String, profile: EmployeeProfile): Result<Unit> {
        return try {
            // Update the profile subcollection
            db.collection("users").document(uid).collection("profile").document("employee").set(profile, com.google.firebase.firestore.SetOptions.merge()).await()
            
            // Also update the base User document for list views (denormalization)
            val userUpdates = mapOf(
                "designation" to profile.designation,
                "department" to profile.department,
                "name" to profile.name // Keep name in sync too
            )
            usersCollection.document(uid).update(userUpdates).await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addEmployeeReview(employeeId: String, review: com.performex.app.data.Review): Result<Unit> {
        return try {
            val profileRef = usersCollection.document(employeeId).collection("profile").document("employee")
            
            db.runTransaction { transaction ->
                val snapshot = transaction.get(profileRef)
                val currentProfile = snapshot.toObject(EmployeeProfile::class.java) ?: return@runTransaction
                
                val newReviews = currentProfile.reviews + review
                val newRating = newReviews.map { it.rating }.average().toFloat()
                
                transaction.update(profileRef, "reviews", newReviews)
                transaction.update(profileRef, "performanceRating", newRating)
            }.await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateIdDetails(uid: String, digitalId: String, cardTier: String): Result<Unit> {
        return try {
            val updates = mapOf(
                "digitalId" to digitalId,
                "cardTier" to cardTier
            )
            usersCollection.document(uid).set(updates, com.google.firebase.firestore.SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Dashboard Data ---
    suspend fun getWeeklyAttendance(userId: String): List<AttendanceRecord> {
        return try {
            val today = java.time.LocalDate.now()
            val startOfWeek = today.minusDays(6).toString() // Last 7 days
            val endOfWeek = today.toString()
            
            val snapshot = db.collection("attendance")
                .whereEqualTo("userId", userId)
                .whereGreaterThanOrEqualTo("date", startOfWeek)
                .whereLessThanOrEqualTo("date", endOfWeek)
                .get()
                .await()
            snapshot.toObjects(AttendanceRecord::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getCompletedTasksLastWeek(userId: String): List<Task> {
        return try {
            val snapshot = db.collection("tasks")
                .whereEqualTo("assignedTo", userId)
                .whereEqualTo("status", "Done")
                .get()
                .await()
            snapshot.toObjects(Task::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    // --- Real-time Leave & Notifications ---
    
    fun getLeaveRequestsFlow(): kotlinx.coroutines.flow.Flow<List<LeaveRequest>> = callbackFlow {
        val listener = db.collection("leave_requests")
            .whereEqualTo("status", "Pending")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    trySend(snapshot.toObjects(LeaveRequest::class.java))
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun updateLeaveRequestStatus(requestId: String, status: String, adminId: String): Result<Unit> {
        return try {
            db.collection("leave_requests").document(requestId).update("status", status).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteLeaveRequest(requestId: String): Result<Unit> {
        return try {
            db.collection("leave_requests").document(requestId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun cleanupInvalidLeaveRequests() {
        try {
            val snapshot = db.collection("leave_requests").get().await()
            val batch = db.batch()
            var count = 0
            for (doc in snapshot.documents) {
                val userName = doc.getString("userName")
                if (userName.isNullOrEmpty() || userName == "Unknown Employee") {
                    batch.delete(doc.reference)
                    count++
                }
            }
            if (count > 0) {
                batch.commit().await()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun createNotification(notification: com.performex.app.data.Notification): Result<Unit> {
        return try {
            val id = if (notification.id.isEmpty()) db.collection("notifications").document().id else notification.id
            val notifToSave = notification.copy(id = id)
            db.collection("notifications").document(id).set(notifToSave).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getNotificationsFlow(userId: String): kotlinx.coroutines.flow.Flow<List<com.performex.app.data.Notification>> = callbackFlow {
        val listener = db.collection("notifications")
            .whereEqualTo("userId", userId)
            // Removed orderBy to prevent crash due to missing index
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    // Don't crash on error, just send empty list
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val items = snapshot.toObjects(com.performex.app.data.Notification::class.java)
                    // Sort in memory
                    val sortedItems = items.sortedByDescending { it.timestamp }
                    trySend(sortedItems)
                }
            }
        awaitClose { listener.remove() }
    }
    suspend fun seedEmployees() {
        try {
            val usersCollection = db.collection("users")
            
            // ... (rest of the function) ...

        
        // 0. PRE-CLEANUP: Delete ALL legacy IDs to force clean slate with UUIDs
        val legacyIds = listOf(
            // Old naming convention
            "emp_vaishnav", "emp_shashank", "emp_anish", "emp_shivabalan", "emp_harsha", "emp_bharath_sm", "emp_bharath_bt",
            // Numeric IDs (emp1 through emp20)
            "emp1", "emp2", "emp3", "emp4", "emp5", "emp6", "emp7", "emp8", "emp9", "emp10",
            "emp11", "emp12", "emp13", "emp14", "emp15", "emp16", "emp17", "emp18", "emp19", "emp20"
        )
        legacyIds.forEach { legacyId ->
            val doc = usersCollection.document(legacyId).get().await()
            if (doc.exists()) {
                usersCollection.document(legacyId).delete().await()
                usersCollection.document(legacyId).collection("profile").document("employee").delete().await()
            }
        }

        // 1. Seed HR (John) with UUID
        // Check if legacy HR exists and delete if so (Migration)
        val legacyHrId = "hr_sanzie"
        val legacyHrDoc = usersCollection.document(legacyHrId).get().await()
        if (legacyHrDoc.exists()) {
            // Delete legacy HR to force UUID creation (User request: "Remove demo data/IDs")
            // We assume the user will log in again or we rely on email query below.
            usersCollection.document(legacyHrId).delete().await()
            // Also try to delete subcollection if possible (Firestore doesn't support recursive delete easily client-side without cloud functions, 
            // but we can try to delete the specific profile doc we know of)
            usersCollection.document(legacyHrId).collection("profile").document("hr").delete().await()
        }

        val sanjeevPic = "https://ui-avatars.com/api/?name=John&background=0D8ABC&color=fff&size=128"
        val hrEmail = "san@performex.com"
        
        // Check if HR exists by email
        val hrQuery = usersCollection.whereEqualTo("email", hrEmail).get().await()
        val hrId = if (!hrQuery.isEmpty) {
            hrQuery.documents[0].id
        } else {
            java.util.UUID.randomUUID().toString()
        }
        
        // Always ensure HR data is up to date
        val hrUser = User(
            uid = hrId,
            name = "John",
            email = hrEmail,
            role = UserRole.HR,
            password = SecurityUtils.hashPassword("1234567890"), 
            profilePictureUrl = sanjeevPic, 
            cardTier = "PLATINUM",
            officeBranch = "Bangalore HQ",
            gender = "Male",
            dateOfBirth = "1990-01-01",
            createdAt = System.currentTimeMillis()
        )
        val hrProfile = HRProfile(
            uid = hrId,
            name = "John",
            email = hrEmail,
            role = UserRole.HR,
            departmentManaged = "Human Resources",
            hrLevel = HRLevel.MANAGER,
            profilePictureUrl = hrUser.profilePictureUrl
        )
        usersCollection.document(hrId).set(hrUser).await()
        usersCollection.document(hrId).collection("profile").document("hr").set(hrProfile).await()

        // 2. Seed Employees with UUIDs
        // Define target employees with their emails
        val targetEmployees = listOf(
            EmployeeProfile(
                uid = "", 
                name = "Vaishnav V K", 
                role = UserRole.EMPLOYEE, 
                email = "vaishnav.vk@performex.com", 
                designation = "Senior Android Developer", 
                department = "Engineering", 
                managerName = "John", 
                profilePictureUrl = "https://ui-avatars.com/api/?name=Vaishnav+V+K&background=random", 
                skills = listOf("Kotlin", "Jetpack Compose", "Dagger Hilt", "Coroutines"), 
                experienceYears = 5, 
                bio = "Expert in building scalable Android applications. Loves optimizing performance and UI/UX.",
                phone = "+91 98765 43210",
                officeBranch = "Bangalore HQ",
                gender = "Male",
                dateOfBirth = "1995-08-15",
                joiningDate = "2021-06-01",
                address = "Flat 402, Green Valley Apts, Indiranagar, Bangalore",
                digitalId = "PX-EMP-001",
                cardTier = "PLATINUM",
                leaveBalance = 15,
                workMode = com.performex.app.data.WorkMode.HYBRID
            ),
            EmployeeProfile(
                uid = "", 
                name = "Shashank N", 
                role = UserRole.EMPLOYEE, 
                email = "shashank.n@performex.com", 
                designation = "Backend Lead", 
                department = "Engineering", 
                managerName = "John", 
                profilePictureUrl = "https://ui-avatars.com/api/?name=Shashank+N&background=random", 
                skills = listOf("Node.js", "Microservices", "AWS", "MongoDB"), 
                experienceYears = 6, 
                bio = "Architecting robust backend systems. Passionate about cloud-native technologies.",
                phone = "+91 98765 43211",
                officeBranch = "Bangalore HQ",
                gender = "Male",
                dateOfBirth = "1994-03-22",
                joiningDate = "2020-11-15",
                address = "Villa 12, Palm Meadows, Whitefield, Bangalore",
                digitalId = "PX-EMP-002",
                cardTier = "GOLD",
                leaveBalance = 10,
                workMode = com.performex.app.data.WorkMode.WFH
            ),
            EmployeeProfile(
                uid = "", 
                name = "Anish M S", 
                role = UserRole.EMPLOYEE, 
                email = "anish.ms@performex.com", 
                designation = "UI/UX Designer", 
                department = "Design", 
                managerName = "John", 
                profilePictureUrl = "https://ui-avatars.com/api/?name=Anish+M+S&background=random", 
                skills = listOf("Figma", "Prototyping", "User Research", "Adobe XD"), 
                experienceYears = 4, 
                bio = "Crafting intuitive and beautiful user interfaces. Believes in design-driven development.",
                phone = "+91 98765 43212",
                officeBranch = "Bangalore HQ",
                gender = "Male",
                dateOfBirth = "1996-12-10",
                joiningDate = "2022-02-20",
                address = "No. 55, 3rd Cross, Koramangala 4th Block, Bangalore",
                digitalId = "PX-EMP-003",
                cardTier = "SILVER"
            ),
            EmployeeProfile(
                uid = "", 
                name = "ShivaBalan K", 
                role = UserRole.EMPLOYEE, 
                email = "shivabalan.k@performex.com", 
                designation = "Data Scientist", 
                department = "Data", 
                managerName = "John", 
                profilePictureUrl = "https://ui-avatars.com/api/?name=ShivaBalan+K&background=random", 
                skills = listOf("Python", "TensorFlow", "Data Analysis", "Machine Learning"), 
                experienceYears = 5, 
                bio = "Turning data into actionable insights. Specialist in predictive modeling.",
                phone = "+91 98765 43213",
                officeBranch = "Chennai Branch",
                gender = "Male",
                dateOfBirth = "1995-05-05",
                joiningDate = "2021-08-10",
                address = "Apt 101, Sea Breeze Towers, Adyar, Chennai",
                digitalId = "PX-EMP-004",
                cardTier = "GOLD",
                leaveBalance = 14,
                workMode = com.performex.app.data.WorkMode.HYBRID
            ),
            EmployeeProfile(
                uid = "", 
                name = "Harsha M O", 
                role = UserRole.EMPLOYEE, 
                email = "harsha.mo@performex.com", 
                designation = "DevOps Engineer", 
                department = "Engineering", 
                managerName = "John", 
                profilePictureUrl = "https://ui-avatars.com/api/?name=Harsha+M+O&background=random", 
                skills = listOf("Docker", "Kubernetes", "CI/CD", "Terraform"), 
                experienceYears = 4, 
                bio = "Automating everything. Ensuring smooth deployments and high availability.",
                phone = "+91 98765 43214",
                officeBranch = "Bangalore HQ",
                gender = "Male",
                dateOfBirth = "1997-01-30",
                joiningDate = "2022-05-01",
                address = "House 88, HSR Layout Sector 2, Bangalore",
                digitalId = "PX-EMP-005",
                cardTier = "SILVER",
                leaveBalance = 8,
                workMode = com.performex.app.data.WorkMode.WFH
            ),
            EmployeeProfile(
                uid = "", 
                name = "Bharath S M", 
                role = UserRole.EMPLOYEE, 
                email = "bharath.sm@performex.com", 
                designation = "QA Engineer", 
                department = "QA", 
                managerName = "John", 
                profilePictureUrl = "https://ui-avatars.com/api/?name=Bharath+S+M&background=random", 
                skills = listOf("Selenium", "Appium", "Manual Testing", "JIRA"), 
                experienceYears = 3, 
                bio = "Ensuring bug-free releases. Meticulous about software quality.",
                phone = "+91 98765 43215",
                officeBranch = "Bangalore HQ",
                gender = "Male",
                dateOfBirth = "1998-07-12",
                joiningDate = "2023-01-15",
                address = "Flat 203, Prestige Shantiniketan, Whitefield, Bangalore",
                digitalId = "PX-EMP-006",
                cardTier = "BRONZE"
            ),
            EmployeeProfile(
                uid = "", 
                name = "Bharath B T", 
                role = UserRole.EMPLOYEE, 
                email = "bharath.bt@performex.com", 
                designation = "Product Manager", 
                department = "Product", 
                managerName = "John", 
                profilePictureUrl = "https://ui-avatars.com/api/?name=Bharath+B+T&background=random", 
                skills = listOf("Product Strategy", "Agile", "Roadmapping", "Analytics"), 
                experienceYears = 7, 
                bio = "Visionary product leader. Driving product innovation.",
                phone = "+91 98765 43216",
                officeBranch = "Bangalore HQ",
                gender = "Male",
                dateOfBirth = "1993-11-25",
                joiningDate = "2019-09-01",
                address = "Penthouse 5, UB City, Bangalore",
                digitalId = "PX-EMP-007",
                cardTier = "PLATINUM"
            ),
            // Additional employees to cover existing database users
            EmployeeProfile(
                uid = "", 
                name = "Mia Wilson", 
                role = UserRole.EMPLOYEE, 
                email = "mia.w@performex.com", 
                designation = "Talent Acquisition Specialist", 
                department = "HR", 
                managerName = "John", 
                profilePictureUrl = "https://ui-avatars.com/api/?name=Mia+Wilson&background=random", 
                skills = listOf("Recruiting", "LinkedIn Sourcing", "Interview Coordination", "ATS"), 
                experienceYears = 3, 
                bio = "Finding the best talent to fuel company growth. Passionate about building great teams.",
                phone = "+91 98765 43217",
                officeBranch = "Bangalore HQ",
                gender = "Female",
                dateOfBirth = "1997-04-18",
                joiningDate = "2023-03-01",
                address = "Apt 304, Sobha Dream Acres, Panathur, Bangalore",
                digitalId = "PX-EMP-008",
                cardTier = "GOLD"
            ),
            EmployeeProfile(
                uid = "", 
                name = "Arun Kumar", 
                role = UserRole.EMPLOYEE, 
                email = "arun.kumar@performex.com", 
                designation = "Full Stack Developer", 
                department = "Engineering", 
                managerName = "John", 
                profilePictureUrl = "https://ui-avatars.com/api/?name=Arun+Kumar&background=random", 
                skills = listOf("React", "Node.js", "PostgreSQL", "TypeScript"), 
                experienceYears = 4, 
                bio = "Building end-to-end solutions. Loves working across the entire stack.",
                phone = "+91 98765 43218",
                officeBranch = "Hyderabad Branch",
                gender = "Male",
                dateOfBirth = "1996-09-22",
                joiningDate = "2022-07-15",
                address = "Flat 502, Aparna Sarovar, Gachibowli, Hyderabad",
                digitalId = "PX-EMP-009",
                cardTier = "SILVER"
            ),
            EmployeeProfile(
                uid = "", 
                name = "Priya Sharma", 
                role = UserRole.EMPLOYEE, 
                email = "priya.sharma@performex.com", 
                designation = "Marketing Manager", 
                department = "Marketing", 
                managerName = "Sanjeev", 
                profilePictureUrl = "https://ui-avatars.com/api/?name=Priya+Sharma&background=random", 
                skills = listOf("Digital Marketing", "SEO", "Google Ads", "Content Strategy"), 
                experienceYears = 6, 
                bio = "Driving brand awareness and customer engagement through innovative marketing strategies.",
                phone = "+91 98765 43219",
                officeBranch = "Bangalore HQ",
                gender = "Female",
                dateOfBirth = "1994-02-14",
                joiningDate = "2020-04-20",
                address = "Villa 7, Adarsh Palm Retreat, Bellandur, Bangalore",
                digitalId = "PX-EMP-010",
                cardTier = "GOLD"
            ),
            EmployeeProfile(
                uid = "", 
                name = "Rahul Menon", 
                role = UserRole.EMPLOYEE, 
                email = "rahul.menon@performex.com", 
                designation = "Security Analyst", 
                department = "Security", 
                managerName = "Sanjeev", 
                profilePictureUrl = "https://ui-avatars.com/api/?name=Rahul+Menon&background=random", 
                skills = listOf("Penetration Testing", "SIEM", "Network Security", "Compliance"), 
                experienceYears = 5, 
                bio = "Keeping the organization secure. Expert in threat detection and vulnerability assessment.",
                phone = "+91 98765 43220",
                officeBranch = "Bangalore HQ",
                gender = "Male",
                dateOfBirth = "1995-11-08",
                joiningDate = "2021-01-10",
                address = "House 123, Domlur Layout, Bangalore",
                digitalId = "PX-EMP-011",
                cardTier = "SILVER"
            ),
            EmployeeProfile(
                uid = "", 
                name = "Deepika Nair", 
                role = UserRole.EMPLOYEE, 
                email = "deepika.nair@performex.com", 
                designation = "Business Analyst", 
                department = "Operations", 
                managerName = "Sanjeev", 
                profilePictureUrl = "https://ui-avatars.com/api/?name=Deepika+Nair&background=random", 
                skills = listOf("Requirements Analysis", "SQL", "Tableau", "Process Mapping"), 
                experienceYears = 4, 
                bio = "Bridging the gap between business needs and technical solutions.",
                phone = "+91 98765 43221",
                officeBranch = "Chennai Branch",
                gender = "Female",
                dateOfBirth = "1996-06-25",
                joiningDate = "2022-09-05",
                address = "Flat 201, VGN Fairmont, Anna Nagar, Chennai",
                digitalId = "PX-EMP-012",
                cardTier = "BRONZE"
            ),
            EmployeeProfile(
                uid = "",
                name = "Ananya Reddy",
                role = UserRole.EMPLOYEE,
                email = "ananya.r@performex.com",
                designation = "HR Executive",
                department = "HR",
                managerName = "Sanjeev",
                profilePictureUrl = "https://ui-avatars.com/api/?name=Ananya+Reddy&background=random", // Using consistent URL format
                skills = listOf("Recruitment", "Employee Relations", "Payroll"),
                experienceYears = 3,
                bio = "People person dedicated to a positive workplace culture.",
                phone = "+91 98765 43222",
                officeBranch = "Bangalore HQ",
                gender = "Female",
                dateOfBirth = "1999-05-15",
                joiningDate = "2023-01-10",
                address = "Flat 303, Royal Gardens, Jubilee Hills, Hyderabad",
                digitalId = "PX-EMP-013",
                cardTier = "GOLD",
                leaveBalance = 12,
                workMode = com.performex.app.data.WorkMode.ON_SITE
            ),
            EmployeeProfile(
                uid = "",
                name = "Arjun Singh",
                role = UserRole.EMPLOYEE,
                email = "arjun.singh@performex.com",
                designation = "Senior QA Engineer",
                department = "QA",
                managerName = "Sanjeev",
                profilePictureUrl = "https://ui-avatars.com/api/?name=Arjun+Singh&background=random",
                skills = listOf("Automation Testing", "Java", "Selenium", "CI/CD"),
                experienceYears = 6,
                bio = "Quality enthusiast with a knack for breaking things to make them stronger.",
                phone = "+91 98765 43223",
                officeBranch = "Bangalore HQ",
                gender = "Male",
                dateOfBirth = "1994-08-20",
                joiningDate = "2020-03-15",
                address = "Villa 45, Prestige Golfshire, Bangalore",
                digitalId = "PX-EMP-014",
                cardTier = "GOLD",
                leaveBalance = 12,
                workMode = com.performex.app.data.WorkMode.HYBRID
            )
        )

        targetEmployees.forEach { empTemplate ->
            try {
                // Check if user exists by email
                val querySnapshot = usersCollection.whereEqualTo("email", empTemplate.email).get().await()
                
                val userId = if (!querySnapshot.isEmpty) {
                    querySnapshot.documents[0].id
                } else {
                    // Create new user with UUID
                    java.util.UUID.randomUUID().toString()
                }

                // If the user existed with a legacy ID (e.g. emp_vaishnav), we might want to migrate, 
                // but for now we just use the existing ID to avoid breaking auth. 
                // However, if the user explicitly wants to remove legacy IDs, we would need to delete and recreate.
                // Given "rename again in the database", let's assume we use the ID we found or created.
                
                // Update/Create User Data
                val user = User(
                    uid = userId,
                    name = empTemplate.name,
                    email = empTemplate.email,
                    role = UserRole.EMPLOYEE,
                    password = SecurityUtils.hashPassword("password123"),
                    profilePictureUrl = empTemplate.profilePictureUrl,
                    designation = empTemplate.designation,
                    department = empTemplate.department,
                    officeBranch = empTemplate.officeBranch,
                    gender = empTemplate.gender,
                    dateOfBirth = empTemplate.dateOfBirth,
                    phone = empTemplate.phone,
                    digitalId = empTemplate.digitalId,
                    cardTier = empTemplate.cardTier,
                    createdAt = System.currentTimeMillis()
                )
                
                val empProfile = empTemplate.copy(uid = userId)
                
                usersCollection.document(userId).set(user).await()
                usersCollection.document(userId).collection("profile").document("employee").set(empProfile).await()
                
                // Seed Tasks for this user (Cleanup old, add new)
                seedTasksForUser(userId, hrId, empTemplate)
                
                // Seed Notifications
                seedNotificationsForUser(userId)

                // Seed Leave Requests
                seedLeaveRequestsForUser(userId, empTemplate)

                // Seed Attendance
                seedAttendanceForUser(userId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private suspend fun seedTasksForUser(userId: String, hrId: String, profile: EmployeeProfile) {
        // 1. Delete ALL existing tasks for this user
        val existingTasks = db.collection("tasks").whereEqualTo("assignedTo", userId).get().await()
        val batch = db.batch()
        existingTasks.documents.forEach { doc -> batch.delete(doc.reference) }
        if (!existingTasks.isEmpty) batch.commit().await()
        
        // 2. Add Realistic Tasks based on Role/Department
        val tasks = mutableListOf<Task>()
        
        // Common Tasks
        tasks.add(Task(id = java.util.UUID.randomUUID().toString(), title = "Complete Profile Update", description = "Ensure all personal and professional details are up to date in the HR portal.", assignedTo = userId, assignedBy = hrId, deadline = "Jan 30, 2026", status = "Completed", priority = "High", progress = 1.0f))
        tasks.add(Task(id = java.util.UUID.randomUUID().toString(), title = "Q1 Goals Setting", description = "Define and submit your OKRs for the first quarter.", assignedTo = userId, assignedBy = hrId, deadline = "Jan 15, 2026", status = "In Progress", priority = "High", progress = 0.4f))

        // Role Specific Tasks
        when (profile.department) {
            "Engineering" -> {
                tasks.add(Task(id = java.util.UUID.randomUUID().toString(), title = "Code Review: Auth Module", description = "Review the pull request for the new authentication flow.", assignedTo = userId, assignedBy = userId, deadline = "Tomorrow", status = "Pending", priority = "High"))
                tasks.add(Task(id = java.util.UUID.randomUUID().toString(), title = "Fix Crash in Dashboard", description = "Investigate and fix the intermittent crash reported in the dashboard analytics view.", assignedTo = userId, assignedBy = userId, deadline = "Today", status = "In Progress", priority = "Critical", progress = 0.6f))
                tasks.add(Task(id = java.util.UUID.randomUUID().toString(), title = "Tech Debt Reduction", description = "Refactor legacy code in the payment gateway integration.", assignedTo = userId, assignedBy = userId, deadline = "Next Week", status = "Pending", priority = "Medium"))
            }
            "Design" -> {
                tasks.add(Task(id = java.util.UUID.randomUUID().toString(), title = "Design System Update", description = "Update the typography and color palette in the design system.", assignedTo = userId, assignedBy = userId, deadline = "Jan 20, 2026", status = "In Progress", priority = "High", progress = 0.7f))
                tasks.add(Task(id = java.util.UUID.randomUUID().toString(), title = "User Testing: Onboarding", description = "Conduct user testing sessions for the new onboarding flow.", assignedTo = userId, assignedBy = userId, deadline = "Jan 25, 2026", status = "Pending", priority = "Medium"))
            }
            "Product" -> {
                tasks.add(Task(id = java.util.UUID.randomUUID().toString(), title = "Competitor Analysis", description = "Analyze key competitors' features and pricing strategies.", assignedTo = userId, assignedBy = userId, deadline = "Jan 18, 2026", status = "Completed", priority = "High", progress = 1.0f))
                tasks.add(Task(id = java.util.UUID.randomUUID().toString(), title = "Product Roadmap Q2", description = "Draft the product roadmap for Q2 based on stakeholder feedback.", assignedTo = userId, assignedBy = userId, deadline = "Feb 01, 2026", status = "In Progress", priority = "High", progress = 0.2f))
            }
            "QA" -> {
                tasks.add(Task(id = java.util.UUID.randomUUID().toString(), title = "Regression Testing", description = "Run full regression suite for the upcoming release v2.4.", assignedTo = userId, assignedBy = userId, deadline = "Jan 14, 2026", status = "In Progress", priority = "High", progress = 0.5f))
                tasks.add(Task(id = java.util.UUID.randomUUID().toString(), title = "Automate Login Tests", description = "Write Selenium scripts for login and signup scenarios.", assignedTo = userId, assignedBy = userId, deadline = "Jan 22, 2026", status = "Pending", priority = "Medium"))
            }
            "HR" -> {
                tasks.add(Task(id = java.util.UUID.randomUUID().toString(), title = "Screen Candidates", description = "Screen resumes for the Senior Developer position.", assignedTo = userId, assignedBy = userId, deadline = "Jan 12, 2026", status = "Completed", priority = "High", progress = 1.0f))
                tasks.add(Task(id = java.util.UUID.randomUUID().toString(), title = "Plan Team Outing", description = "Organize the quarterly team building event.", assignedTo = userId, assignedBy = userId, deadline = "Feb 10, 2026", status = "Pending", priority = "Medium"))
            }
            else -> {
                tasks.add(Task(id = java.util.UUID.randomUUID().toString(), title = "Weekly Status Report", description = "Submit the weekly status report to the manager.", assignedTo = userId, assignedBy = userId, deadline = "Friday", status = "Pending", priority = "Medium"))
            }
        }

        tasks.forEach { saveTask(it) }
    }

    private suspend fun seedNotificationsForUser(userId: String) {
        // 1. Delete existing
        val existing = db.collection("notifications").whereEqualTo("userId", userId).get().await()
        val batch = db.batch()
        existing.documents.forEach { doc -> batch.delete(doc.reference) }
        if (!existing.isEmpty) batch.commit().await()

        // 2. Add Realistic Notifications
        val notifications = listOf(
            com.performex.app.data.Notification(id = java.util.UUID.randomUUID().toString(), userId = userId, title = "New Task Assigned", message = "HR has assigned you a new task: Q1 Goals Setting.", timestamp = System.currentTimeMillis() - 3600000, type = "Task", isRead = false),
            com.performex.app.data.Notification(id = java.util.UUID.randomUUID().toString(), userId = userId, title = "Leave Approved", message = "Your Casual Leave request for Dec 24 has been approved.", timestamp = System.currentTimeMillis() - 86400000 * 5, type = "Leave", isRead = true),
            com.performex.app.data.Notification(id = java.util.UUID.randomUUID().toString(), userId = userId, title = "Salary Credited", message = "Your salary for the month of December has been credited.", timestamp = System.currentTimeMillis() - 86400000 * 7, type = "General", isRead = true),
            com.performex.app.data.Notification(id = java.util.UUID.randomUUID().toString(), userId = userId, title = "System Maintenance", message = "Scheduled maintenance this Saturday from 10 PM to 2 AM.", timestamp = System.currentTimeMillis() - 172800000, type = "System", isRead = true)
        )
        notifications.forEach { createNotification(it) }
    }

    private suspend fun seedLeaveRequestsForUser(userId: String, profile: EmployeeProfile) {
        // 1. Delete existing
        val existing = db.collection("leave_requests").whereEqualTo("userId", userId).get().await()
        val batch = db.batch()
        existing.documents.forEach { doc -> batch.delete(doc.reference) }
        if (!existing.isEmpty) batch.commit().await()

        // 2. Add Realistic Leave Requests
        val requests = listOf(
            LeaveRequest(
                id = java.util.UUID.randomUUID().toString(),
                userId = userId,
                userName = profile.name,
                userRole = profile.designation,
                userProfilePic = profile.profilePictureUrl,
                type = "Casual Leave",
                startDate = "2025-12-24",
                endDate = "2025-12-24",
                reason = "Personal work",
                status = "Approved",
                timestamp = System.currentTimeMillis() - 86400000 * 15
            ),
            LeaveRequest(
                id = java.util.UUID.randomUUID().toString(),
                userId = userId,
                userName = profile.name,
                userRole = profile.designation,
                userProfilePic = profile.profilePictureUrl,
                type = "Sick Leave",
                startDate = "2026-01-05",
                endDate = "2026-01-06",
                reason = "Viral fever",
                status = "Pending",
                timestamp = System.currentTimeMillis() - 86400000 * 2
            )
        )
        requests.forEach { saveLeaveRequest(it) }
    }

    private suspend fun seedAttendanceForUser(userId: String) {
        // 1. Delete existing (approximate cleanup for demo)
        val calendar = java.util.Calendar.getInstance()
        val dateFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        
        // Go back 10 days for cleanup check
        val today = java.util.Calendar.getInstance()
        today.add(java.util.Calendar.DAY_OF_YEAR, -10)
        val startOfSeed = dateFormat.format(today.time)
        
        val existing = db.collection("attendance")
            .whereEqualTo("userId", userId)
            .whereGreaterThanOrEqualTo("date", startOfSeed)
            .get().await()
        val batch = db.batch()
        existing.documents.forEach { doc -> batch.delete(doc.reference) }
        if (!existing.isEmpty) batch.commit().await()

        // 2. Add Attendance for last 7 days
        for (i in 1..7) {
            val cal = java.util.Calendar.getInstance()
            cal.add(java.util.Calendar.DAY_OF_YEAR, -i)
            
            // Skip weekends
            val dayOfWeek = cal.get(java.util.Calendar.DAY_OF_WEEK)
            if (dayOfWeek == java.util.Calendar.SATURDAY || dayOfWeek == java.util.Calendar.SUNDAY) continue

            val dateStr = dateFormat.format(cal.time)
            
            // Random times 9:00-9:30 and 18:00-18:30
            val checkInMin = (0..30).random()
            val checkOutMin = (0..30).random()
            val checkInTime = String.format("09:%02d", checkInMin)
            val checkOutTime = String.format("18:%02d", checkOutMin)
            
            val recordId = "${userId}_$dateStr"
            val data = mapOf(
                "userId" to userId,
                "date" to dateStr,
                "checkIn" to checkInTime,
                "checkOutTime" to checkOutTime,
                "status" to "Present"
            )
            db.collection("attendance").document(recordId).set(data).await()
        }
    }

    suspend fun markAllNotificationsAsRead(userId: String) {
        try {
            val snapshot = db.collection("notifications")
                .whereEqualTo("userId", userId)
                .whereEqualTo("isRead", false)
                .get().await()
            
            val batch = db.batch()
            snapshot.documents.forEach { doc ->
                batch.update(doc.reference, "isRead", true)
            }
            batch.commit().await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun getEmployeeCount(): Int {
        return try {
            val snapshot = usersCollection.whereEqualTo("role", "EMPLOYEE").get().await()
            snapshot.size()
        } catch (e: Exception) {
            0
        }
    }                

    
    fun getEmployeesFlow(): kotlinx.coroutines.flow.Flow<List<EmployeeProfile>> = callbackFlow {
        val listener = usersCollection.whereEqualTo("role", "EMPLOYEE").addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val users = snapshot.toObjects(User::class.java)
                val profiles = users.map { user ->
                    EmployeeProfile(
                        uid = user.uid,
                        name = user.name,
                        email = user.email,
                        role = user.role,
                        profilePictureUrl = user.profilePictureUrl,
                        designation = user.designation, // Now fetched from User doc
                        department = user.department
                    )
                }
                trySend(profiles)
            }
        }
        awaitClose { listener.remove() }
    }


    // --- Debug / Admin: Get All Data ---
    suspend fun getAllTasks(): List<Task> {
        return try {
            db.collection("tasks").get().await().toObjects(Task::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getAllLeaveRequests(): List<LeaveRequest> {
        return try {
            db.collection("leave_requests")
                .orderBy("startDate", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get().await().toObjects(LeaveRequest::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getAllAttendance(): List<AttendanceRecord> {
        return try {
            db.collection("attendance")
                .orderBy("date", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(100)
                .get().await().toObjects(AttendanceRecord::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getAllNotifications(): List<com.performex.app.data.Notification> {
        return try {
            db.collection("notifications")
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(100)
                .get().await().toObjects(com.performex.app.data.Notification::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }


    suspend fun createAnnouncement(announcement: com.performex.app.data.Announcement): Result<Unit> {
        return try {
            val id = if (announcement.id.isEmpty()) db.collection("announcements").document().id else announcement.id
            val toSave = announcement.copy(id = id)
            db.collection("announcements").document(id).set(toSave).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getAnnouncementsFlow(): kotlinx.coroutines.flow.Flow<List<com.performex.app.data.Announcement>> = callbackFlow {
        val listener = db.collection("announcements")
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    trySend(snapshot.toObjects(com.performex.app.data.Announcement::class.java))
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun getAllUsers(): List<User> {
        return try {
            usersCollection.get().await().toObjects(User::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun migrateExistingPasswords(): Int {
        var count = 0
        try {
            val users = usersCollection.get().await()
            val batch = db.batch()
            
            users.documents.forEach { doc ->
                val user = doc.toObject(User::class.java)
                if (user != null) {
                    // Check if password is NOT SHA-256 hash (length 64)
                    if (user.password.length != 64) {
                        val hashedPassword = SecurityUtils.hashPassword(user.password)
                        batch.update(doc.reference, "password", hashedPassword)
                        count++
                    }
                }
            }
            
            if (count > 0) {
                batch.commit().await()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return -1
        }
        return count
    }

    suspend fun migrateUserToNewId(oldUid: String, newUid: String) {
        try {
            val batch = db.batch()
            
            // 1. Get Old User Doc
            val oldUserDoc = usersCollection.document(oldUid).get().await()
            if (oldUserDoc.exists()) {
                val userData = oldUserDoc.data?.toMutableMap() ?: mutableMapOf()
                userData["uid"] = newUid // Update UID
                
                // Set to New Doc
                batch.set(usersCollection.document(newUid), userData)
                
                // Delete Old Doc
                batch.delete(usersCollection.document(oldUid))
            }
            
            // 2. Get Old Profile Doc (Employee)
            val oldEmpProfileDoc = usersCollection.document(oldUid).collection("profile").document("employee").get().await()
            if (oldEmpProfileDoc.exists()) {
                val profileData = oldEmpProfileDoc.data?.toMutableMap() ?: mutableMapOf()
                profileData["uid"] = newUid
                
                batch.set(usersCollection.document(newUid).collection("profile").document("employee"), profileData)
                batch.delete(usersCollection.document(oldUid).collection("profile").document("employee"))
            }
            
            // 3. Get Old Profile Doc (HR)
            val oldHrProfileDoc = usersCollection.document(oldUid).collection("profile").document("hr").get().await()
            if (oldHrProfileDoc.exists()) {
                val profileData = oldHrProfileDoc.data?.toMutableMap() ?: mutableMapOf()
                profileData["uid"] = newUid
                
                batch.set(usersCollection.document(newUid).collection("profile").document("hr"), profileData)
                batch.delete(usersCollection.document(oldUid).collection("profile").document("hr"))
            }
            
            batch.commit().await()
            
            // Migrate References in Background
            migrateReferences(oldUid, newUid)
            
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    suspend fun seedDemoTasksForEmployee(userId: String) {
        try {
            // Check if tasks already exist to avoid duplicates
            val existing = db.collection("tasks").whereEqualTo("assignedTo", userId).get().await()
            if (!existing.isEmpty) return

            val tasks = listOf(
                Task(
                    id = java.util.UUID.randomUUID().toString(),
                    title = "Complete Onboarding Modules",
                    description = "Finish the mandatory security and compliance training modules.",
                    deadline = "Friday",
                    priority = "High",
                    status = "Pending",
                    assignedTo = userId,
                    assignedBy = "HR_DEMO", // Assigned by HR
                    type = "Employee",
                    assigneeName = "Me"
                ),
                Task(
                    id = java.util.UUID.randomUUID().toString(),
                    title = "Submit Tax Documents",
                    description = "Upload your investment proofs for tax declaration.",
                    deadline = "Next Week",
                    priority = "Medium",
                    status = "In Progress",
                    assignedTo = userId,
                    assignedBy = "HR_DEMO",
                    type = "Employee",
                    assigneeName = "Me"
                ),
                Task(
                    id = java.util.UUID.randomUUID().toString(),
                    title = "Update Emergency Contact",
                    description = "Ensure your emergency contact details are up to date in the profile.",
                    deadline = "Today",
                    priority = "Low",
                    status = "Pending",
                    assignedTo = userId,
                    assignedBy = "HR_DEMO",
                    type = "Employee",
                    assigneeName = "Me"
                )
            )
            
            tasks.forEach { saveTask(it) }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private suspend fun migrateReferences(oldUid: String, newUid: String) {
        try {
            // Tasks
            val tasks = db.collection("tasks").whereEqualTo("assignedTo", oldUid).get().await()
            if (!tasks.isEmpty) {
                val batch = db.batch()
                tasks.documents.forEach { doc -> batch.update(doc.reference, "assignedTo", newUid) }
                batch.commit().await()
            }
            
            // Attendance
            val attendance = db.collection("attendance").whereEqualTo("userId", oldUid).get().await()
            if (!attendance.isEmpty) {
                val batch = db.batch()
                attendance.documents.forEach { doc -> 
                    val data = doc.data?.toMutableMap() ?: mutableMapOf()
                    data["userId"] = newUid
                    val date = data["date"] as? String ?: ""
                    if (date.isNotEmpty()) {
                        val newDocId = "${newUid}_$date"
                        batch.set(db.collection("attendance").document(newDocId), data)
                        batch.delete(doc.reference)
                    }
                }
                batch.commit().await()
            }
            
            // Notifications
            val notifications = db.collection("notifications").whereEqualTo("userId", oldUid).get().await()
            if (!notifications.isEmpty) {
                val batch = db.batch()
                notifications.documents.forEach { doc -> batch.update(doc.reference, "userId", newUid) }
                batch.commit().await()
            }
            
            // Leave Requests
            val leaves = db.collection("leave_requests").whereEqualTo("userId", oldUid).get().await()
            if (!leaves.isEmpty) {
                val batch = db.batch()
                leaves.documents.forEach { doc -> batch.update(doc.reference, "userId", newUid) }
                batch.commit().await()
            }
            
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
