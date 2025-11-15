package com.badro.hayatiai.data.repository

import com.badro.hayatiai.data.local.UserDao
import com.badro.hayatiai.data.model.UserEntity

class UserRepository(private val userDao: UserDao) {
    suspend fun saveUser(user: UserEntity) = userDao.insertUser(user)
    suspend fun getUser(): UserEntity? = userDao.getUser()
}
