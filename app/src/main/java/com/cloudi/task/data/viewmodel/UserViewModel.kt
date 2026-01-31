package com.cloudi.task.data.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cloudi.task.data.dao.UserDao
import com.cloudi.task.data.model.UserEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(
    val userDao: UserDao
) : ViewModel() {

    fun getUser() = userDao.getUser()

    fun insertUser(userEntity: UserEntity) = viewModelScope.launch {
        userDao.insertUser(userEntity)
    }

    fun updateUser(userEntity: UserEntity) = viewModelScope.launch {
        userDao.updateUser(userEntity)
    }
}