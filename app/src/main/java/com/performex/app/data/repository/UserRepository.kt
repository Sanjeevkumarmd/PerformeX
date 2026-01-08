package com.performex.app.data.repository

import com.performex.app.data.EmployeeProfile
import com.performex.app.data.HRProfile
import com.performex.app.data.User
import com.performex.app.data.UserRole
import com.performex.app.data.local.UserDao
import com.performex.app.data.local.UserEntity
import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao) {

    val allUsers: Flow<List<UserEntity>> = userDao.getAllUsers()

    suspend fun saveUser(user: User, employeeProfile: EmployeeProfile? = null, hrProfile: HRProfile? = null) {
        val entity = UserEntity(
            uid = user.uid,
            role = user.role.name,
            name = user.name,
            email = user.email,
            phone = user.phone,
            password = user.password,
            gender = user.gender,
            dateOfBirth = user.dateOfBirth,
            createdAt = user.createdAt,
            
            // Employee Fields
            employeeId = employeeProfile?.employeeId,
            department = employeeProfile?.department,
            designation = employeeProfile?.designation,
            workMode = employeeProfile?.workMode?.name,
            managerName = employeeProfile?.managerName,
            
            // HR Fields
            organizationCode = hrProfile?.organizationCode,
            hrLevel = hrProfile?.hrLevel?.name,
            companyName = hrProfile?.companyName,
            officeBranch = hrProfile?.officeBranch
        )
        userDao.insertUser(entity)
    }

    suspend fun login(email: String, password: String): User? {
        val entity = userDao.getUserByEmail(email) ?: return null
        if (entity.password == password) {
            return User(
                uid = entity.uid,
                role = UserRole.valueOf(entity.role),
                name = entity.name,
                email = entity.email,
                phone = entity.phone,
                password = entity.password,
                gender = entity.gender,
                dateOfBirth = entity.dateOfBirth,
                createdAt = entity.createdAt
            )
        }
        return null
    }
}
