package com.performex.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.performex.app.data.UserRole

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val uid: String,
    val role: String, // Storing enum as String
    val name: String,
    val email: String,
    val phone: String,
    val password: String,
    val gender: String,
    val dateOfBirth: String,
    val createdAt: Long,
    
    // Employee Specific Fields (Nullable)
    val employeeId: String? = null,
    val department: String? = null,
    val designation: String? = null,
    val workMode: String? = null,
    val managerName: String? = null,
    
    // HR Specific Fields (Nullable)
    val organizationCode: String? = null,
    val hrLevel: String? = null,
    val companyName: String? = null,
    val officeBranch: String? = null
)
