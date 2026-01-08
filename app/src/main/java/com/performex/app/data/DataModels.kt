package com.performex.app.data

import java.time.LocalDate
import java.time.LocalTime

@com.google.firebase.firestore.IgnoreExtraProperties
data class Task(
    val id: String = "",
    val title: String = "",
    val deadline: String = "",
    val priority: String = "Medium",
    val progress: Float = 0f,
    val status: String = "Pending", // "Pending", "In Progress", "Completed"
    val description: String = "",
    val assignedTo: String = "", // UID of the user
    val assignedBy: String = "", // UID of the assigner (e.g., HR)
    val type: String = "Employee", // "Employee" or "HR" (Personal)
    val assigneeName: String = "", // Name of the assignee for display
    val attachments: List<String> = emptyList(),
    val comments: List<Comment> = emptyList(),
    val subtasks: List<Subtask> = emptyList()
)

data class Subtask(
    val id: String = "",
    val title: String = "",
    val isCompleted: Boolean = false
)

data class Comment(
    val user: String = "",
    val message: String = "",
    val time: String = ""
)



enum class AttendanceStatus {
    PRESENT, ABSENT, HALF_DAY, WEEKEND, FUTURE, HOLIDAY, LATE
}

data class AttendanceRecord(
    val date: String = "",
    val status: AttendanceStatus = AttendanceStatus.ABSENT,
    val checkIn: String? = null,
    val checkOut: String? = null,
    val userId: String = ""
)

data class NewsArticle(
    val title: String,
    val description: String,
    val link: String,
    val source: String,
    val pubDate: String
)

data class ChatMessage(
    val id: String,
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

data class PayrollEntry(
    val id: String, // Changed to String for consistency with other IDs
    val name: String,
    val role: String,
    val salary: String,
    val status: String, // "Paid", "Pending"
    val month: String = "December 2025",
    val userId: String = "" // Added userId to link to employee
)

data class Announcement(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val priority: String = "Normal", // "High", "Normal"
    val timestamp: Long = System.currentTimeMillis(),
    val senderId: String = ""
)
