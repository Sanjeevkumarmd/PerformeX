package com.performex.app.data

enum class UserRole {
    EMPLOYEE, HR
}

enum class WorkMode {
    HYBRID, WFH, ON_SITE
}

enum class HRLevel {
    RECRUITER, EXECUTIVE, MANAGER
}

open class User(
    open val uid: String = "",
    open val role: UserRole = UserRole.EMPLOYEE,
    open val name: String = "",
    open val email: String = "",
    open val phone: String = "",
    open val password: String = "", // In a real app, never store plain text password
    open val officeBranch: String = "",
    open val verificationDocUrl: String? = null,
    open val gender: String = "",
    open val dateOfBirth: String = "",
    open val createdAt: Long = System.currentTimeMillis(),
    open val profilePictureUrl: String = "", // Added profile picture URL
    open val digitalId: String = "", // Added persistent Digital ID
    open val cardTier: String = "GOLD", // Added card tier (GOLD, SILVER, PLATINUM, BRONZE)
    open val designation: String = "", // Denormalized for list view
    open val department: String = "" // Denormalized for list view
) {
    // Empty constructor for Firestore
    constructor() : this("", UserRole.EMPLOYEE, "", "", "", "", "", null, "", "", 0L, "", "", "GOLD")
}

data class EmployeeProfile(
    override val uid: String = "",
    override val role: UserRole = UserRole.EMPLOYEE,
    override val name: String = "",
    override val email: String = "",
    override val phone: String = "",
    override val password: String = "",
    override val officeBranch: String = "",
    override val verificationDocUrl: String? = null,
    override val gender: String = "",
    override val dateOfBirth: String = "",
    override val createdAt: Long = System.currentTimeMillis(),
    override val profilePictureUrl: String = "",
    override val digitalId: String = "",
    override val cardTier: String = "GOLD",
    
    val employeeId: String = "",
    override val department: String = "",
    override val designation: String = "",
    val joiningDate: String = "",
    val workMode: WorkMode = WorkMode.ON_SITE,
    val managerName: String = "",
    val skills: List<String> = emptyList(),
    val address: String = "",
    val experienceYears: Int = 0,
    val bio: String = "",
    val leaveBalance: Int = 12, // Default 12 days
    val performanceRating: Float = 0f,
    val reviews: List<Review> = emptyList()
) : User(uid, role, name, email, phone, password, officeBranch, verificationDocUrl, gender, dateOfBirth, createdAt, profilePictureUrl, digitalId, cardTier) {
    constructor() : this("", UserRole.EMPLOYEE)
}

data class Review(
    val id: String = "",
    val reviewerId: String = "",
    val reviewerName: String = "",
    val rating: Float = 0f,
    val feedback: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val technicalSkills: Float = 0f,
    val communicationSkills: Float = 0f,
    val punctuality: Float = 0f,
    val teamwork: Float = 0f
)

data class HRProfile(
    override val uid: String = "",
    override val role: UserRole = UserRole.HR,
    override val name: String = "",
    override val email: String = "",
    override val phone: String = "",
    override val password: String = "",
    override val officeBranch: String = "",
    override val verificationDocUrl: String? = null,
    override val gender: String = "",
    override val dateOfBirth: String = "",
    override val createdAt: Long = System.currentTimeMillis(),
    override val profilePictureUrl: String = "",
    override val digitalId: String = "",
    override val cardTier: String = "GOLD",
    
    val hrLevel: HRLevel = HRLevel.EXECUTIVE,
    val departmentManaged: String = "",
    val organizationCode: String = "",
    val companyName: String = ""
) : User(uid, role, name, email, phone, password, officeBranch, verificationDocUrl, gender, dateOfBirth, createdAt, profilePictureUrl, digitalId, cardTier) {
    constructor() : this("", UserRole.HR)
}

data class LeaveRequest(
    val id: String = "",
    val userId: String = "",
    val type: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val reason: String = "",
    val status: String = "Pending", // Pending, Approved, Rejected
    val timestamp: Long = System.currentTimeMillis(),
    val userName: String = "",
    val userRole: String = "",
    val userProfilePic: String = ""
)

data class Notification(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val type: String = "General" // "Leave", "Task", "General"
)


